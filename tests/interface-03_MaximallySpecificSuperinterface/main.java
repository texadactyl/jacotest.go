/*Jacotest-Catalogue
name: interface-03_MaximallySpecificSuperinterface
desc: Test method resolution selecting the maximally specific superinterface default method (I03A, I03B, C03).
keywords: interface, superinterface, default-method, resolution, maximally-specific
*/

public class main {
    public static void main(String[] args) {
        I03B x = new C03();
        System.out.println(x.who());
        Checkers.theEnd(0);
    }
}
