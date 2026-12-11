/*Jacotest-Catalogue
name: interface-04_SuperinterfaceAbstract
desc: Test abstract method resolution through a superinterface/subinterface hierarchy (I04Super, I04Sub, C04).
keywords: interface, superinterface, abstract, method-resolution
*/

public class main {
    public static void main(String[] args) {
        I04Super x = new C04();
        System.out.println(x.act());
        Checkers.theEnd(0);
    }
}
