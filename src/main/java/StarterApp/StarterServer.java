package StarterApp;

import App.*;

import java.io.IOException;

/**
 * A {@link Server} ready to be edited with logic.
 *
 * <p>
 * Use this as the starting point for the server code.
 * </p>
 *
 * @author mdixon
 */
public class StarterServer extends Server {

    @Override
    public void applyLogic(DataChannel channel) throws IOException, ErrorReportException {

        // This code should call methods on the 'channel' parameter to communicate with the client.

        while (true) {
            // handle the next request
            try {
                // read the request from the client
                String msg = channel.receiveString("message from client");

                // decide what to do based on message, for now just send the same value back to the client
                channel.sendString(msg);

            } catch (ProtocolViolationException e) {
                // handle a protocol violation, and attempt to continue to process new requests
                outputln(e.getMessage());
            }
        }

    }

    /**
     * Constructor
     */
    public StarterServer() {

        // init any attributes etc. here
    }
}
