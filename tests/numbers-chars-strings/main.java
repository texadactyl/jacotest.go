/*Jacotest-Catalogue
name: numbers-chars-strings
desc: Test member functions of Character, Double, Integer, and String via subordinate Proc* classes.
keywords: Character, Double, Integer, String, ProcCharacter, ProcDouble, ProcInteger, ProcString
*/

public class main {

    public static void main(String[] args) throws Exception {
        String msg = "Member function tests for Character, Double, Integer, and String";
        System.out.println(msg);

        int errorCount = 0;

        errorCount += ProcCharacter.procCharacter();
        errorCount += ProcDouble.procDouble();
        errorCount += ProcInteger.procInteger();
        errorCount += ProcString.procString();

        Checkers.theEnd(errorCount);
    }
}
