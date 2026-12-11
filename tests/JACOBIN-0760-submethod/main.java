/*Jacotest-Catalogue
name: JACOBIN-0760-submethod
desc: Test invoking a method on a nested object field initialized inside a separate MotherClass.
keywords: MotherClass, submethod, object, field, method-invocation
*/


public class main {

    public static void main(String[] args) {
        MotherClass mc = new MotherClass();
        mc.init();
        if (mc.obj.dipsyDoo("ABC"))
            Checkers.theEnd(0);
        else {
            Checkers.theEnd(1);
        }
        Checkers.theEnd(0);
    }    

}
