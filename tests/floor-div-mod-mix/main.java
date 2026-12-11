/*Jacotest-Catalogue
name: floor-div-mod-mix
desc: Test Math.floorDiv and Math.floorMod across mixed int and long dividend/divisor combinations.
keywords: floorDiv, floorMod, Math, int, long, division, modulo
*/

public final class main {


	private static void successCases(int idividend, int idivisor, int iexpectationDiv, int iexpectationMod) {
		long ldividend = idividend;
		long ldivisor = idivisor;
		System.out.printf("successCases: For int and long, dividend=%d, divisor=%d, expectationDiv=%d, expectationMod=%d\n", 
                          idividend, idivisor, iexpectationDiv, iexpectationMod);

		try {
			int observed = Math.floorDiv(idividend, idivisor);
			if (observed != iexpectationDiv) {
				String errMsg = String.format("*** ERROR, successCases: Math.floorDiv(II) expected %d, observed %d", iexpectationDiv, observed);
				throw new AssertionError(errMsg);
            }
		} catch (ArithmeticException ex) {
			throw new AssertionError("*** ERROR, successCases: Math.floorDiv(II) threw an ArithmeticException");
		}

		try {
			long observed = Math.floorDiv(ldividend, idivisor);
			if (observed != iexpectationDiv) {
				String errMsg = String.format("*** ERROR, successCases: Math.floorDiv(JI) expected %d, observed %d", iexpectationDiv, observed);
				throw new AssertionError(errMsg);
            }
		} catch (ArithmeticException ex) {
			throw new AssertionError("*** ERROR, successCases: Math.floorDiv(JI) threw an ArithmeticException");
		}

		try {
			long observed = Math.floorDiv(ldividend, ldivisor);
			if (observed != iexpectationDiv) {
				String errMsg = String.format("*** ERROR, successCases: Math.floorDiv(JJ) expected %d, observed %d", iexpectationDiv, observed);
				throw new AssertionError(errMsg);
            }
		} catch (ArithmeticException ex) {
			throw new AssertionError("*** ERROR, successCases: Math.floorDiv(JJ) threw an ArithmeticException");
		}
		try {
			int observed = Math.floorMod(idividend, idivisor);
			if (observed != iexpectationMod) {
				String errMsg = String.format("*** ERROR, successCases: Math.floorMod(II) expected %d, observed %d", iexpectationMod, observed);
				throw new AssertionError(errMsg);
            }
		} catch (ArithmeticException ex) {
			throw new AssertionError("*** ERROR, successCases: Math.floorMod(II) threw an ArithmeticException");
		}

		try {
			long observed = Math.floorMod(ldividend, idivisor);
			if (observed != iexpectationMod) {
				String errMsg = String.format("*** ERROR, successCases: Math.floorMod(JI) expected %d, observed %d", iexpectationMod, observed);
				throw new AssertionError(errMsg);
            }
		} catch (ArithmeticException ex) {
			throw new AssertionError("*** ERROR, successCases: Math.floorMod(JI) threw an ArithmeticException");
		}

		try {
			long observed = Math.floorMod(ldividend, ldivisor);
			if (observed != iexpectationMod) {
				String errMsg = String.format("*** ERROR, successCases: Math.floorMod(JJ) expected %d, observed %d", iexpectationMod, observed);
				throw new AssertionError(errMsg);
            }
		} catch (ArithmeticException ex) {
			throw new AssertionError("*** ERROR, successCases: Math.floorMod(JJ) threw an ArithmeticException");
		}
		System.out.println("successCases: ok");

	}

    private static void catchCases(int idividend, int idivisor) {
		long ldividend = idividend;
		long ldivisor = idivisor;
		System.out.printf("catchCases: For int and long, dividend=%d, divisor=%d\n", idividend, idivisor);

		try {
			int observed = Math.floorDiv(idividend, idivisor);
			throw new AssertionError("*** ERROR, catchCases: Math.floorDiv(II) failed to throw an ArithmeticException");
		} catch (ArithmeticException ex) { System.out.println("Success, catchCases: Math.floorDiv(II) threw an ArithmeticException"); }

		try {
			long observed = Math.floorDiv(ldividend, idivisor);
			throw new AssertionError("*** ERROR, catchCases: Math.floorDiv(JI) failed to throw an ArithmeticException");
		} catch (ArithmeticException ex) { System.out.println("Success, catchCases: Math.floorDiv(JI) threw an ArithmeticException"); }

		try {
			long observed = Math.floorDiv(ldividend, ldivisor);
			throw new AssertionError("*** ERROR, catchCases: Math.floorDiv(JJ) failed to throw an ArithmeticException");
		} catch (ArithmeticException ex) { System.out.println("Success, catchCases: Math.floorDiv(JJ) threw an ArithmeticException"); }

		try {
			int observed = Math.floorMod(idividend, idivisor);
			throw new AssertionError("*** ERROR, catchCases: Math.floorMod(II) failed to throw an ArithmeticException");
		} catch (ArithmeticException ex) { System.out.println("Success, catchCases: Math.floorMod(II) threw an ArithmeticException"); }

		try {
			long observed = Math.floorMod(ldividend, idivisor);
			throw new AssertionError("*** ERROR, catchCases: Math.floorMod(JI) failed to throw an ArithmeticException");
		} catch (ArithmeticException ex) { System.out.println("Success, catchCases: Math.floorMod(JI) threw an ArithmeticException"); }

		try {
			long observed = Math.floorMod(ldividend, ldivisor);
			throw new AssertionError("*** ERROR, catchCases: Math.floorMod(JJ) failed to throw an ArithmeticException");
		} catch (ArithmeticException ex) { System.out.println("Success, catchCases: Math.floorMod(JJ) threw an ArithmeticException"); }

		System.out.println("catchCases: ok");
    }

    public static void main(String[] args) {
		successCases(-4, 3, -2, 2); 		
		successCases(1057, -19, -56, -7);
		catchCases(137, 0);
		
		Checkers.theEnd(0);
	}
}
