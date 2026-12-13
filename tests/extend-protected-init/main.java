/*Jacotest-Catalogue
name: extend-protected-init
desc: Demonstrate the ability to execute a protected <init> in the context of a subclass.
keywords: extends, protected, inheritance, visitFile, FileVisitResult
*/

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;

class ParentVisitor extends SimpleFileVisitor<Path> {
    @Override
    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
        System.out.println("visitFile: " + file.toString());
        return FileVisitResult.CONTINUE;
    }
}

public class main {

    static class ChildVisitor extends ParentVisitor {
        // Deliberately inherits visitFile.
    }

    public static void main(String[] args) throws IOException {
    	Path path;
        Path root = Paths.get(".").toAbsolutePath();
        path = Files.walkFileTree(root, new ChildVisitor());
        System.out.println("main: " + path.toString());
    }
}
