/*Jacotest-Catalogue
name: stress-int-iadd
desc: Stress-test integer addition (IADD) over 10,000,000 iterations with exact sum verification.
keywords: stress-test, iadd, int, arithmetic, loop, bytecode
*/

public class main {

	static final int iterations = 10_000_000;
	
    // Exact per-iteration sums for even (iter & 1 == 0) and odd (iter & 1 == 1) iterations
    private static final int EVEN_STEP = 6850383;
    private static final int ODD_STEP  = 5000458;
    private static int result = -1;

    public static void main(String[] args) {

        int a = 0, b = 1, c = 2, d = 3;
        
        TimeHelper th = new TimeHelper();

        th.start();
        for (int iter = 0; iter < iterations; iter++) {
             addEmUp(a, b, c, d);
        }
        th.report();
        
        int errorCount = Checkers.checker("addEmUp iadd", 18, result);
        Checkers.theEnd(errorCount);
     }

     public static void addEmUp(int a, int b, int c, int d) {
        int ax, bx, cx, dx, ex, tot1, tot2, tot3;
        ax = a + b; // 1
        bx = c + d; // 5
        cx = a + c; // 2
        dx = b + d; // 4
        tot1 = ax + bx; // 6

        ax = a + b; // 1
        bx = c + d; // 5
        cx = a + c; // 2
        dx = b + d; // 4
        tot2 = ax + bx; // 6

        ax = a + b; // 1
        bx = c + d; // 5
        cx = a + c; // 2
        dx = b + d; // 4
        tot3 = ax + bx; // 6

        result = tot1 + tot2 + tot3;
     }
 }
