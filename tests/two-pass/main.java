/*Jacotest-Catalogue
name: two-pass
desc: Exercise a two-pass assembler implementation via subordinate TwoPassAssembler class.
keywords: assembler, TwoPassAssembler, two-pass, parsing
*/

// hacked from https://www.pracspedia.com/SPCC/2passjava.html

public class main {

    // TODO: needs qualitative tests

	public static void main(String args[]) throws Exception {
		TwoPassAssembler.initializeTables();
		System.out.println("====== PASS 1 ======\n");
		TwoPassAssembler.pass1();
		System.out.println("\n====== PASS 2 ======\n");
		TwoPassAssembler.pass2();
		
		Checkers.theEnd(0);
	}
	
}
