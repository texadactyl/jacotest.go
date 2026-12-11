/*Jacotest-Catalogue
name: JACOBIN-0236-minus-signs
desc: Test unary and binary minus signs and negative values in integer operations.
keywords: minus, negation, negative, int, arithmetic
*/

public class main {

    public static void main(String[] args) throws Exception {

        String msg = "Test the use of minus signs in integer operations";
        System.out.println(msg);

        int errorCount = 0;
        int a = 60;
        int b = 13;
        int c = -47;
        System.out.print("a: ");
        System.out.println(a);
        System.out.print("b: ");
        System.out.println(b);
        System.out.print("c should be -47 : ");
        System.out.println(c);
        if (c > 0) {
            System.out.print("*** ERROR, Expected c < 0. Observed ");
            System.out.println(c);
            ++errorCount;
        } else
            System.out.println("ok c < 0");
        System.out.println("");

        c = b - a;
        System.out.print("c should be 13 - 60 = -47 : ");
        System.out.println(c);
        if (c != -47) {
            System.out.print("*** ERROR, Expected b - a == -47. Observed ");
            System.out.println(c);
            ++errorCount;
        } else
            System.out.println("ok b - a == -47");
        System.out.println("");

        c = ~60;
        System.out.print("c = ~60 ==> ");
        System.out.println(c);
        if (c < 0) {
            System.out.println("ok trying c = ~60 ==> -61");
        } else {
            System.out.print("*** ERROR, trying c = ~60. Expected -61. Observed ");
            System.out.println(c);
            ++errorCount;
        }

        Checkers.theEnd(errorCount);
    }
}
