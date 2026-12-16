package StringFormatterApp;

import App.Server;
import StringFormatterApp.client.StringFormatterClient;
import StringFormatterApp.server.StringFormatterServer;
import StringFormatterApp.shared.ConfigReader;
import StringFormatterApp.shared.Protocol;

import java.io.IOException;

/**
 * Starts the server and one client in the same program, on the same computer.
 * <p>
 * This is handy for demos. In real use the server runs with ServerMain on one
 * computer and each client runs with ClientMain. Works like {@code StarterApp.Driver}.
 * See the System Design Specification, section 7.1.
 *
 * @author Client-Side Programmer
 * @version 1.0
 */
public class Driver {

    /**
     * Private constructor, because this class only holds the main method.
     */
    private Driver() {
    }

    /**
     * Starts the server, runs a client until the user quits, then stops the server.
     *
     * @param args not used
     * @throws IOException if the client or server has a network problem
     */
    public static void main(String[] args) throws IOException {
        ConfigReader serverConfig = new ConfigReader(Protocol.SERVER_CONFIG_FILE);
        int port = serverConfig.getInt("port", Protocol.DEFAULT_PORT);

        ConfigReader clientConfig = new ConfigReader(Protocol.CLIENT_CONFIG_FILE);
        String name = clientConfig.getString("name", Protocol.DEFAULT_NAME);

        // start the server in async mode, so this method carries on straight away
        Server server = new StringFormatterServer().start(port, true);

        // run the client on this computer until the user types 'quit'
        StringFormatterClient client = new StringFormatterClient(name);
        client.start(Protocol.DEFAULT_HOST, port);

        // the client has finished, so stop the server too
        server.stop();
    }
}
