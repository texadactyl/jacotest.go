import java.util.Arrays;
import java.util.HexFormat;
import java.util.Random;

public final class ChaChaTest {
    private ChaChaTest() {}

    private static final HexFormat HEX = HexFormat.of();

    static final String[] TEST_NAMES = {
        "TestNoOverlap", "TestOverlap", "TestUnaligned", "TestStep",
        "TestSetCounter", "TestLastBlock", "TestHChaCha20",
    };

    /** Runs one test by name. */
    private static void runTest(String name) {
        switch (name) {
            case "TestNoOverlap" -> testNoOverlap();
            case "TestOverlap" -> testOverlap();
            case "TestUnaligned" -> testUnaligned();
            case "TestStep" -> testStep();
            case "TestSetCounter" -> testSetCounter();
            case "TestLastBlock" -> testLastBlock();
            case "TestHChaCha20" -> testHChaCha20();
            default -> throw new IllegalArgumentException("no such test: " + name);
        }
    }

    /** Runs every unit test, prints results, and returns errorCount = 0 if all passed. */
    static int runAll() {
        int errorCount = 0;
        System.out.println("=== runAll unit tests ===");
        for (String name : TEST_NAMES) {
            long start = System.nanoTime();
            String errMsg = null;
            try {
                runTest(name);
            } catch (AssertionError ex) {
                errMsg = "AssertionError in " + name + ": " + ex.getMessage();
            } catch (Throwable ex) {
                errMsg = "unexpected exception in " + name + ": " + ex.getMessage();
            }
            double secs = (System.nanoTime() - start) / 1e9;
            if (errMsg != null) {
                errorCount++;
                System.out.printf("*** ERROR: %s (%.2fs)%n", name, secs);
                System.out.println("    " + errMsg);
            } else {
                System.out.printf("ok %s (%.2fs)%n", name, secs);
            }
        }
        return errorCount;
    }

    private static byte[] hexDecode(String s) {
        try {
            return HEX.parseHex(s);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("cannot decode input \"" + s + "\": " + e.getMessage());
        }
    }

    /** Reports whether xorKeyStream(dst, dstOff, src, srcOff, len) throws (Go: panics). */
    private static boolean xorPanics(ChaCha20 c, byte[] dst, int dstOff, byte[] src, int srcOff, int len) {
        try {
            c.xorKeyStream(dst, dstOff, src, srcOff, len);
            return false;
        } catch (RuntimeException e) {
            return true;
        }
    }

    /** Reports whether setCounter(counter) throws (Go: panics). */
    private static boolean setCounterPanics(ChaCha20 c, int counter) {
        try {
            c.setCounter(counter);
            return false;
        } catch (RuntimeException e) {
            return true;
        }
    }

    /** A cipher with an all-zero key and nonce. */
    private static ChaCha20 newCipher() {
        return ChaCha20.newUnauthenticatedCipher(new byte[ChaCha20.KEY_SIZE], new byte[ChaCha20.NONCE_SIZE]);
    }

    // Hardcoded result to check all implementations generate the same output.
    private static final String LAST_BLOCK =
            "ace4cd09e294d1912d4ad205d06f95d9c2f2bfcf453e8753f128765b62215f4d"
            + "92c74f2f626c6a640c0b1284d839ec81f1696281dafc3e684593937023b58b1d";

    private static void checkLastBlock(byte[] b) {
        String got = HEX.formatHex(b);
        if (!got.equals(LAST_BLOCK)) {
            throw new AssertionError(String.format("wrong output for the last block, got \"%s\", want \"%s\"", got, LAST_BLOCK));
        }
    }

    // Run the test cases with the input and output in different buffers.
    static void testNoOverlap() {
        for (VectorTestData.TestCase c : VectorTestData.TEST_CASE_ARRAY) {
            ChaCha20 s = ChaCha20.newUnauthenticatedCipher(hexDecode(c.key()), hexDecode(c.nonce()));
            byte[] input = hexDecode(c.input());
            byte[] output = new byte[input.length];
            s.xorKeyStream(output, input);
            String got = HEX.formatHex(output);
            if (!got.equals(c.output())) {
                throw new AssertionError(String.format("length=%d: got \"%s\", want \"%s\"", input.length, got, c.output()));
            }
        }
    }

    // Run the test cases with the input and output overlapping entirely.
    static void testOverlap() {
        for (VectorTestData.TestCase c : VectorTestData.TEST_CASE_ARRAY) {
            ChaCha20 s = ChaCha20.newUnauthenticatedCipher(hexDecode(c.key()), hexDecode(c.nonce()));
            byte[] data = hexDecode(c.input());
            s.xorKeyStream(data, data);
            String got = HEX.formatHex(data);
            if (!got.equals(c.output())) {
                throw new AssertionError(String.format("length=%d: got \"%s\", want \"%s\"", data.length, got, c.output()));
            }
        }
    }

