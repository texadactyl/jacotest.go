/*Jacotest-Catalogue
name: interface-02_ObjectMethod
desc: Test calling a java.lang.Object method (toString) through an interface reference (I02).
keywords: interface, Object, toString, invokeinterface, I02, C02
*/

public class main {
    public static void main(String[] args) {
        I02 x = new C02();
        // Call toString(), which is a java.lang.Object method, via interface ref
        System.out.println(x.toString());
        Checkers.theEnd(0);
    }
}
