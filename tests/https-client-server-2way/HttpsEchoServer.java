import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManagerFactory;

public class HttpsEchoServer {

    private static final int ACCEPT_TIMEOUT_MS = 3000;
    private static final int MAX_ACCEPT_ATTEMPTS = 10;
    private static final int MAX_HEADER_BYTES = 8192;
    private static final String MY_NAME = "HttpsEchoServer";
    private static final String DEFAULT_SERVER_TRUSTSTORE_PATH = "server-truststore.p12";
    private static final String DEFAULT_SERVER_TRUSTSTORE_PASS = "changeit";

    private final PrintingSynced ps;
    private final CountDownLatch serverListening;

    public HttpsEchoServer(PrintingSynced ps, CountDownLatch serverListening) {
        this.ps = ps;
        this.serverListening = serverListening;
    }
    
    private SSLContext buildServerSslContext() throws IOException, GeneralSecurityException {
        String keyStorePath = System.getProperty("test.keystore.path", HttpsWorker.DEFAULT_KEYSTORE_PATH);
        char[] keyStorePass = System.getProperty("test.keystore.pass", HttpsWorker.DEFAULT_KEYSTORE_PASS).toCharArray();

        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (InputStream in = Files.newInputStream(Path.of(keyStorePath))) {
            keyStore.load(in, keyStorePass);
        }

        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(keyStore, keyStorePass);

        // Trust anchors used to verify the client certificate.
        String trustStorePath = System.getProperty("test.server.truststore.path", DEFAULT_SERVER_TRUSTSTORE_PATH);
        char[] trustStorePass = System.getProperty("test.server.truststore.pass", DEFAULT_SERVER_TRUSTSTORE_PASS).toCharArray();

        KeyStore trustStore = KeyStore.getInstance("PKCS12");
        try (InputStream in = Files.newInputStream(Path.of(trustStorePath))) {
            trustStore.load(in, trustStorePass);
        }

        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(trustStore);

        SSLContext ctx = SSLContext.getInstance("TLS");
        ctx.init(kmf.getKeyManagers(), tmf.getTrustManagers(), null);
        return ctx;
    }

    public void exec(InetSocketAddress address) {
        AtomicInteger counter = new AtomicInteger(0);

        try {
            SSLContext sslContext = buildServerSslContext();
            SSLServerSocketFactory factory = sslContext.getServerSocketFactory();

            try (SSLServerSocket serverSocket = (SSLServerSocket) factory.createServerSocket()) {
				serverSocket.setReuseAddress(true);
                serverSocket.setNeedClientAuth(true); // handshake fails without a trusted client certificate
                serverSocket.bind(address);
                serverSocket.setSoTimeout(ACCEPT_TIMEOUT_MS);

                ps.printLabeledMsg(
                    MY_NAME,
                    "Listening on https://" + address.getHostString() + ":" + address.getPort() + "/echo"
                );
                serverListening.countDown();
                
                ps.printLabeledMsg(
                    MY_NAME,
                    "Listening on https://" + address.getHostString() + ":" + address.getPort() + "/echo"
                );

                boolean shouldExit = false;
                while (!shouldExit) {
                    SSLSocket clientSocket = acceptWithRetry(serverSocket);
                    ps.printLabeledMsg(MY_NAME, "TLS connection accepted");
                    shouldExit = handleClientConnection(clientSocket, counter);
                }

                ps.printLabeledMsg(MY_NAME, "Exit request received");
            }
        } catch (GeneralSecurityException ee) {
            ps.printStackTrace(ee);
            throw new AssertionError("*** ERROR, TLS initialization failure in server!", ee);
        } catch (IOException ee) {
            ps.printStackTrace(ee);
            throw new AssertionError("*** ERROR, Unexpected IOException in server!", ee);
        }

        ps.printLabeledMsg(MY_NAME, "Bye-bye");
    }

    private SSLSocket acceptWithRetry(SSLServerSocket serverSocket) throws IOException {
        for (int attempt = 1; attempt <= MAX_ACCEPT_ATTEMPTS; attempt++) {
            try {
                return (SSLSocket) serverSocket.accept();
            } catch (SocketTimeoutException ex) {
                if (attempt == MAX_ACCEPT_ATTEMPTS) {
                    throw new AssertionError("*** ERROR, Timed out waiting for HTTPS client connection!", ex);
                }
            }
        }
        throw new AssertionError("*** ERROR, Unreachable accept loop exit");
    }

