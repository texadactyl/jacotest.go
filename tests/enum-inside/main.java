/*Jacotest-Catalogue
name: enum-inside
desc: Exercise an enum (Color) declared inside a class.
keywords: enum, Color, inner-enum
*/

public class main {

    // TODO: needs qualitative tests

	enum Color {
		RED,
		GREEN,
		BLUE;
	}
    public static void main(String[] args)
    {
        Color c1 = Color.RED;
        System.out.println(c1);
        
        Checkers.theEnd(0);
    }
}
