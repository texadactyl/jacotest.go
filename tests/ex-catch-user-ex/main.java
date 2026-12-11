/*Jacotest-Catalogue
name: ex-catch-user-ex
desc: Test throwing and catching a user-defined custom Exception subclass (MyException).
keywords: MyException, custom-exception, Exception, extends, throw, try-catch
*/

// Hacked from https://www.geeksforgeeks.org/user-defined-custom-exception-in-java/?ref=rp

// A Class that represents user-defined exception
class MyException extends Exception {
    private String msg = "rubbish!";
	private static final long serialVersionUID = 42l;
    public MyException(String arg) {
        // Call constructor of parent Exception
        msg = arg;
    }
    public String getMsg() {
        return msg;
    }
}

// A Class that uses above MyException
public class main {

    public static void main(String args[]) {
        System.out.println("Throw a user-defined exception");

        boolean caught = false;
        try {
            throw new MyException("to MyException: saved for the end!");
        } catch (MyException ex) {
            System.out.println("Success - Caught a user-defined exception as expected");
            ex.printStackTrace();
            // Print the message from MyException object
            System.out.println(ex.getMsg());
            caught = true;
        }

        if (!caught) {
            System.out.println("*** ERROR *** Expected to catch a MyException !!!");
            System.out.println("************* No exception was thrown !!!");
            throw new AssertionError("failed to throw MyException");
        }
        Checkers.theEnd(0);
    }

}
