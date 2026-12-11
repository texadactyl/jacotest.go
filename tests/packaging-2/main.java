/*Jacotest-Catalogue
name: packaging-2
desc: Test importing and using a class from a nested package (middle.pkgcalc.Calculator).
keywords: package, import, middle.pkgcalc, Calculator
*/

import middle.pkgcalc.Calculator;

public class main {

    public static void main(String args[]) {
        int errorCount = 0;
        System.out.println("Testing the use of import middle.pkgcalc.Calculator");
        Calculator obj = new Calculator();
        int result = obj.add(100, 200);
        errorCount += Checkers.checker("result: 100 + 200 = 300", 300, result);
        
        Checkers.theEnd(errorCount);
    }

}

