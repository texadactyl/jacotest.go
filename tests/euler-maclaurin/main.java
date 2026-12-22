/*Jacotest-Catalogue
name: zeta-complex
desc: Compute the complex-valued zeta function over a range of complex input..
keywords: zeta, zero, complex, Euler-Maclaurin, Basel Problem
*/

/*
	URL: 
		https://en.wikipedia.org/wiki/Euler%E2%80%93Maclaurin_formula
		https://en.wikipedia.org/wiki/Basel_problem

	This test case exercises the Euler-Maclaurin method of the zeta(<complex-number>) function.
*/

public final class main {

	private static int errorCount = 0;
	private final static double epsilon = 1.0e-10;
	private final static int maxIterations = 10000;

	/*
		stepSize: This is the step size used for the central finite-difference approximation of the complex derivative.
		In the literature, one often sees the symbol "h" used to represent the step size.
		For standard IEEE-754 double precision (epsilon-mach approx 2.2 x 10^(-16)),
		the theoretical sweet spot for central differences is roughly: (epsilon-mach)^(1/3) approx. 6 x 10^(-16).

		Note: Machine epsilon i.e. epsilon-mach = the smallest floating-point number that,
		when added to 1.0, produces a result different from 1.0 in that format's rounding mode.
		Java:
			double machineEpsilon64 = Math.ulp(1.0); // 2.220446049250313E-16
			float  machineEpsilon32 = Math.ulp(1.0f); // 1.1920929E-7f (2^-23)
		For positive numbers, Math.nextUp(x) - x equals Math.ulp(x)
		Math.nextUp(x) returns the next adjacent IEEE-754 floating-point value greater than x toward +infinity, whereas
		Math.ulp(x) returns the distance from x to the next adjacent value away from zero
			(the weight of the least significant bit).
	 */
	private final static double stepSize = 1.0e-5;

    public static void main(String[] args) {

        TimeHelper th = new TimeHelper();
        th.start();

		for (int ix = 2; ix < 68; ix++) {
			Complex guess = new Complex(0.5, (double)ix);
			Complex zero = findZetaZero(guess);
			if (zero != null)
				System.out.printf("guess: %s, Zero: %s, Residual: %f\n", guess.toString(), zero.toString(), zeta(zero).abs());
        }
        
        th.report();
        Checkers.theEnd(0);
    }

	private static Complex findZetaZero(Complex arg) {

		Complex current = arg;
		Complex step = new Complex(stepSize, 0.0);

		for (int i = 0; i < maxIterations; i++) {
			Complex z = zeta(current);

			if (z.abs() < epsilon)
				return current;

			// Numerical derivative
			Complex zPlus = zeta(current.add(step));
			Complex zMinus = zeta(current.subtract(step));

			Complex derivative = zPlus.subtract(zMinus)
					.multiply(1.0 / (2.0 * stepSize));

			if (derivative.abs() < 1.0e-14) {
				System.err.println(
						"findZetaZero(" + arg + "): Derivative too small at iteration "
								+ i + " (current=" + current + ")");
				return null;
			}

			// Newton step
			Complex delta = z.divide(derivative);

			current = current.subtract(delta);

			if (delta.abs() < epsilon)
				return current;
		}

		System.err.println(
				"findZetaZero(" + arg + "): Newton iteration did not converge (current="
						+ current + ")");
		return null;
	}

	private static final double[] BERNOULLI_EVEN_FACT = {
		1.0 / 6.0 / 2.0,                       // B_2 / 2!  =  1/12
		-1.0 / 30.0 / 24.0,                     // B_4 / 4!  = -1/720
		1.0 / 42.0 / 720.0,                     // B_6 / 6!  =  1/30240
		-1.0 / 30.0 / 40320.0,                  // B_8 / 8!  = -1/1209600
		5.0 / 66.0 / 3628800.0,                 // B_10 / 10! =  1/47900160
		-691.0 / 2730.0 / 479001600.0,          // B_12 / 12!
		7.0 / 6.0 / 87178291200.0,              // B_14 / 14!
		-3617.0 / 510.0 / 20922789888000.0      // B_16 / 16!
	};

	private static Complex zeta(Complex arg) {
		if (Math.abs(arg.re - 1.0) < 1e-15 && Math.abs(arg.im) < 1e-15)
		    throw new ArithmeticException("Zeta pole at s = 1");

		// Pick N large enough for |t| so the asymptotic remainder stays small.
		// Rule of thumb: N >= max(16, 2 * |t| / pi) for double precision.
		double tAbs = Math.abs(arg.im);
		int N = Math.max(16, (int) Math.ceil(2.0 * tAbs / Math.PI) + 4);
		if (N > 200_000)
		    N = 200_000;

		Complex one = new Complex(1.0, 0.0);
		Complex sum = new Complex(0.0, 0.0);

		// 1. Direct sum: sum_{n=1}^{N-1} n^(-s)
		for (int n = 1; n < N; n++) {
		    Complex nC = new Complex((double) n, 0.0);
		    sum = sum.add(one.divide(nC.pow(arg)));
		}

		Complex nC = new Complex((double) N, 0.0);
		Complex nPowNegS = one.divide(nC.pow(arg)); // N^(-s)

		// 2. Integral tail: N^(1-s) / (s - 1)
		Complex oneMinusS = one.subtract(arg);
		Complex sMinusOne = arg.subtract(one);
		Complex nPowOneMinusS = nC.pow(oneMinusS);
		sum = sum.add(nPowOneMinusS.divide(sMinusOne));

		// 3. Half-term boundary correction: (1/2) * N^(-s)
		sum = sum.add(nPowNegS.multiply(0.5));

		// 4. Euler-Maclaurin Bernoulli corrections
		// term_k = (B_{2k}/(2k)!) * s(s+1)...(s+2k-2) * N^(-s - 2k + 1)
		Complex factor = one; // accumulates s, then s(s+1)(s+2)...
		Complex invNSq = one.divide(nC.multiply(nC)); // N^(-2)
		Complex tailBase = nPowNegS.multiply(nC); // N^(-s + 1) = N^(1 - s)

		// First k=1 uses s * N^(-s - 1) = s * (N^(-s) / N)
		Complex sCur = arg;
		Complex corr = sCur.multiply(nPowNegS.divide(nC))
		    .multiply(BERNOULLI_EVEN_FACT[0]);
		sum = sum.add(corr);

		// Prepare rising factorial for k >= 2
		factor = arg.multiply(arg.add(one)); // s(s+1)
		Complex nPowStep = nPowNegS.divide(nC); // N^(-s - 1)

		for (int k = 1; k < BERNOULLI_EVEN_FACT.length; k++) {
		    // Advance N^(-s - (2k+1))
		    nPowStep = nPowStep.multiply(invNSq);

		    // Rising factorial product: s(s+1)...(s+2k)
		    Complex nextFactor = arg.add(new Complex((double) (2 * k), 0.0));
		    factor = factor.multiply(nextFactor);

		    Complex term = factor.multiply(nPowStep)
		        .multiply(BERNOULLI_EVEN_FACT[k]);

		    // Stop if correction starts growing (asymptotic series floor)
		    if (term.abs() > corr.abs() && k > 1)
		        break;

		    sum = sum.add(term);
		    corr = term;
		}

		return sum;
	}

}
