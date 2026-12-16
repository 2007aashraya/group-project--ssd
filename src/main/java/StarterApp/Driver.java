package StarterApp;

import App.Application;
import App.Client;
import App.Server;
import java.io.IOException;

/**
 * <p>
 * Example driver for the starter application.
 * </p>
 * <p>
 * This driver starts the server and client from within the same program, on the same machine.
 * </p>
 * <p>
 * In practice the server would normally be started on a different machine from the clients.
 * </p>
 *
 * @author mdixon
 */
public class Driver {

    public final static void main(String[] args) throws IOException {

        // create and start the server, in async mode (so this is non-blocking)
        Server s = new StarterServer().start(Application.DEFAULT_PORT, true);

        // create a client to communicate with the server
        Client client = new StarterClient();
        client.start(null, Application.DEFAULT_PORT);   // null indicates the 'loopback address', i.e. connect to the server running on localhost

        // client has finished,so stop the server
        s.stop();
    }
}
