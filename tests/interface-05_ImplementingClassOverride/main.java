/*Jacotest-Catalogue
name: interface-05_ImplementingClassOverride
desc: Test an implementing class (C05) overriding an interface default method (I05).
keywords: interface, default-method, override, implements
*/

public class main {
    public static void main(String[] args) {
        I05 x = new C05();
        System.out.println(x.greet());
        Checkers.theEnd(0);
    }
}
