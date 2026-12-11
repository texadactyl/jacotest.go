/*Jacotest-Catalogue
name: stress-int-arith
desc: Stress-test integer arithmetic operations over 1,000,000 iterations with exact sum verification.
keywords: stress-test, int, arithmetic, loop
*/

public class main {
	static final int iterations = 1_000_000;
    // Exact per-iteration sums for even (iter & 1 == 0) and odd (iter & 1 == 1) iterations
    private static final int EVEN_STEP = 6850383;
    private static final int ODD_STEP  = 5000458;

    public static void main(String[] args) {
    
    	TimeHelper th = new TimeHelper();
    	th.start();

        int a = 0, b = 0, c = 0, d = 0, e = 0;
        int f = 0, g = 0, h = 0, i = 0, j = 0;
        int result = 0;

        for (int iter = 0; iter < iterations; iter++) {
            int p = iter & 1;

            a = 101 + p * 7;
            b = 211 + p * 11;
            c = 307 + p * 13;
            d = 401 + p * 17;
            e = 503 + p * 19;
            f = 601 + p * 23;
            g = 701 + p * 29;
            h = 809 + p * 31;
            i = 907 + p * 37;
            j = 1009 + p * 41;

            // Round 1
            a = a + b; b = b - 13; c = c * 3; d = (d + e) / 7;
            e = e + f; f = f - 17; g = g * 5; h = (h + i) / 11;
            i = i + j; j = j - 19; a = a * 2; b = (b + c) / 13;
            c = c - d; e = e * 3;  f = (f + g) / 5;  h = h - a;

            // Round 2
            a = a + c; b = b - 23; c = c * 2; d = (d + f) / 3;
            e = e + g; f = f - 29; g = g * 3; h = (h + j) / 7;
            i = i + a; j = j - 31; b = b * 5; c = (c + e) / 11;
            d = d - b; f = f * 2;  g = (g + i) / 13; j = j - h;

            // Round 3
            b = b + d; c = c - 11; d = d * 7; e = (e + h) / 5;
            f = f + i; g = g - 13; h = h * 2; i = (i + b) / 9;
            j = j + c; a = a - 17; e = e * 3; f = (f + j) / 7;
            g = g - e; h = h * 5;  a = (a + d) / 11; i = i - f;

            // Round 4
            c = c + e; d = d - 7;  e = e * 5; f = (f + a) / 3;
            g = g + j; h = h - 19; i = i * 2; j = (j + d) / 13;
            a = a + h; b = b - 29; c = c * 3; d = (d + g) / 7;
            e = e - c; i = i * 3;  b = (b + f) / 5;  h = h - j;

            // Round 5
            d = d + f; e = e - 23; f = f * 3; g = (g + c) / 11;
            h = h + a; i = i - 31; j = j * 2; a = (a + e) / 7;
            b = b + i; c = c - 17; d = d * 5; e = (e + j) / 9;
            f = f - d; g = g * 2;  h = (h + b) / 13; j = j - a;

            // Round 6
            e = e + g; f = f - 13; g = g * 7; h = (h + d) / 5;
            i = i + b; j = j - 11; a = a * 3; b = (b + h) / 7;
            c = c + f; d = d - 19; i = i * 2; j = (j + a) / 11;
            a = a - c; b = b * 3;  e = (e + i) / 3;  g = g - b;

            // Round 7
            f = f + h; g = g - 29; h = h * 3; i = (i + e) / 7;
            j = j + c; a = a - 23; b = b * 2; c = (c + g) / 5;
            d = d + a; e = e - 31; f = f * 5; g = (g + j) / 13;
            h = h - f; i = i * 3;  d = (d + b) / 9;  a = a - e;

            // Round 8
            g = g + i; h = h - 17; i = i * 5; j = (j + f) / 11;
            a = a + d; b = b - 7;  c = c * 2; d = (d + h) / 3;
            e = e + b; f = f - 13; g = g * 3; h = (h + c) / 7;
            i = i - g; j = j * 2;  a = (a + f) / 5;  c = c - d;

            // Round 9
            h = h + j; i = i - 19; j = j * 3; a = (a + g) / 13;
            b = b + e; c = c - 11; d = d * 2; e = (e + i) / 7;
            f = f + c; g = g - 23; h = h * 5; i = (i + a) / 9;
            j = j - h; b = b * 3;  f = (f + d) / 11; e = e - b;

            // Round 10
            i = i + a; j = j - 29; a = a * 5; b = (b + j) / 7;
            c = c + h; d = d - 17; e = e * 2; f = (f + b) / 5;
            g = g + d; h = h - 31; i = i * 3; j = (j + e) / 13;
            a = a - i; c = c * 3;  g = (g + f) / 3;  d = d - g;

            // Round 11
            j = j + b; a = a - 13; b = b * 3; c = (c + a) / 9;
            d = d + i; e = e - 7;  f = f * 2; g = (g + h) / 11;
            h = h + e; i = i - 23; j = j * 5; a = (a + c) / 7;
            b = b - j; d = d * 3;  h = (h + i) / 5;  f = f - h;

            // Round 12
            a = a + e; b = b - 19; c = c * 7; d = (d + b) / 13;
            e = e + j; f = f - 11; g = g * 2; h = (h + a) / 7;
            i = i + f; j = j - 29; c = c * 3; e = (e + g) / 5;
            g = g - i; j = j * 3;  b = (b + d) / 3;  i = i - c;

            // Round 13
            b = b + f; c = c - 31; d = d * 3; e = (e + c) / 11;
            f = f + a; g = g - 17; h = h * 5; i = (i + d) / 7;
            j = j + g; a = a - 7;  b = b * 2; f = (f + h) / 9;
            c = c - b; i = i * 2;  j = (j + a) / 13; d = d - f;

            // Round 14
            c = c + g; d = d - 23; e = e * 5; f = (f + e) / 7;
            g = g + b; h = h - 13; i = i * 3; j = (j + c) / 5;
            a = a + i; b = b - 11; d = d * 2; g = (g + j) / 11;
            e = e - a; h = h * 3;  c = (c + f) / 3;  b = b - e;

            // Round 15
            d = d + h; e = e - 19; f = f * 3; g = (g + a) / 13;
            h = h + c; i = i - 29; j = j * 2; a = (a + b) / 7;
            b = b + j; c = c - 7;  e = e * 3; h = (h + d) / 5;
            f = f - g; a = a * 2;  i = (i + e) / 9;  j = j - c;

            // Variable-by-variable divisions (guaranteed non-zero divisors)
            a = (a * 17) / ((b & 7) + 2);
            b = (b * 19) / ((c & 7) + 2);
            c = (c * 23) / ((d & 7) + 2);
            d = (d * 29) / ((e & 7) + 2);
            e = (e * 31) / ((f & 7) + 2);

            int iterSum = a + b + c + d + e + f + g + h + i + j;
            result = result + iterSum;
        }

        int evenCount = (iterations / 2) + (iterations & 1);
        int oddCount  = iterations / 2;
        int expected  = (evenCount * EVEN_STEP) + (oddCount * ODD_STEP);

        //if (result == expected) {
        //    System.out.println("PASS: iterations=" + iterations + ", result=" + result);
        //} else {
        //    System.out.println("FAIL: iterations=" + iterations
        //            + ", expected=" + expected + ", got=" + result);
        //    System.exit(1);
        //}
        
        th.report();
        int errorCount = Checkers.checker("integer iterations", expected, result);
        Checkers.theEnd(errorCount);
    }
}
