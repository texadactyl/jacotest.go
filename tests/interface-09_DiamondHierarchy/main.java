/*Jacotest-Catalogue
name: interface-09_DiamondHierarchy
desc: Test method resolution in a diamond interface inheritance hierarchy (I09Top, I09Left, I09Right, C09).
keywords: interface, diamond-hierarchy, inheritance, default-method, resolution
*/

public class main {
    public static void main(String[] args) {
        C09 c = new C09();
        System.out.println(c.who());
        Checkers.theEnd(0);
    }
}
