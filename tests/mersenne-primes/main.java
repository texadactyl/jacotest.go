/*Jacotest-Catalogue
name: mersenne-primes
desc: Run the Lucas–Lehmer Test (LTT) on a range of numbers, picking out the Mersenne prime numbers.
keywords: Lucas–Lehmer, LTT, Mersenne, prime, math
*/

/*
The Lucas–Lehmer test (LLT) is the classic deterministic primality test for Mersenne numbers of the form M_p = 2^p - 1, where p is an odd prime.
For an odd prime p, define:
	S0 = 4, 
	Sk = (S{k-1}^2 - 2) mod M_p
Then M_p is prime if and only if S{p-2} = 0 mod M_p.
*/

import java.math.BigInteger;

public final class main {

    private static final BigInteger TWO = BigInteger.valueOf(2);
    private static final BigInteger FOUR = BigInteger.valueOf(4);
    private static final int pmax = 3000;

    /**
     * Tests whether M_p = 2^p - 1 is prime for an odd prime exponent p.
     *
     * @param p odd prime exponent (p >= 3)
     * @return true if 2^p - 1 is prime, false if composite
     * @throws IllegalArgumentException if p is not an odd prime >= 3
     */
    public static boolean isMersennePrime(int p) {
        if (p < 3 || (p & 1) == 0 || !isPrime(p)) {
            //throw new IllegalArgumentException("p must be an odd prime >= 3, got: " + p);
            return false;
        }

        // M_p = 2^p - 1 = (1 << p) - 1
        BigInteger mp = BigInteger.ONE.shiftLeft(p).subtract(TWO.divide(TWO));
        // Simpler: BigInteger.ONE.shiftLeft(p).subtract(BigInteger.ONE)
        mp = BigInteger.ONE.shiftLeft(p).subtract(BigInteger.ONE);

        BigInteger s = FOUR;
        int iterations = p - 2;

        for (int i = 0; i < iterations; i++) {
            // s = (s^2 - 2) mod (2^p - 1)
            s = s.multiply(s).subtract(TWO);
            s = modMersenne(s, mp, p);
        }

        return s.signum() == 0;
    }

    /**
     * Fast reduction of a non-negative BigInteger arg modulo M_p = 2^p - 1.
     * Uses 2^p == 1 (mod 2^p - 1): any bits at or above bit p wrap around
     * and add to the lower p bits.
     */
    private static BigInteger modMersenne(BigInteger arg, BigInteger mp, int p) {
        BigInteger mask = mp; // Since mp = (1 << p) - 1, mp itself is the p-bit mask
        while (arg.bitLength() > p) {
            BigInteger low = arg.and(mask);
            BigInteger high = arg.shiftRight(p);
            arg = low.add(high);
        }
        if (arg.compareTo(mp) >= 0) {
            arg = arg.subtract(mp);
        }
        return arg;
    }

	private static boolean isPrime(int arg) {
		if (arg < 2) {
			return false;
		}
		if (arg == 2 || arg == 3) {
			return true;
		}
		if ((arg & 1) == 0 || arg % 3 == 0) {
			return false;
		}

		// All primes > 3 are of the form 6k ± 1.
		// Using i <= arg / i avoids overflow when arg is near Integer.MAX_VALUE.
		for (int i = 5; i <= arg / i; i += 6) {
			if (arg % i == 0 || arg % (i + 2) == 0) {
				return false;
			}
		}
		return true;
	}
	
    public static void main(String[] args) {
		
		TimeHelper th = new TimeHelper();
		th.start();
        for (int p = 3; p < pmax; p++) {
            if (isMersennePrime(p))
				System.out.printf("p = %d -> M_%d is prime\n", p, p);
        }
        th.report();
    }
}
