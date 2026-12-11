/*Jacotest-Catalogue
name: interface-06_SuperclassImplements
desc: Test method resolution when a superclass (SuperBase) implements an interface method for a subclass (C06).
keywords: interface, superclass, inheritance, implements, SuperBase
*/

public class main {
    public static void main(String[] args) {
        I06 x = new C06();
        System.out.println(x.runTask());
        Checkers.theEnd(0);
    }
}