    private boolean handleClientConnection(SSLSocket socket, AtomicInteger counter) throws IOException {
        boolean exitRequested = false;

        try (
            SSLSocket managedSocket = socket;
            InputStream in = new BufferedInputStream(managedSocket.getInputStream());
            OutputStream out = new BufferedOutputStream(managedSocket.getOutputStream())
        ) {
            managedSocket.startHandshake(); // surfaces the real reason if the client is rejected
            ps.printLabeledMsg(
                MY_NAME,
                String.format("Client authenticated as %s", managedSocket.getSession().getPeerPrincipal().getName())
            );

            // Handle HTTP/1.1 requests on this TLS connection until client closes or sends "exit"
            while (true) {
                HttpRequestData req = readHttpRequest(in);
                if (req == null) {
                    break;
                }

                if (!"POST".equalsIgnoreCase(req.method) || !"/echo".equals(req.path)) {
                    writeHttpResponse(out, 405, "Method Not Allowed", new byte[0], true);
                    break;
                }

                String requestMessage = new String(req.body, StandardCharsets.UTF_8);
                int msgNum = counter.incrementAndGet();
                ps.printLabeledMsg(MY_NAME, String.format("Message %d Received: %s", msgNum, requestMessage));

                byte[] responseBytes = requestMessage.getBytes(StandardCharsets.UTF_8);
                boolean isExit = "exit".equalsIgnoreCase(requestMessage.trim());
                writeHttpResponse(out, 200, "OK", responseBytes, isExit);

                if (isExit) {
                    exitRequested = true;
                    break;
                }
            }
        }

        return exitRequested;
    }

    private HttpRequestData readHttpRequest(InputStream in) throws IOException {
        ByteArrayOutputStream headerBuf = new ByteArrayOutputStream();
        int prev3 = 0, prev2 = 0, prev1 = 0;
        boolean foundHeaders = false;

        while (headerBuf.size() < MAX_HEADER_BYTES) {
            int b = in.read();
            if (b == -1) {
                if (headerBuf.size() == 0) {
                    return null; // clean EOF between requests
                }
                throw new IOException("Unexpected EOF while reading HTTP headers");
            }
            headerBuf.write(b);
            if (prev3 == '\r' && prev2 == '\n' && prev1 == '\r' && b == '\n') {
                foundHeaders = true;
                break;
            }
            prev3 = prev2;
            prev2 = prev1;
            prev1 = b;
        }

        if (!foundHeaders) {
            throw new IOException("Malformed or oversized HTTP request header");
        }

        String headerText = headerBuf.toString(StandardCharsets.ISO_8859_1);
        String[] lines = headerText.split("\r\n");
        if (lines.length == 0 || lines[0].isBlank()) {
            throw new IOException("Empty HTTP request line");
        }

        String[] requestLineParts = lines[0].split(" ");
        if (requestLineParts.length < 2) {
            throw new IOException("Invalid HTTP request line: " + lines[0]);
        }

        String method = requestLineParts[0];
        String path = requestLineParts[1];
        int contentLength = 0;

        for (int i = 1; i < lines.length; i++) {
            String line = lines[i];
            int colon = line.indexOf(':');
            if (colon > 0) {
                String name = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
                String value = line.substring(colon + 1).trim();
                if ("content-length".equals(name)) {
                    contentLength = Integer.parseInt(value);
                }
            }
        }

        if (contentLength < 0 || contentLength > 1024 * 1024) {
            throw new IOException("Invalid Content-Length: " + contentLength);
        }

        byte[] body = in.readNBytes(contentLength);
        if (body.length != contentLength) {
            throw new IOException("Unexpected EOF while reading HTTP request body");
        }

        return new HttpRequestData(method, path, body);
    }

    private void writeHttpResponse(
        OutputStream out,
        int statusCode,
        String reasonPhrase,
        byte[] body,
        boolean closeConnection
    ) throws IOException {
        StringBuilder headers = new StringBuilder()
            .append("HTTP/1.1 ").append(statusCode).append(" ").append(reasonPhrase).append("\r\n")
            .append("Content-Type: text/plain; charset=utf-8\r\n")
            .append("Content-Length: ").append(body.length).append("\r\n");

        if (closeConnection) {
            headers.append("Connection: close\r\n");
        }
        headers.append("\r\n");

        out.write(headers.toString().getBytes(StandardCharsets.ISO_8859_1));
        if (body.length > 0) {
            out.write(body);
        }
        out.flush();
    }

    private static final class HttpRequestData {
        final String method;
        final String path;
        final byte[] body;

        HttpRequestData(String method, String path, byte[] body) {
            this.method = method;
            this.path = path;
            this.body = body;
        }
    }
}
