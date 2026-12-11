/*Jacotest-Catalogue
name: stress-double
desc: Stress-test double-precision floating-point arithmetic over 500,000 iterations with exact sum verification.
keywords: stress-test, double, floating-point, arithmetic, loop
*/

public class main {

	static final int iterations = 500_000;

    // Exact per-iteration sums for even (iter & 1 == 0) and odd (iter & 1 == 1) iterations
    private static final double EVEN_STEP = 228569.00218525596;
    private static final double ODD_STEP  = 238563.3545886806;

    public static void main(String[] args) {
    
    	TimeHelper th = new TimeHelper();
    	th.start();
 
        double a = 0.0, b = 0.0, c = 0.0, d = 0.0, e = 0.0;
        double f = 0.0, g = 0.0, h = 0.0, i = 0.0, j = 0.0;
        double result = 0.0;

        for (int iter = 0; iter < iterations; iter++) {
            double p = (iter & 1) == 0 ? 0.0 : 1.0;

            a = 101.25 + p * 7.5;
            b = 211.50 + p * 11.25;
            c = 307.75 + p * 13.5;
            d = 401.25 + p * 17.75;
            e = 503.50 + p * 19.25;
            f = 601.75 + p * 23.5;
            g = 701.25 + p * 29.75;
            h = 809.50 + p * 31.25;
            i = 907.75 + p * 37.5;
            j = 1009.25 + p * 41.75;

            // Round 1
            a = a + b; b = b - 13.5; c = c * 3.0; d = (d + e) / 7.0;
            e = e + f; f = f - 17.25; g = g * 5.0; h = (h + i) / 11.0;
            i = i + j; j = j - 19.75; a = a * 2.0; b = (b + c) / 13.0;
            c = c - d; e = e * 3.0;   f = (f + g) / 5.0;  h = h - a;

            // Round 2
            a = a + c; b = b - 23.5; c = c * 2.0; d = (d + f) / 3.0;
            e = e + g; f = f - 29.25; g = g * 3.0; h = (h + j) / 7.0;
            i = i + a; j = j - 31.75; b = b * 5.0; c = (c + e) / 11.0;
            d = d - b; f = f * 2.0;   g = (g + i) / 13.0; j = j - h;

            // Round 3
            b = b + d; c = c - 11.5; d = d * 7.0; e = (e + h) / 5.0;
            f = f + i; g = g - 13.25; h = h * 2.0; i = (i + b) / 9.0;
            j = j + c; a = a - 17.75; e = e * 3.0; f = (f + j) / 7.0;
            g = g - e; h = h * 5.0;   a = (a + d) / 11.0; i = i - f;

            // Round 4
            c = c + e; d = d - 7.5;  e = e * 5.0; f = (f + a) / 3.0;
            g = g + j; h = h - 19.25; i = i * 2.0; j = (j + d) / 13.0;
            a = a + h; b = b - 29.75; c = c * 3.0; d = (d + g) / 7.0;
            e = e - c; i = i * 3.0;   b = (b + f) / 5.0;  h = h - j;

            // Round 5
            d = d + f; e = e - 23.5; f = f * 3.0; g = (g + c) / 11.0;
            h = h + a; i = i - 31.25; j = j * 2.0; a = (a + e) / 7.0;
            b = b + i; c = c - 17.75; d = d * 5.0; e = (e + j) / 9.0;
            f = f - d; g = g * 2.0;   h = (h + b) / 13.0; j = j - a;

            // Round 6
            e = e + g; f = f - 13.5; g = g * 7.0; h = (h + d) / 5.0;
            i = i + b; j = j - 11.25; a = a * 3.0; b = (b + h) / 7.0;
            c = c + f; d = d - 19.75; i = i * 2.0; j = (j + a) / 11.0;
            a = a - c; b = b * 3.0;   e = (e + i) / 3.0;  g = g - b;

            // Round 7
            f = f + h; g = g - 29.5; h = h * 3.0; i = (i + e) / 7.0;
            j = j + c; a = a - 23.25; b = b * 2.0; c = (c + g) / 5.0;
            d = d + a; e = e - 31.75; f = f * 5.0; g = (g + j) / 13.0;
            h = h - f; i = i * 3.0;   d = (d + b) / 9.0;  a = a - e;

            // Round 8
            g = g + i; h = h - 17.5; i = i * 5.0; j = (j + f) / 11.0;
            a = a + d; b = b - 7.25;  c = c * 2.0; d = (d + h) / 3.0;
            e = e + b; f = f - 13.75; g = g * 3.0; h = (h + c) / 7.0;
            i = i - g; j = j * 2.0;   a = (a + f) / 5.0;  c = c - d;

            // Round 9
            h = h + j; i = i - 19.5; j = j * 3.0; a = (a + g) / 13.0;
            b = b + e; c = c - 11.25; d = d * 2.0; e = (e + i) / 7.0;
            f = f + c; g = g - 23.75; h = h * 5.0; i = (i + a) / 9.0;
            j = j - h; b = b * 3.0;   f = (f + d) / 11.0; e = e - b;

            // Round 10
            i = i + a; j = j - 29.5; a = a * 5.0; b = (b + j) / 7.0;
            c = c + h; d = d - 17.25; e = e * 2.0; f = (f + b) / 5.0;
            g = g + d; h = h - 31.75; i = i * 3.0; j = (j + e) / 13.0;
            a = a - i; c = c * 3.0;   g = (g + f) / 3.0;  d = d - g;

            // Round 11
            j = j + b; a = a - 13.5; b = b * 3.0; c = (c + a) / 9.0;
            d = d + i; e = e - 7.25;  f = f * 2.0; g = (g + h) / 11.0;
            h = h + e; i = i - 23.75; j = j * 5.0; a = (a + c) / 7.0;
            b = b - j; d = d * 3.0;   h = (h + i) / 5.0;  f = f - h;

            // Round 12
            a = a + e; b = b - 19.5; c = c * 7.0; d = (d + b) / 13.0;
            e = e + j; f = f - 11.25; g = g * 2.0; h = (h + a) / 7.0;
            i = i + f; j = j - 29.75; c = c * 3.0; e = (e + g) / 5.0;
            g = g - i; j = j * 3.0;   b = (b + d) / 3.0;  i = i - c;

            // Round 13
            b = b + f; c = c - 31.5; d = d * 3.0; e = (e + c) / 11.0;
            f = f + a; g = g - 17.25; h = h * 5.0; i = (i + d) / 7.0;
            j = j + g; a = a - 7.75;  b = b * 2.0; f = (f + h) / 9.0;
            c = c - b; i = i * 2.0;   j = (j + a) / 13.0; d = d - f;

            // Round 14
            c = c + g; d = d - 23.5; e = e * 5.0; f = (f + e) / 7.0;
            g = g + b; h = h - 13.25; i = i * 3.0; j = (j + c) / 5.0;
            a = a + i; b = b - 11.75; d = d * 2.0; g = (g + j) / 11.0;
            e = e - a; h = h * 3.0;   c = (c + f) / 3.0;  b = b - e;

            // Round 15
            d = d + h; e = e - 19.5; f = f * 3.0; g = (g + a) / 13.0;
            h = h + c; i = i - 29.25; j = j * 2.0; a = (a + b) / 7.0;
            b = b + j; c = c - 7.75;  e = e * 3.0; h = (h + d) / 5.0;
            f = f - g; a = a * 2.0;   i = (i + e) / 9.0;  j = j - c;

            // Variable-by-variable divisions (guaranteed non-zero divisors >= 2.0)
            a = (a * 17.0) / ((b < 0.0 ? -b : b) + 2.0);
            b = (b * 19.0) / ((c < 0.0 ? -c : c) + 2.0);
            c = (c * 23.0) / ((d < 0.0 ? -d : d) + 2.0);
            d = (d * 29.0) / ((e < 0.0 ? -e : e) + 2.0);
            e = (e * 31.0) / ((f < 0.0 ? -f : f) + 2.0);

            double iterSum = a + b + c + d + e + f + g + h + i + j;
            result = result + iterSum;
        }

        double evenCount = (iterations / 2) + (iterations & 1);
        double oddCount  = iterations / 2;
        double expected  = (evenCount * EVEN_STEP) + (oddCount * ODD_STEP);

        double diff = result - expected;
        if (diff < 0.0) {
            diff = -diff;
        }
        double absExpected = expected < 0.0 ? -expected : expected;
        double tolerance = (absExpected * 1e-12 * iterations) + 1e-9;
        
        th.report();
        System.out.println("Iterations=" + iterations + ", result=" + result);

        int errorCount = Checkers.withinTolerance("double stress", expected, result, 1e-9);
        Checkers.theEnd(errorCount);
    }
}
