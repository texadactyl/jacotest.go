/*Jacotest-Catalogue
name: interface-11-private-try-catch
desc: Test private interface methods containing try-catch exception handling in I08 and C08.
keywords: interface, private-method, try-catch, exception, I08, C08
*/

public class main {
    public static void main(String[] args) {
        C08 c = new C08();
        System.out.println("ok C08 c = new C08();");
        String msg = c.greet("World");
        System.out.println(msg);

        // Static interface methods are not inherited by implementing classes; call via interface name
        System.out.println(I08.shout("Survival is success!"));
        Checkers.theEnd(0);
    }
}
