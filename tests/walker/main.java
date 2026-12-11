/*Jacotest-Catalogue
name: walker
desc: Walk a filesystem directory tree using java.nio.file.Files, Path, Paths, and subordinate SFV FileVisitor.
keywords: Files, Path, Paths, FileVisitor, SFV, java.nio.file, directory-walk
*/

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class main {

    // TODO: needs qualitative tests
    
    public static void main(String[] args) throws IOException {
        Path treetop = Paths.get("../packaging-1");
        treetop = treetop.toAbsolutePath().normalize();
        Files.walkFileTree(treetop, new SFV());
        
        Checkers.theEnd(0);

    }
}
