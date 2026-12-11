/*Jacotest-Catalogue
name: JACOBIN-0237-nil-printlns
desc: Verify calling System.out.println() with no arguments.
keywords: System.out.println, println, stdout, void
*/

public class main {

    public static void main(String[] args) throws Exception {
        String msg = "Test the viability of using System.out.println without an argument";
        System.out.println(msg);
        System.out.println();
        System.out.println();
        Checkers.theEnd(0);
    }
}
