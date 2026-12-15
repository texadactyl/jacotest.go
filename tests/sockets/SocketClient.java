import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.Socket;

public class SocketClient {

    private static final int SLEEP_TIME_MS = 300;
    private static final int CONNECT_RETRY_DELAY_MS = 100;
    private static final int MAX_CONNECT_ATTEMPTS = 50;
    private static final int TOTAL_MESSAGES = 10;
    private static final String MY_NAME = "SocketClient";
    private static final boolean DEBUGGING = false;

    private final PrintingSynced ps;

    public SocketClient(PrintingSynced ps) {
        this.ps = ps;
    }

    public void exec(int port) {
        ps.printLabeledMsg(MY_NAME, "Begin exec");

        try {
            InetAddress host = InetAddress.getLoopbackAddress();
            Socket connectedSocket = null;

            for (int attempt = 1; attempt <= MAX_CONNECT_ATTEMPTS; attempt++) {
                try {
                    connectedSocket = new Socket(host, port);
                    ps.printLabeledMsg(MY_NAME, "socket instantiated");
                    break;
                } catch (ConnectException ee) {
                    if (attempt == MAX_CONNECT_ATTEMPTS) {
                        throw new AssertionError("*** ERROR, Failed to connect to server after retries!", ee);
                    }
                    ps.printLabeledMsg(MY_NAME, "ConnectException, retrying connection");
                    Thread.sleep(CONNECT_RETRY_DELAY_MS);
                }
            }

            try (
                Socket socket = connectedSocket;
                DataOutputStream dataOut = new DataOutputStream(socket.getOutputStream());
                DataInputStream dataIn = new DataInputStream(socket.getInputStream())
            ) {
                ps.printLabeledMsg(MY_NAME, String.format("Connected %s", socket));

                for (int counter = 1; counter <= TOTAL_MESSAGES; counter++) {
                    String requestMessage = (counter == TOTAL_MESSAGES)
                        ? "exit"
                        : String.format("counter = %d", counter);

                    dataOut.writeUTF(requestMessage);
                    dataOut.flush();
                    if (DEBUGGING) {
                        ps.printLabeledMsg(MY_NAME, "DEBUG just sent a message to SocketServer");
                    }

                    Thread.sleep(SLEEP_TIME_MS);

                    String responseMessage = dataIn.readUTF();
                    if (DEBUGGING) {
                        ps.printLabeledMsg(MY_NAME, "DEBUG just received a message from SocketServer");
                    }
                    ps.printLabeledMsg(
                        MY_NAME,
                        String.format("Message response %d Received: %s", counter, responseMessage)
                    );

                    if (!responseMessage.equals(requestMessage)) {
                        throw new AssertionError(
                            String.format("*** %s: ERROR, request != response !", MY_NAME)
                        );
                    }
                }

                ps.printLabeledMsg(MY_NAME, "Each response matched the corresponding request");
            }
        } catch (InterruptedException ee) {
            Thread.currentThread().interrupt();
            ps.printStackTrace(ee);
            throw new AssertionError("*** ERROR, Unexpected InterruptedException while sleeping!", ee);
        } catch (IOException ee) {
            ps.printStackTrace(ee);
            throw new AssertionError("*** ERROR, Unexpected IOException!", ee);
        }

        ps.printLabeledMsg(MY_NAME, "Bye-bye");
    }
}
