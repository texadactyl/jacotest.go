/*Jacotest-Catalogue
name: interface-10-Invokeinterface
desc: Test INVOKEINTERFACE bytecode dispatch on interface methods with C08 and I08.
keywords: interface, invokeinterface, bytecode, I08, C08
*/

public class main {
    public static void main(String[] args) {
        C08 c = new C08();
        System.out.println("ok C08 c = new C08();");
        String msg = c.greet("World");
        System.out.println(msg);

        // Static interface methods are not inherited by implementing classes; call via interface name
        System.out.println(I08.shout("hi there"));
        Checkers.theEnd(0);
    }
}
