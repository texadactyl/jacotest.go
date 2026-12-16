/*Jacotest-Catalogue
name: https-client-server-1way
desc: Exercise HTTPS client-server communication using java.net.http and javax.net.ssl.SSLServerSocket.
keywords: https, ssl, tls, HttpClient, SSLServerSocket, SSLContext, test
*/

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.util.concurrent.CountDownLatch;

public class main {

    private static final String MY_NAME = "main";

    public static final String DEFAULT_KEYSTORE_PATH = "server-keystore.p12";
    public static final String DEFAULT_KEYSTORE_PASS = "changeit";
    public static final String DEFAULT_TRUSTSTORE_PATH = "client-truststore.p12";
    public static final String DEFAULT_TRUSTSTORE_PASS = "changeit";

    private static int reserveEphemeralPort() throws IOException {
        try (ServerSocket probe = new ServerSocket(0)) {
            probe.setReuseAddress(true);
            return probe.getLocalPort();
        }
    }

    public static void main(String[] args) {
        String msg = "HTTPS tests with a parent thread (main) and 2 child threads (server, client)";
        System.out.println(msg);

        PrintingSynced ps = new PrintingSynced();

        try {
            int port = reserveEphemeralPort();
            InetSocketAddress address = new InetSocketAddress("127.0.0.1", port);
            CountDownLatch serverListening = new CountDownLatch(1);

            Thread serverThread = new Thread(
                new HttpsWorker(HttpsWorker.TAG_SERVER, address, ps, serverListening),
                HttpsWorker.TAG_SERVER
            );
            Thread clientThread = new Thread(
                new HttpsWorker(HttpsWorker.TAG_CLIENT, address, ps, serverListening),
                HttpsWorker.TAG_CLIENT
            );

            ps.printLabeledMsg(MY_NAME, "Server and client threads created; starting them now on " + address);
            serverThread.start();
            clientThread.start();

            ps.printLabeledMsg(MY_NAME, "Waiting for server and client threads to end");
            serverThread.join();
            ps.printLabeledMsg(MY_NAME, "server joined");
            clientThread.join();
            ps.printLabeledMsg(MY_NAME, "client joined");

            ps.printLabeledMsg(MY_NAME, "End");
            Checkers.theEnd(0);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            ps.printStackTrace(ex);
            throw new AssertionError("*** ERROR, Interrupted while waiting for worker threads!", ex);
        } catch (IOException ex) {
            ps.printStackTrace(ex);
            throw new AssertionError("*** ERROR, Failed to allocate TCP port!", ex);
        }
    }
}

class HttpsWorker implements Runnable {

    public static final String TAG_SERVER = "server";
    public static final String TAG_CLIENT = "client";

    private final String name;
    private final InetSocketAddress address;
    private final PrintingSynced ps;
    private final CountDownLatch serverListening;

    HttpsWorker(String argName, InetSocketAddress address, PrintingSynced ps, CountDownLatch serverListening) {
        this.name = argName;
        this.address = address;
        this.ps = ps;
        this.serverListening = serverListening;
    }

    @Override
    public void run() {
        ps.printLabeledMsg(name, "run() called");
        if (TAG_SERVER.equals(name)) {
            new HttpsEchoServer(ps, serverListening).exec(address);
        } else {
            new HttpsEchoClient(ps, serverListening).exec(address);
        }
        ps.printLabeledMsg(name, "run() finished");
    }
}
