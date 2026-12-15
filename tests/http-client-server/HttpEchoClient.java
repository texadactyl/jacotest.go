import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class HttpEchoClient {

    private static final int SLEEP_TIME_MS = 300;
    private static final int TOTAL_MESSAGES = 10;
    private static final String MY_NAME = "HttpEchoClient";
    private static final boolean DEBUGGING = false;

    private final PrintingSynced ps;

    public HttpEchoClient(PrintingSynced ps) {
        this.ps = ps;
    }

    public void exec(InetSocketAddress address) {
        ps.printLabeledMsg(MY_NAME, "Begin exec");

        URI endpoint = URI.create(
            String.format("http://%s:%d/echo", address.getHostString(), address.getPort())
        );

        HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

        try {
            ps.printLabeledMsg(MY_NAME, "Target endpoint " + endpoint);

            for (int counter = 1; counter <= TOTAL_MESSAGES; counter++) {
                String requestMessage = (counter == TOTAL_MESSAGES)
                    ? "exit"
                    : String.format("counter = %d", counter);

                HttpRequest request = HttpRequest.newBuilder(endpoint)
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "text/plain; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(requestMessage, StandardCharsets.UTF_8))
                    .build();

                HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
                );

                if (DEBUGGING) {
                    ps.printLabeledMsg(MY_NAME, "DEBUG sent/received HTTP exchange");
                }

                if (response.statusCode() != 200) {
                    throw new AssertionError(
                        String.format("*** %s: ERROR, unexpected HTTP status %d !", MY_NAME, response.statusCode())
                    );
                }

                String responseMessage = response.body();
                ps.printLabeledMsg(
                    MY_NAME,
                    String.format("Message response %d Received: %s", counter, responseMessage)
                );

                if (!responseMessage.equals(requestMessage)) {
                    throw new AssertionError(
                        String.format("*** %s: ERROR, request != response !", MY_NAME)
                    );
                }

                Thread.sleep(SLEEP_TIME_MS);
            }

            ps.printLabeledMsg(MY_NAME, "Each response matched the corresponding request");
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
