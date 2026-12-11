/*Jacotest-Catalogue
name: enum-simple
desc: Exercise basic enum declaration, constants, and operations.
keywords: enum, Color
*/

public class main {

	enum Color {
		RED,
		GREEN,
		BLUE;
	}
	
    public static void main(String[] args)
    {
        int errorCount = 0;
        Color red = Color.RED;
        String str = String.valueOf(red);
        errorCount += Checkers.checker("RED", "RED", str);
        
        Checkers.theEnd(errorCount);
    }
}
