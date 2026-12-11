/*Jacotest-Catalogue
name: ex-catch-idiv
desc: Test catching ArithmeticException from integer division by zero (IDIV) repeatedly in a loop.
keywords: idiv, ArithmeticException, division-by-zero, exception, try-catch, int
*/

public final class main {

    public static void main(String[] args) {
		int NLOOPS = 100;
		int dividend = 6;
		int divisor = 0;
		int counter = 0;
		int quotient;
		int ii;
		for (ii = 0; ii < NLOOPS; ii++) {
			try {
				quotient = dividend / divisor;
			} catch (Exception ex) {
				counter += 1;
				System.out.printf("catch #%d\n", counter);
			}
		}
		System.out.printf("Finished %d loops of IDIV exceptions\n", NLOOPS);
		Checkers.theEnd(0);
	}
}