    // Run the test cases with various source and destination offsets.
    static void testUnaligned() {
        final int maxOffset = 8; // max offset (+1) to test
        for (VectorTestData.TestCase tc : VectorTestData.TEST_CASE_ARRAY) {
            byte[] data = hexDecode(tc.input());
            byte[] input = new byte[data.length + maxOffset];
            byte[] output = new byte[data.length + maxOffset];
            for (int ix = 0; ix < maxOffset; ix++) { // input offsets
                for (int jx = 0; jx < maxOffset; jx++) { // output offsets
                    ChaCha20 s = ChaCha20.newUnauthenticatedCipher(hexDecode(tc.key()), hexDecode(tc.nonce()));
                    System.arraycopy(data, 0, input, ix, data.length);
                    s.xorKeyStream(output, jx, input, ix, data.length);
                    //System.out.printf("DEBUG testUnaligned ix=%d, jx=%d, data.length=%d, tc.output()=%s\n", ix, jx, data.length, tc.output());
                    String got = HEX.formatHex(output, jx, jx + data.length);
                    if (!got.equals(tc.output())) {
                        throw new AssertionError(String.format("length=%d: got \"%s\", want \"%s\"", data.length, got, tc.output()));
                    }
                }
            }
        }
    }

    // Run the test cases by calling xorKeyStream multiple times.
    static void testStep() {
        // wide range of step sizes to try and hit edge cases
        final int[] steps = {1, 3, 4, 7, 8, 17, 24, 30, 64, 256};
        Random rnd = new Random(123);
        for (VectorTestData.TestCase c : VectorTestData.TEST_CASE_ARRAY) {
            ChaCha20 s = ChaCha20.newUnauthenticatedCipher(hexDecode(c.key()), hexDecode(c.nonce()));
            byte[] input = hexDecode(c.input());
            byte[] output = new byte[input.length];

            // step through the buffers
            int i = 0;
            int step = steps[rnd.nextInt(steps.length)];
            while (i + step < input.length) {
                s.xorKeyStream(output, i, input, i, step);
                if (i + step < input.length && output[i + step] != 0) {
                    throw new AssertionError(String.format("length=%d, i=%d, step=%d: output overwritten", input.length, i, step));
                }
                i += step;
                step = steps[rnd.nextInt(steps.length)];
            }
            // finish the encryption
            s.xorKeyStream(output, i, input, i, input.length - i);
            // ensure we tolerate a call with an empty input
            s.xorKeyStream(output, output.length, input, input.length, 0);

            String got = HEX.formatHex(output);
            if (!got.equals(c.output())) {
                throw new AssertionError(String.format("length=%d: got \"%s\", want \"%s\"", input.length, got, c.output()));
            }
        }
    }

    static void testSetCounter() {
        ChaCha20 s = newCipher();
        byte[] src = new byte[128]; // "test" repeated 32 times: two 64-byte blocks
        for (int i = 0; i < src.length; i++) {
            src[i] = (byte) "test".charAt(i % 4);
        }
        byte[] dst1 = new byte[src.length];
        s.xorKeyStream(dst1, src);
        // advance counter to 1 and xor second block
        s = newCipher();
        s.setCounter(1);
        byte[] dst2 = new byte[src.length];
        s.xorKeyStream(dst2, 64, src, 64, 64);
        if (!Arrays.equals(dst1, 64, 128, dst2, 64, 128)) {
            throw new AssertionError("failed to produce identical output using SetCounter");
        }

        // test again with unaligned blocks; SetCounter should reset the buffer
        s = newCipher();
        s.xorKeyStream(dst1, 0, src, 0, 70);
        s = newCipher();
        s.xorKeyStream(new byte[] {0}, new byte[] {0});
        s.setCounter(1);
        s.xorKeyStream(dst2, 64, src, 64, 6);
        if (!Arrays.equals(dst1, 64, 70, dst2, 64, 70)) {
            throw new AssertionError("SetCounter did not reset buffer");
        }

        // advancing to a lower counter value should cause a panic
        if (!setCounterPanics(s, 0)) {
            throw new AssertionError("counter decreasing should trigger a panic");
        }
    }

