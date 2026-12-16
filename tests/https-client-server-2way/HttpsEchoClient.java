import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

public class HttpsEchoClient {

    private static final int SLEEP_TIME_MS = 300;
    private static final int TOTAL_MESSAGES = 10;
    private static final String MY_NAME = "HttpsEchoClient";
    private static final boolean DEBUGGING = false;
    private static final String DEFAULT_CLIENT_KEYSTORE_PATH = "client-keystore.p12";
    private static final String DEFAULT_CLIENT_KEYSTORE_PASS = "changeit";

	private final PrintingSynced ps;
    private final CountDownLatch serverListening;

    public HttpsEchoClient(PrintingSynced ps, CountDownLatch serverListening) {
        this.ps = ps;
        this.serverListening = serverListening;
    }
    
    private SSLContext buildClientSslContext() throws IOException, GeneralSecurityException {
        String trustStorePath = System.getProperty("test.truststore.path", HttpsWorker.DEFAULT_TRUSTSTORE_PATH);
        char[] trustStorePass = System.getProperty("test.truststore.pass", HttpsWorker.DEFAULT_TRUSTSTORE_PASS).toCharArray();

        KeyStore trustStore = KeyStore.getInstance("PKCS12");
        try (InputStream in = Files.newInputStream(Path.of(trustStorePath))) {
            trustStore.load(in, trustStorePass);
        }

        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(trustStore);

        // Private key and certificate that identify this client to the server.
        String keyStorePath = System.getProperty("test.client.keystore.path", DEFAULT_CLIENT_KEYSTORE_PATH);
        char[] keyStorePass = System.getProperty("test.client.keystore.pass", DEFAULT_CLIENT_KEYSTORE_PASS).toCharArray();

        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (InputStream in = Files.newInputStream(Path.of(keyStorePath))) {
            keyStore.load(in, keyStorePass);
        }

        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(keyStore, keyStorePass);

        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(kmf.getKeyManagers(), tmf.getTrustManagers(), null);
        return ctx;
    }

    public void exec(InetSocketAddress address) {
        ps.printLabeledMsg(MY_NAME, "Begin exec");

        URI endpoint = URI.create(
            String.format("https://%s:%d/echo", address.getHostString(), address.getPort())
        );

        try {
            SSLContext sslContext = buildClientSslContext();

            HttpClient client = HttpClient.newBuilder()
                .sslContext(sslContext)
                .connectTimeout(Duration.ofSeconds(5))
                .build();

            ps.printLabeledMsg(MY_NAME, "Target endpoint " + endpoint);

            for (int counter = 1; counter <= TOTAL_MESSAGES; counter++) {
            
				if (!serverListening.await(10, TimeUnit.SECONDS)) {
                	throw new AssertionError("*** ERROR, Timed out waiting for server to start listening!");
            	}
            	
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
                    ps.printLabeledMsg(MY_NAME, "DEBUG sent/received HTTPS exchange");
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
        } catch (GeneralSecurityException ee) {
            ps.printStackTrace(ee);
            throw new AssertionError("*** ERROR, TLS initialization failure in client!", ee);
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
