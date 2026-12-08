import java.util.Arrays;

public final class ChaCha20 {
    static final int BLOCK_SIZE = 64;
    private static final long OVER_4B = 1L << 32;
    private static final long UINT32_MASK = 0xFFFFFFFFL;

    // The constant first 4 words of the ChaCha20 state.
    private static final int J0 = 0x61707865; // expa
    private static final int J1 = 0x3320646e; // nd 3
    private static final int J2 = 0x79622d32; // 2-by
    private static final int J3 = 0x6b206574; // te k

    /** KeySize is the size of the key used by this cipher, in bytes. */
    public static final int KEY_SIZE = 32;

    /**
     * NonceSize is the size of the nonce used with the standard variant of this
     * cipher, in bytes.
     *
     * <p>Note that this is too short to be safely generated at random if the same
     * key is reused more than 2^32 times.
     */
    public static final int NONCE_SIZE = 12;

    /** NonceSizeX is the size of the nonce used with the XChaCha20 variant, in bytes. */
    public static final int NONCE_SIZE_X = 24;

    private static final int BUF_SIZE = ChaChaPals.BUF_SIZE;

    // The ChaCha20 state is 16 words: 4 constant, 8 of key, 1 of counter
    // (incremented after each block), and 3 of nonce.
    private final int[] key = new int[8];
    private int counter; // uint32
    private final int[] nonce = new int[3];

    // The last len bytes of buf are leftover key stream bytes from the previous
    // xorKeyStream invocation.
    private final byte[] buf = new byte[BUF_SIZE];
    private int len;

    // overflow is set when the counter overflowed, no more blocks can be
    // generated, and the next xorKeyStream call should fail.
    private boolean overflow;

    // The counter-independent results of the first round are cached after they
    // are computed the first time. Only indices 1,2,3,5,6,7,9,10,11,13,14,15 are used.
    private boolean precompDone;
    private final int[] pre = new int[16];

    private ChaCha20() {}

    /**
     * Creates a new ChaCha20 stream cipher with the given 32 bytes key and a 12 or
     * 24 bytes nonce. If a nonce of 24 bytes is provided, the XChaCha20
     * construction will be used. Throws if key or nonce have any other length.
     *
     * <p>Note that ChaCha20, like all stream ciphers, is not authenticated and
     * allows attackers to silently tamper with the plaintext. For this reason, it
     * is more appropriate as a building block than as a standalone encryption
     * mechanism.
     */
    public static ChaCha20 newUnauthenticatedCipher(byte[] key, byte[] nonce) {
        ChaCha20 cipher = new ChaCha20();
        if (key.length != KEY_SIZE) {
            throw new IllegalArgumentException("chacha20: wrong key size");
        }
        if (nonce.length == NONCE_SIZE_X) {
            // XChaCha20 uses the ChaCha20 core to mix 16 bytes of the nonce into a
            // derived key, allowing it to operate on a nonce of 24 bytes. See
            // draft-irtf-cfrg-xchacha-01, Section 2.3.
            key = hChaCha20(key, Arrays.copyOfRange(nonce, 0, 16));
            byte[] cNonce = new byte[NONCE_SIZE];
            System.arraycopy(nonce, 16, cNonce, 4, 8);
            nonce = cNonce;
        } else if (nonce.length != NONCE_SIZE) {
            throw new IllegalArgumentException("newUnauthenticatedCipher: wrong nonce size");
        }

        for (int i = 0; i < 8; i++) {
            cipher.key[i] = ChaChaPals.le32(key, 4 * i);
        }
        for (int i = 0; i < 3; i++) {
            cipher.nonce[i] = ChaChaPals.le32(nonce, 4 * i);
        }
        return cipher;
    }

    /**
     * quarterRound is the core of ChaCha20. It shuffles the bits of 4 state words
     * (x[a], x[b], x[c], x[d]) in place. It's executed 4 times for each of the 20
     * ChaCha20 rounds, operating on all 16 words each round, in columnar or
     * diagonal groups of 4 at a time.
     *
     * <p>Go returns the four words as a tuple; Java updates them in the array.
     */
    private static void quarterRound(int[] x, int a, int b, int c, int d) {
        int va = x[a], vb = x[b], vc = x[c], vd = x[d];
        va += vb;
        vd ^= va;
        vd = Integer.rotateLeft(vd, 16);
        vc += vd;
        vb ^= vc;
        vb = Integer.rotateLeft(vb, 12);
        va += vb;
        vd ^= va;
        vd = Integer.rotateLeft(vd, 8);
        vc += vd;
        vb ^= vc;
        vb = Integer.rotateLeft(vb, 7);
        x[a] = va;
        x[b] = vb;
        x[c] = vc;
        x[d] = vd;
    }

