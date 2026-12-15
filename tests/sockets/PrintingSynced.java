import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PrintingSynced {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public void printString(String msg) {
        synchronized (PrintingSynced.class) {
            String formattedTime = LocalDateTime.now().format(TIME_FORMATTER);
            System.out.println(formattedTime + " " + msg);
        }
    }

    public void printLabeledMsg(String label, String msg) {
        synchronized (PrintingSynced.class) {
            String formattedTime = LocalDateTime.now().format(TIME_FORMATTER);
            System.out.println(formattedTime + " " + label + ": " + msg);
        }
    }

    public void printStackTrace(Exception ee) {
        synchronized (PrintingSynced.class) {
            ee.printStackTrace();
        }
    }
}
