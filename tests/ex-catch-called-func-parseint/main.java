/*Jacotest-Catalogue
name: ex-catch-called-func-parseint
desc: Test catching NumberFormatException thrown by Integer.parseInt inside a called helper method.
keywords: Integer.parseInt, NumberFormatException, exception, try-catch, stack-unwinding
*/

public class main {
    private static void fn() {
        int ii = Integer.parseInt("rubbish");
        throw new AssertionError("Missed NumberFormatException");
    }

    public static void main(String[] args) {
        System.out.println("Catch an exception thrown in a called function");
        try {
            fn();
        } catch (NumberFormatException ex) {
            System.out.println("Caught NumberFormatException");
            ex.printStackTrace();
        }
        Checkers.theEnd(0);
   }
}
