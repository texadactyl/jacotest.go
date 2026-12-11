/*Jacotest-Catalogue
name: fannkuch-mini
desc: Reduced version of the fannkuch-redux permutation-flipping benchmark using subordinate fannkuchmini class.
keywords: fannkuch, permutation, benchmark, array
*/

// fannkuchmini is a reduced source from benchmark-game-fannkuch

public class main {

    public static void main(String[] args) {
    
        fannkuchmini fanny = new fannkuchmini();
        fanny.execute();
        Checkers.theEnd(0);
    }

}
