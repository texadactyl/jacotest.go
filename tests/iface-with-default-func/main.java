/*Jacotest-Catalogue
name: iface-with-default-func
desc: Exercise an interface with default methods implemented by BronzeClass and verified via assertions.
keywords: interface, default-method, assert, var, BronzeClass
*/

public class main {

    public static void main(String[] args) {
        int result = -1;
        var bc = new BronzeClass();
        result = bc.returnAnInt();
        assert (result == 42);
        result = bc.bcReturnAnInt();
        assert (result == 42);
        
        Checkers.theEnd(0);
    }

}

interface BronzeFace {
    default int returnAnInt() {
        return 42;
    }
}

class BronzeClass implements BronzeFace {
    int bcReturnAnInt() {
        return returnAnInt();
    }
}