    static void testLastBlock() {
        // setting the counter to 0xffffffff and crypting multiple blocks should
        // trigger a panic
        ChaCha20 s = newCipher();
        s.setCounter(0xffffffff);
        final byte[] blocks = new byte[ChaCha20.BLOCK_SIZE * 2];
        if (!xorPanics(s, blocks, 0, blocks, 0, blocks.length)) {
            throw new AssertionError("crypting multiple blocks should trigger a panic");
        }

        // setting the counter to 0xffffffff - 1 and crypting two blocks should not
        // trigger a panic
        s = newCipher();
        s.setCounter(0xffffffff - 1);
        if (xorPanics(s, blocks, 0, blocks, 0, blocks.length)) {
            throw new AssertionError("crypting the last blocks should not trigger a panic");
        }
        checkLastBlock(Arrays.copyOfRange(blocks, ChaCha20.BLOCK_SIZE, blocks.length));
        // once all the keystream is spent, setting the counter should panic
        if (!setCounterPanics(s, 0xffffffff)) {
            throw new AssertionError("setting the counter after overflow should trigger a panic");
        }
        // crypting a subsequent block *should* panic
        final byte[] block = new byte[ChaCha20.BLOCK_SIZE];
        if (!xorPanics(s, block, 0, block, 0, block.length)) {
            throw new AssertionError("crypting after overflow should trigger a panic");
        }

        // if we crypt less than a full block, we should be able to crypt the rest
        // in a subsequent call without panicking
        s = newCipher();
        s.setCounter(0xffffffff);
        if (xorPanics(s, block, 0, block, 0, 7)) {
            throw new AssertionError("crypting part of the last block should not trigger a panic");
        }
        if (xorPanics(s, block, 7, block, 7, block.length - 7)) {
            throw new AssertionError("crypting part of the last block should not trigger a panic");
        }
        checkLastBlock(block);
        // as before, a third call should trigger a panic because all keystream is spent
        if (!xorPanics(s, block, 0, block, 0, 1)) {
            throw new AssertionError("crypting after overflow should trigger a panic");
        }
    }

    static void testHChaCha20() {
        // See draft-irtf-cfrg-xchacha-00, Section 2.2.1.
        byte[] key = new byte[32];
        for (int i = 0; i < 32; i++) {
            key[i] = (byte) i;
        }
        byte[] nonce = {0x00, 0x00, 0x00, 0x09, 0x00, 0x00, 0x00, 0x4a,
                0x00, 0x00, 0x00, 0x00, 0x31, 0x41, 0x59, 0x27};
        byte[] expected = {
            (byte) 0x82, 0x41, 0x3b, 0x42, 0x27, (byte) 0xb2, 0x7b, (byte) 0xfe,
            (byte) 0xd3, 0x0e, 0x42, 0x50, (byte) 0x8a, (byte) 0x87, 0x7d, 0x73,
            (byte) 0xa0, (byte) 0xf9, (byte) 0xe4, (byte) 0xd5, (byte) 0x8a, 0x74, (byte) 0xa8, 0x53,
            (byte) 0xc1, 0x2e, (byte) 0xc4, 0x13, 0x26, (byte) 0xd3, (byte) 0xec, (byte) 0xdc,
        };
        byte[] result = ChaCha20.hChaCha20(key, nonce);
        if (!Arrays.equals(expected, result)) {
            throw new AssertionError(String.format("want %s, got %s", HEX.formatHex(expected), HEX.formatHex(result)));
        }
    }

    // ---------------------------------------------------------------- benchmarks

    private static void benchmarkChaCha20(String name, int step, int count) {
        int tot = step * count;
        byte[] src = new byte[tot];
        byte[] dst = new byte[tot];
        byte[] key = new byte[ChaCha20.KEY_SIZE];
        byte[] nonce = new byte[ChaCha20.NONCE_SIZE];

        // crude warm-up, then time for roughly 200 ms
        runOnce(key, nonce, dst, src, step, tot);
        
        // Execute runOnce up to the deadline.
        long iters = 0;
        long start = System.nanoTime();
        long deadline = start + 5_000_000_000L;
        while (System.nanoTime() < deadline) {
            runOnce(key, nonce, dst, src, step, tot);
            iters++;
        }
        double secs = (System.nanoTime() - start) / 1e9;
        double mbps = iters * (double) tot / secs / 1e6;
        System.out.printf("BenchmarkChaCha20/%-8s %10d iterations %12.0f ns/op %9.2f MB/s%n",
                name, iters, secs * 1e9 / iters, mbps);
    }

    private static void runOnce(byte[] key, byte[] nonce, byte[] dst, byte[] src, int step, int tot) {
        ChaCha20 c = ChaCha20.newUnauthenticatedCipher(key, nonce);
        for (int ix = 0; ix < tot; ix += step) {
            c.xorKeyStream(dst, ix, src, ix, step);
        }
    }

    static boolean benchmarkAll() {
        System.out.println("=== benchmarkAll ===");
        benchmarkChaCha20("64", 64, 1);
        benchmarkChaCha20("256", 256, 1);
        benchmarkChaCha20("10x25", 10, 25);
        benchmarkChaCha20("4096", 4096, 1);
        benchmarkChaCha20("100x40", 100, 40);
        benchmarkChaCha20("65536", 65536, 1);
        benchmarkChaCha20("1000x65", 1000, 65);
        return true;
    }
}