    /**
     * Sets the Cipher counter. The next invocation of xorKeyStream will behave as
     * if (64 * counter) bytes had been encrypted so far.
     *
     * <p>To prevent accidental counter reuse, setCounter throws if counter is
     * less than the current value. The counter is an unsigned 32-bit value, so
     * pass e.g. {@code 0xffffffff} for the largest one.
     *
     * <p>Note that the execution time of xorKeyStream is not independent of the
     * counter value.
     */
    public void setCounter(int counter) {
        // Internally, the cipher may buffer multiple blocks, which complicates this
        // implementation slightly. When checking whether the counter has rolled
        // back, we must use both this.counter and this.len to determine how many
        // blocks we have already output.
        int outputCounter = this.counter - (len / BLOCK_SIZE);
        if (overflow || Integer.compareUnsigned(counter, outputCounter) < 0) {
            throw new IllegalStateException("SetCounter: SetCounter attempted to rollback counter");
        }

        // In the general case, we set the new counter value and reset len to 0,
        // causing the next call to xorKeyStream to refill the buffer. However, if
        // we're advancing within the existing buffer, we can save work by simply
        // setting len.
        if (Integer.compareUnsigned(counter, this.counter) < 0) {
            len = (this.counter - counter) * BLOCK_SIZE;
        } else {
            this.counter = counter;
            len = 0;
        }
    }

    /** Convenience overload: XORs all of src into dst (dst may be larger than src). */
    public void xorKeyStream(byte[] dst, byte[] src) {
        xorKeyStream(dst, 0, src, 0, src.length);
    }

    /**
     * XORs each byte in src[srcOff, srcOff+lenSrc) with a byte from the cipher's
     * key stream, writing to dst starting at dstOff. dst and src must overlap
     * entirely or not at all.
     *
     * <p>If dst has fewer than lenSrc bytes available, this throws. It is
     * acceptable to pass a dst with extra room after the range, and in that case
     * only dst[dstOff, dstOff+lenSrc) is updated.
     *
     * <p>Multiple calls behave as if the concatenation of the src buffers was
     * passed in a single run. That is, the cipher maintains state and does not
     * reset at each call.
     */
    public void xorKeyStream(byte[] dst, int dstOff, byte[] src, int srcOff, int lenSrc) {
        if (lenSrc == 0) {
            return;
        }
        if (dst.length - dstOff < lenSrc) {
            throw new IllegalArgumentException("XORKeyStream: output smaller than input");
        }
        if (ChaChaPals.inexactOverlap(dst, dstOff, lenSrc, src, srcOff, lenSrc)) {
            throw new IllegalArgumentException("XORKeyStream: invalid buffer overlap");
        }

        // First, drain any remaining key stream from a previous call.
        if (len != 0) {
            int ksOff = BUF_SIZE - len;
            int n = Math.min(lenSrc, len);
            for (int i = 0; i < n; i++) {
                dst[dstOff + i] = (byte) (src[srcOff + i] ^ buf[ksOff + i]);
            }
            len -= n;
            dstOff += n;
            srcOff += n;
            lenSrc -= n;
        }
        if (lenSrc == 0) {
            return;
        }

        // If we'd need to let the counter overflow and keep generating output,
        // fail immediately. If instead we'd only reach the last block, remember
        // not to generate any more output after the buffer is drained.
        long numBlocks = ((long) lenSrc + BLOCK_SIZE - 1) / BLOCK_SIZE;
        long ctr = counter & UINT32_MASK;
        if (overflow || ctr + numBlocks > OVER_4B) {
            throw new IllegalStateException("XORKeyStream: counter overflow");
        } else if (ctr + numBlocks == OVER_4B) {
            overflow = true;
        }

        // xorKeyStreamBlocks implementations expect input lengths that are a
        // multiple of BUF_SIZE. Platform-specific ones process multiple blocks at a
        // time, so have BUF_SIZEs that are a multiple of BLOCK_SIZE.
        int full = lenSrc - lenSrc % BUF_SIZE;
        if (full > 0) {
            xorKeyStreamBlocks(dst, dstOff, src, srcOff, full);
        }
        dstOff += full;
        srcOff += full;
        lenSrc -= full;

        // If using a multi-block xorKeyStreamBlocks would overflow, use the generic
        // one that does one block at a time.
        final int blocksPerBuf = BUF_SIZE / BLOCK_SIZE;
        if ((counter & UINT32_MASK) + blocksPerBuf > OVER_4B) {
            Arrays.fill(buf, (byte) 0);
            int nb = (lenSrc + BLOCK_SIZE - 1) / BLOCK_SIZE;
            int bOff = BUF_SIZE - nb * BLOCK_SIZE;
            int bLen = nb * BLOCK_SIZE;
            System.arraycopy(src, srcOff, buf, bOff, lenSrc);
            xorKeyStreamBlocksGeneric(buf, bOff, buf, bOff, bLen);
            int copied = Math.min(lenSrc, bLen);
            System.arraycopy(buf, bOff, dst, dstOff, copied);
            len = bLen - copied;
            return;
        }

        // If we have a partial (multi-)block, pad it for xorKeyStreamBlocks, and
        // keep the leftover keystream for the next xorKeyStream invocation.
        if (lenSrc > 0) {
            Arrays.fill(buf, (byte) 0);
            System.arraycopy(src, srcOff, buf, 0, lenSrc);
            xorKeyStreamBlocks(buf, 0, buf, 0, BUF_SIZE);
            int copied = Math.min(lenSrc, BUF_SIZE);
            System.arraycopy(buf, 0, dst, dstOff, copied);
            len = BUF_SIZE - copied;
        }
    }

