import java.net.InetSocketAddress;
import java.util.concurrent.CountDownLatch;

class HttpsWorker implements Runnable {

    public static final String TAG_SERVER = "server";
    public static final String TAG_CLIENT = "client";

    public static final String DEFAULT_KEYSTORE_PATH = "server-keystore.p12";
    public static final String DEFAULT_KEYSTORE_PASS = "changeit";
    public static final String DEFAULT_TRUSTSTORE_PATH = "client-truststore.p12";
    public static final String DEFAULT_TRUSTSTORE_PASS = "changeit";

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
