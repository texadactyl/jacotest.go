/*Jacotest-Catalogue
name: https-client-getter-1way
desc: Fetch a URL over HTTPS using java.net.http.HttpClient, HttpRequest, and HttpResponse.
keywords: https, HttpClient, HttpRequest, HttpResponse, URI, java.net.http, network
*/

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import javax.net.ssl.SSLSession;
import java.security.cert.Certificate;
import java.io.IOException;
import java.lang.InterruptedException;
import javax.net.ssl.SSLPeerUnverifiedException;

public class main {

    // TODO: needs qualitative tests

    private static final String GetURLString = "https://www.google.com/";
    private static final int timeout = 10000;
    private static final int stCodeOk = 200;

    public static void main(String[] args) {

        HttpResponse<String> response;
        Certificate[] certs;

        // Send request and receive response.
        try {
            HttpClient client = HttpClient
                    .newBuilder()
                    .connectTimeout(Duration.ofMillis(timeout))
                    .build();
            HttpRequest request = HttpRequest
                    .newBuilder()
                    .uri(URI.create(GetURLString))
                    .GET()
                    .build();
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException ex) {
            String errMsg = String.format("*** ERROR, HTTP client or request IOException: %s\n", ex.getMessage());
            throw new AssertionError(errMsg);
        } catch (InterruptedException ex) {
            String errMsg = String.format("*** ERROR, HTTP client or request InterruptedException: %s\n", ex.getMessage());
            throw new AssertionError(errMsg);
        }

        // Process response.
        int stCode = response.statusCode();
        if (stCode == stCodeOk) {
            System.out.println(response.headers());
            Optional<SSLSession> optSSLSession = response.sslSession();
            SSLSession sslSession = optSSLSession.get();
            System.out.printf("\n\nProtocol: %s\n\n", sslSession.getProtocol());
            try {
                certs = sslSession.getPeerCertificates();
            } catch (SSLPeerUnverifiedException ex) {
                String errMsg = String.format("*** ERROR, sslSession.getPeerCertificates SSLPeerUnverifiedException: %s\n", ex.getMessage());
                throw new AssertionError(errMsg);
            }
            int counter = 0;
            for (Certificate cert : certs) {
                counter++;
                System.out.printf("\n+++++ Certificate #%d +++++\n\n", counter);
                System.out.println(cert.toString());
            }
        } else {
            String errMsg = String.format("*** ERROR, HTTP response status code: %d\n", stCode);
            throw new AssertionError(errMsg);
        }
        
        Checkers.theEnd(0);

    } // public static void main(String[] args)

}
