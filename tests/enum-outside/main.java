/*Jacotest-Catalogue
name: enum-outside
desc: Exercise an enum (Color) declared outside any class.
keywords: enum, Color, top-level-enum
*/

// A simple enum example where enum is declared
// outside any class (Note enum keyword instead of
// class keyword)
 
enum Color {
    RED,
    GREEN,
    BLUE;
}
 
public class main {

    // TODO: needs qualitative tests

    public static void main(String[] args)
    {
        Color c1 = Color.RED;
        System.out.println(c1);
        
        Checkers.theEnd(0);
    }
}
