/*Jacotest-Catalogue
name: JACOBIN-0288-aastore-field-type
desc: Verify AASTORE bytecode handling when storing a String into a 2D String array.
keywords: aastore, array, 2D, String, String.valueOf, bytecode
*/

public class main {

    public static void main(String[] args) {
    
    	System.out.println("Does AASTORE report the wrong field type?");
        String[][] s2d = new String[3][4];
        s2d[0][0] = String.valueOf(42);
    	System.out.println("Not if we got this far.");
    	
    	Checkers.theEnd(0);

    }
    
}
