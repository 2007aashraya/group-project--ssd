package StringFormatterApp.client;

import StringFormatterApp.shared.ConfigReader;
import StringFormatterApp.shared.Protocol;

import java.io.IOException;
import java.net.ConnectException;

/**
 * Starts the String Formatter client.
 * <p>
 * It reads the host, port and name from {@code client.properties}
 * (or uses the defaults in {@link Protocol}), then connects to the server.
 * See the System Design Specification, sections 7.1 and 8.
 *
 * @author Client-Side Programmer
 * @version 1.0
 */
public class ClientMain {

    /**
     * Private constructor, because this class only holds the main method.
     */
    private ClientMain() {
    }

    /**
     * Reads the config file and starts the client.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        ConfigReader config = new ConfigReader(Protocol.CLIENT_CONFIG_FILE);
        String host = config.getString("host", Protocol.DEFAULT_HOST);
        int port = config.getInt("port", Protocol.DEFAULT_PORT);
        String name = config.getString("name", Protocol.DEFAULT_NAME);

        StringFormatterClient client = new StringFormatterClient(name);

        try {
            client.start(host, port);
        } catch (ConnectException e) {
            // the server is not running, or the host/port in client.properties is wrong
            System.out.println("Cannot connect to " + host + ":" + port + " - is the server running?");
        } catch (IOException e) {
            // any other network problem: show a short message, never a stack trace
            System.out.println("Connection error: " + e.getMessage());
        }
    }
}
