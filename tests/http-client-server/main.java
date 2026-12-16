/*Jacotest-Catalogue
name: http-client-server
desc: Exercise plain HTTP client-server communication using java.net.http and com.sun.net.httpserver.
keywords: http, HttpClient, HttpRequest, HttpResponse, HttpServer, test
*/

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;

public class main {

    private static final String MY_NAME = "main";

    private static int reserveEphemeralPort() throws IOException {
        try (ServerSocket probe = new ServerSocket(0)) {
            probe.setReuseAddress(true);
            return probe.getLocalPort();
        }
    }

    public static void main(String[] args) {
        String msg = "HTTP tests with a parent thread (main) and 2 child threads (server, client)";
        System.out.println(msg);

        PrintingSynced ps = new PrintingSynced();

        try {
            int port = reserveEphemeralPort();
            InetSocketAddress address = new InetSocketAddress("127.0.0.1", port);

            Thread serverThread = new Thread(
                new HttpWorker(HttpWorker.TAG_SERVER, address, ps),
                HttpWorker.TAG_SERVER
            );
            Thread clientThread = new Thread(
                new HttpWorker(HttpWorker.TAG_CLIENT, address, ps),
                HttpWorker.TAG_CLIENT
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

class HttpWorker implements Runnable {

    public static final String TAG_SERVER = "server";
    public static final String TAG_CLIENT = "client";

    private final String name;
    private final InetSocketAddress address;
    private final PrintingSynced ps;

    HttpWorker(String argName, InetSocketAddress address, PrintingSynced ps) {
        this.name = argName;
        this.address = address;
        this.ps = ps;
    }

    @Override
    public void run() {
        ps.printLabeledMsg(name, "run() called");
        if (TAG_SERVER.equals(name)) {
            new HttpEchoServer(ps).exec(address);
        } else {
            new HttpEchoClient(ps).exec(address);
        }
        ps.printLabeledMsg(name, "run() finished");
    }
}
