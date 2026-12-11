/*Jacotest-Catalogue
name: JACOBIN-0369-simplified-0290
desc: Verify String.getBytes() conversion on a literal String.
keywords: String, getBytes, byte, array
*/

public class main {

  public static void main(String[] args) {
        String s1Text = "Mary had a little lamb";
        byte[] bText = s1Text.getBytes();
        Checkers.theEnd(0);
  }
}