    /** Platform-independent entry point (helpers.go); here it is always the generic one. */
    private void xorKeyStreamBlocks(byte[] dst, int dstOff, byte[] src, int srcOff, int length) {
        xorKeyStreamBlocksGeneric(dst, dstOff, src, srcOff, length);
    }

    private void xorKeyStreamBlocksGeneric(byte[] dst, int dstOff, byte[] src, int srcOff, int length) {
        if (length % BLOCK_SIZE != 0) {
            throw new IllegalStateException(
                    "xorKeyStreamBlocksGeneric: internal error: wrong dst and/or src length");
        }

        // To generate each block of key stream, the initial cipher state
        // (represented below) is passed through 20 rounds of shuffling,
        // alternatively applying quarterRounds by columns (like 1, 5, 9, 13)
        // or by diagonals (like 1, 6, 11, 12).
        //
        //      0:cccccccc   1:cccccccc   2:cccccccc   3:cccccccc
        //      4:kkkkkkkk   5:kkkkkkkk   6:kkkkkkkk   7:kkkkkkkk
        //      8:kkkkkkkk   9:kkkkkkkk  10:kkkkkkkk  11:kkkkkkkk
        //     12:bbbbbbbb  13:nnnnnnnn  14:nnnnnnnn  15:nnnnnnnn
        //
        //            c=constant k=key b=blockcount n=nonce
        final int c0 = J0, c1 = J1, c2 = J2, c3 = J3;
        final int c4 = key[0], c5 = key[1], c6 = key[2], c7 = key[3];
        final int c8 = key[4], c9 = key[5], c10 = key[6], c11 = key[7];
        final int c13 = nonce[0], c14 = nonce[1], c15 = nonce[2];

        // Three quarters of the first round don't depend on the counter, so we can
        // calculate them here, and reuse them for multiple blocks in the loop, and
        // for future xorKeyStream invocations.
        if (!precompDone) {
            pre[1] = c1; pre[5] = c5; pre[9] = c9;  pre[13] = c13;
            pre[2] = c2; pre[6] = c6; pre[10] = c10; pre[14] = c14;
            pre[3] = c3; pre[7] = c7; pre[11] = c11; pre[15] = c15;
            quarterRound(pre, 1, 5, 9, 13);
            quarterRound(pre, 2, 6, 10, 14);
            quarterRound(pre, 3, 7, 11, 15);
            precompDone = true;
        }

        final int[] x = new int[16];
        while (length >= BLOCK_SIZE) {
            // The remainder of the first column round.
            x[0] = c0; x[4] = c4; x[8] = c8; x[12] = counter;
            quarterRound(x, 0, 4, 8, 12);
            final int fcr0 = x[0], fcr4 = x[4], fcr8 = x[8], fcr12 = x[12];

            // The second diagonal round.
            x[0] = fcr0;   x[5] = pre[5];  x[10] = pre[10]; x[15] = pre[15];
            x[1] = pre[1]; x[6] = pre[6];  x[11] = pre[11]; x[12] = fcr12;
            x[2] = pre[2]; x[7] = pre[7];  x[8] = fcr8;     x[13] = pre[13];
            x[3] = pre[3]; x[4] = fcr4;    x[9] = pre[9];   x[14] = pre[14];
            quarterRound(x, 0, 5, 10, 15);
            quarterRound(x, 1, 6, 11, 12);
            quarterRound(x, 2, 7, 8, 13);
            quarterRound(x, 3, 4, 9, 14);

            // The remaining 18 rounds.
            for (int r = 0; r < 9; r++) {
                // Column round.
                quarterRound(x, 0, 4, 8, 12);
                quarterRound(x, 1, 5, 9, 13);
                quarterRound(x, 2, 6, 10, 14);
                quarterRound(x, 3, 7, 11, 15);

                // Diagonal round.
                quarterRound(x, 0, 5, 10, 15);
                quarterRound(x, 1, 6, 11, 12);
                quarterRound(x, 2, 7, 8, 13);
                quarterRound(x, 3, 4, 9, 14);
            }

            // Add back the initial state to generate the key stream, then
            // XOR the key stream with the source and write out the result.
            ChaChaPals.addXor(dst, dstOff + 0,  src, srcOff + 0,  x[0],  c0);
            ChaChaPals.addXor(dst, dstOff + 4,  src, srcOff + 4,  x[1],  c1);
            ChaChaPals.addXor(dst, dstOff + 8,  src, srcOff + 8,  x[2],  c2);
            ChaChaPals.addXor(dst, dstOff + 12, src, srcOff + 12, x[3],  c3);
            ChaChaPals.addXor(dst, dstOff + 16, src, srcOff + 16, x[4],  c4);
            ChaChaPals.addXor(dst, dstOff + 20, src, srcOff + 20, x[5],  c5);
            ChaChaPals.addXor(dst, dstOff + 24, src, srcOff + 24, x[6],  c6);
            ChaChaPals.addXor(dst, dstOff + 28, src, srcOff + 28, x[7],  c7);
            ChaChaPals.addXor(dst, dstOff + 32, src, srcOff + 32, x[8],  c8);
            ChaChaPals.addXor(dst, dstOff + 36, src, srcOff + 36, x[9],  c9);
            ChaChaPals.addXor(dst, dstOff + 40, src, srcOff + 40, x[10], c10);
            ChaChaPals.addXor(dst, dstOff + 44, src, srcOff + 44, x[11], c11);
            ChaChaPals.addXor(dst, dstOff + 48, src, srcOff + 48, x[12], counter);
            ChaChaPals.addXor(dst, dstOff + 52, src, srcOff + 52, x[13], c13);
            ChaChaPals.addXor(dst, dstOff + 56, src, srcOff + 56, x[14], c14);
            ChaChaPals.addXor(dst, dstOff + 60, src, srcOff + 60, x[15], c15);

            counter += 1;

            srcOff += BLOCK_SIZE;
            dstOff += BLOCK_SIZE;
            length -= BLOCK_SIZE;
        }
    }

