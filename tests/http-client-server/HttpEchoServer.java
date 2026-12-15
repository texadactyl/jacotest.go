import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class HttpEchoServer {

    private static final int BACKLOG = 10;
    private static final int STOP_DELAY_SECONDS = 0;
    private static final long WAIT_TIMEOUT_SECONDS = 15;
    private static final String MY_NAME = "HttpEchoServer";

    private final PrintingSynced ps;

    public HttpEchoServer(PrintingSynced ps) {
        this.ps = ps;
    }

    public void exec(InetSocketAddress address) {
        CountDownLatch exitLatch = new CountDownLatch(1);
        AtomicInteger counter = new AtomicInteger(0);
        HttpServer server = null;

        try {
            server = HttpServer.create(address, BACKLOG);
            server.createContext("/echo", (HttpExchange exchange) -> handleEcho(exchange, counter, exitLatch));
            server.setExecutor(null); // default executor
            server.start();

            ps.printLabeledMsg(MY_NAME, "Listening on http://" + address.getHostString() + ":" + address.getPort() + "/echo");

            boolean receivedExit = exitLatch.await(WAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!receivedExit) {
                throw new AssertionError("*** ERROR, Timed out waiting for client exit request!");
            }

            ps.printLabeledMsg(MY_NAME, "Exit request received");
        } catch (InterruptedException ee) {
            Thread.currentThread().interrupt();
            ps.printStackTrace(ee);
            throw new AssertionError("*** ERROR, Interrupted while waiting for exit request!", ee);
        } catch (IOException ee) {
            ps.printStackTrace(ee);
            throw new AssertionError("*** ERROR, Unexpected IOException in server!", ee);
        } finally {
            if (server != null) {
                server.stop(STOP_DELAY_SECONDS);
            }
        }

        ps.printLabeledMsg(MY_NAME, "Bye-bye");
    }

    private void handleEcho(HttpExchange exchange, AtomicInteger counter, CountDownLatch exitLatch) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
            return;
        }

        String requestMessage;
        try (InputStream bodyStream = exchange.getRequestBody()) {
            requestMessage = new String(bodyStream.readAllBytes(), StandardCharsets.UTF_8);
        }

        int msgNum = counter.incrementAndGet();
        ps.printLabeledMsg(MY_NAME, String.format("Message %d Received: %s", msgNum, requestMessage));

        byte[] responseBytes = requestMessage.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(200, responseBytes.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(responseBytes);
        }

        if ("exit".equalsIgnoreCase(requestMessage.trim())) {
            exitLatch.countDown();
        }
    }
}