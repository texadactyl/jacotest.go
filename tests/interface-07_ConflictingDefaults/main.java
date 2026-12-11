/*Jacotest-Catalogue
name: interface-07_ConflictingDefaults
desc: Test resolving conflicting default methods from two interfaces (I07A, I07B) in implementing class C07.
keywords: interface, default-method, conflict, resolution, super
*/

public class main {
    public static void main(String[] args) {
        C07 c = new C07();
        System.out.println(c.greet());
        Checkers.theEnd(0);
    }
}
