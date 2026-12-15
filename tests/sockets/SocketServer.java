import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class SocketServer {

    private static final int ACCEPT_TIMEOUT_MS = 3000;
    private static final int RETRY_SLEEP_MS = 200;
    private static final int MAX_ACCEPT_ATTEMPTS = 20;
    private static final String MY_NAME = "SocketServer";

    private final PrintingSynced ps;

    public SocketServer(PrintingSynced ps) {
        this.ps = ps;
    }

    public void exec(int port) {
        try (ServerSocket server = new ServerSocket(port)) {
            server.setSoTimeout(ACCEPT_TIMEOUT_MS);
            ps.printLabeledMsg(MY_NAME, server.toString());
            ps.printLabeledMsg(MY_NAME, "Waiting for a client connection request .....");

            Socket socket = null;
            for (int attempt = 1; attempt <= MAX_ACCEPT_ATTEMPTS; attempt++) {
                try {
                    socket = server.accept();
                    break;
                } catch (SocketTimeoutException ex) {
                    if (attempt == MAX_ACCEPT_ATTEMPTS) {
                        throw new AssertionError("*** ERROR, Timed out waiting for client connection!");
                    }
                    Thread.sleep(RETRY_SLEEP_MS);
                }
            }

            ps.printLabeledMsg(MY_NAME, "Connection accepted");

            try (
                Socket acceptedSocket = socket;
                DataInputStream dataIn = new DataInputStream(acceptedSocket.getInputStream());
                DataOutputStream dataOut = new DataOutputStream(acceptedSocket.getOutputStream())
            ) {
                ps.printLabeledMsg(MY_NAME, "Waiting for client socketMessages .....");
                int counter = 0;
                while (true) {
                    String socketMessage = dataIn.readUTF();
                    ps.printLabeledMsg(MY_NAME, String.format("Message %d Received: %s", ++counter, socketMessage));

                    dataOut.writeUTF(socketMessage);
                    dataOut.flush();

                    if ("exit".equalsIgnoreCase(socketMessage)) {
                        break;
                    }
                }
                ps.printLabeledMsg(MY_NAME, "Exit request received");
            }
        } catch (InterruptedException ee) {
            Thread.currentThread().interrupt();
            ps.printStackTrace(ee);
            throw new AssertionError("*** ERROR, unexpected InterruptedException while sleeping!", ee);
        } catch (IOException ee) {
            ps.printStackTrace(ee);
            throw new AssertionError("*** ERROR, unexpected IOException!", ee);
        }

        ps.printLabeledMsg(MY_NAME, "Bye-bye");
    }
}