    /**
     * HChaCha20 uses the ChaCha20 core to generate a derived key from a 32 bytes
     * key and a 16 bytes nonce. It throws if key or nonce have any other length.
     * It is used as part of the XChaCha20 construction.
     */
    public static byte[] hChaCha20(byte[] key, byte[] nonce) {
        if (key.length != KEY_SIZE) {
            throw new IllegalArgumentException("HChaCha20: wrong HChaCha20 key size");
        }
        if (nonce.length != 16) {
            throw new IllegalArgumentException("HChaCha20: wrong HChaCha20 nonce size");
        }

        final int[] x = new int[16];
        x[0] = J0; x[1] = J1; x[2] = J2; x[3] = J3;
        for (int i = 0; i < 8; i++) {
            x[4 + i] = ChaChaPals.le32(key, 4 * i);
        }
        for (int i = 0; i < 4; i++) {
            x[12 + i] = ChaChaPals.le32(nonce, 4 * i);
        }

        for (int r = 0; r < 10; r++) {
            // Diagonal round (named as in the Go source).
            quarterRound(x, 0, 4, 8, 12);
            quarterRound(x, 1, 5, 9, 13);
            quarterRound(x, 2, 6, 10, 14);
            quarterRound(x, 3, 7, 11, 15);

            // Column round (named as in the Go source).
            quarterRound(x, 0, 5, 10, 15);
            quarterRound(x, 1, 6, 11, 12);
            quarterRound(x, 2, 7, 8, 13);
            quarterRound(x, 3, 4, 9, 14);
        }

        final byte[] out = new byte[32];
        ChaChaPals.putLe32(out, 0, x[0]);
        ChaChaPals.putLe32(out, 4, x[1]);
        ChaChaPals.putLe32(out, 8, x[2]);
        ChaChaPals.putLe32(out, 12, x[3]);
        ChaChaPals.putLe32(out, 16, x[12]);
        ChaChaPals.putLe32(out, 20, x[13]);
        ChaChaPals.putLe32(out, 24, x[14]);
        ChaChaPals.putLe32(out, 28, x[15]);
        return out;
    }
}
