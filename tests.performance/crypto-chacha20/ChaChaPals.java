final class ChaChaPals {

    private ChaChaPals() {}

    static final int BUF_SIZE = ChaCha20.BLOCK_SIZE;

    /** Reads a little-endian 32-bit word (encoding/binary LittleEndian.Uint32). */
    static int le32(byte[] b, int off) {
        return (b[off] & 0xFF)
                | (b[off + 1] & 0xFF) << 8
                | (b[off + 2] & 0xFF) << 16
                | (b[off + 3] & 0xFF) << 24;
    }

    /** Writes a little-endian 32-bit word (encoding/binary LittleEndian.PutUint32). */
    static void putLe32(byte[] b, int off, int v) {
        b[off] = (byte) v;
        b[off + 1] = (byte) (v >>> 8);
        b[off + 2] = (byte) (v >>> 16);
        b[off + 3] = (byte) (v >>> 24);
    }

    /**
     * Reads a little endian uint32 from src, XORs it with (a + b) and places the
     * result in little endian byte order in dst.
     */
    static void addXor(byte[] dst, int dstOff, byte[] src, int srcOff, int a, int b) {
        putLe32(dst, dstOff, le32(src, srcOff) ^ (a + b));
    }

    /**
     * Reports whether x and y share memory at any (not necessarily corresponding)
     * index. The memory beyond the slice length is ignored.
     */
    static boolean anyOverlap(byte[] x, int xOff, int xLen, byte[] y, int yOff, int yLen) {
        return x == y && xLen > 0 && yLen > 0
                && xOff <= yOff + yLen - 1
                && yOff <= xOff + xLen - 1;
    }

    /**
     * Reports whether x and y share memory at any non-corresponding index. The
     * memory beyond the slice length is ignored.
     */
    static boolean inexactOverlap(byte[] x, int xOff, int xLen, byte[] y, int yOff, int yLen) {
        if (xLen == 0 || yLen == 0 || (x == y && xOff == yOff)) {
            return false;
        }
        return anyOverlap(x, xOff, xLen, y, yOff, yLen);
    }
}
