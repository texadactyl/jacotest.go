/*Jacotest-Catalogue
name: sockets
desc: Exercise TCP client-server socket communication using ServerSocket, SocketServer, and SocketClient.
keywords: socket, ServerSocket, SocketClient, SocketServer, TCP, network, IOException
*/

import java.io.IOException;
import java.net.ServerSocket;

public class main {

    private static final String MY_NAME = "main";

    private static int reserveEphemeralPort() throws IOException {
        try (ServerSocket probe = new ServerSocket(0)) {
            return probe.getLocalPort();
        }
    }

    public static void main(String[] args) {
        String msg = "Socket tests with a parent thread (main) and 2 child threads (server, client)";
        System.out.println(msg);

        PrintingSynced ps = new PrintingSynced();

        try {
            int port = reserveEphemeralPort();

            Thread serverThread = new Thread(
                new SocketWorker(SocketWorker.TAG_SERVER, port, ps),
                SocketWorker.TAG_SERVER
            );
            Thread clientThread = new Thread(
                new SocketWorker(SocketWorker.TAG_CLIENT, port, ps),
                SocketWorker.TAG_CLIENT
            );

            ps.printLabeledMsg(MY_NAME, "Server and client threads created; starting them now on port " + port);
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
            ps.printLabeledMsg(MY_NAME, "Interrupted !!");
            throw new AssertionError("*** ERROR, Interrupted while waiting for worker threads!", ex);
        } catch (IOException ex) {
            ps.printStackTrace(ex);
            throw new AssertionError("*** ERROR, Failed to allocate TCP port!", ex);
        }
    }
}

class SocketWorker implements Runnable {

    public static final String TAG_SERVER = "server";
    public static final String TAG_CLIENT = "client";

    private final String name;
    private final int port;
    private final PrintingSynced ps;

    SocketWorker(String argName, int argPort, PrintingSynced ps) {
        this.name = argName;
        this.port = argPort;
        this.ps = ps;
    }

    @Override
    public void run() {
        ps.printLabeledMsg(name, "run() called");
        if (TAG_SERVER.equals(name)) {
            new SocketServer(ps).exec(port);
        } else {
            new SocketClient(ps).exec(port);
        }
        ps.printLabeledMsg(name, "run() finished");
    }
}
