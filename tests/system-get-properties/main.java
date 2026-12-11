/*Jacotest-Catalogue
name: system-get-properties
desc: Test System.getProperties() and java.util.Properties retrieval of JVM system properties.
keywords: System.getProperties, Properties, java.util.Properties, system-property
*/

import java.util.Properties;

public class main {

    static int errorCount = 0;

    public static void main(String[] args) {

        int errorCount= 0;
        Properties sysprops = System.getProperties();       
        //System.out.println(sysprops.toString());
        
        String[] keys = {"file.encoding", "java.library.path", "java.vm.name", "os.version", "user.timezone"};
        for (String key : keys) {
            String value1 = sysprops.getProperty(key);
            String value2 = System.getProperty(key);
            errorCount += check(key, value1, value2);
        }
        
        String curValue = System.getProperty("file.encoding");
        String oldValue = System.clearProperty("file.encoding");
        errorCount += check("file.encoding after getProperty + clearProperty", curValue, oldValue);
        curValue = System.getProperty("file.encoding");
        if (curValue != null) {
            errorCount += 1;
            System.out.println("*** ERROR, get + clear + get should have returned a null string");
        }
        
        Properties userprops = new Properties();
        userprops.setProperty("color", "orange");
        userprops.setProperty("sound", "soft");
        System.setProperties(userprops);
        curValue = System.getProperty("color");
        errorCount += check("color", "orange", curValue);
        
        curValue = System.getProperty("plant", "default");
        errorCount += check("plant", "default", curValue);

        Checkers.theEnd(errorCount);
    }

    static int check(String key, String expected, String observed) {
        if (expected == null && observed == null) {
            System.out.printf("%s: OK, both expected & observed are null\n", key);
            return 0;
        }
        if (expected == null) {
            System.out.printf("%s: *** ERROR, expected is null, observed: %s\n", key, observed);
            return 1;
        }
        if (observed == null) {
            System.out.printf("%s: *** ERROR, expected: %s, observed is null\n", key, expected);
            return 1;
        }
        if (expected.equals(observed)) {
            System.out.printf("%s: %s OK\n", key, expected);
            return 0;
        } else {
            System.out.printf("%s :*** ERROR", key);
            System.out.printf(", Expected: %s", expected);
            System.out.printf(", Observed: %s\n", observed);
            return 1;
        }
    }

}

