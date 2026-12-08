/**
 * Converted from Golang: https://github.com/golang/crypto/tree/master/chacha20
 * Entry point: runs the ChaCha20 unit tests (converted from chacha_test.go).
 */

/*
 * Class ChaCha20 mplements the ChaCha20 and XChaCha20 encryption algorithms as specified in RFC 8439 and draft-irtf-cfrg-xchacha-01.
 * Salsa20, ChaCha20 Reference: https://en.wikipedia.org/wiki/Salsa20
 * ARX Reference: https://en.wikipedia.org/wiki/Rotational_cryptanalysis
*/

public class main {
    public static void main(String[] args) {
    	TimeHelper th = new TimeHelper();
    	th.start();
        int errorCount = ChaChaTest.runAll();
        if (errorCount == 0) {
        	boolean ok = ChaChaTest.benchmarkAll();
		    if (!ok) {
		        throw new AssertionError("ChaChaTest.benchmarkAll returned false");
		    }
		}
		th.report();
        Checkers.theEnd(errorCount);
    }
}
