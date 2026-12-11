/*Jacotest-Catalogue
name: interface-01_DirectInterfaceDefault
desc: Test invoking a direct interface default method (I01.greet) on an implementing class (C01).
keywords: interface, default-method, invokeinterface, I01, C01
*/

public class main {
    public static void main(String[] args) {
        I01 x = new C01();
        System.out.println(x.greet());
        Checkers.theEnd(0);
    }
}
