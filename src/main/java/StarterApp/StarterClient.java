package StarterApp;

import App.Client;
import App.DataChannel;
import App.ErrorReportException;
import App.ProtocolViolationException;

import java.io.IOException;

/**
 * A {@link Client} ready to be edited with logic.
 *
 * <p>
 * Use this as the starting point for the client code.
 * </p>
 *
 * @author mdixon
 */
public class StarterClient extends Client {

    @Override
    public void applyLogic(DataChannel channel) throws IOException, ProtocolViolationException {

        // This code should call methods on the 'channel' parameter to communicate with the server.

        while (true) {

            // ask user for instructions (e.g. may display a menu).
            int selection = showMenu(new String[]{"option 1", "option 2", "quit"});

            String msg;

            switch (selection) {

                case 1:
                    // user selected opt 1
                    msg = "Opt 1 was selected";
                    break;
                case 2:
                    // user selected opt 2
                    msg = "Opt 2 was selected";
                    break;

                default:
                    // finish applying client logic (will close connection to the server)
                    return;
            }

            // send a request to server (based on what user wants to do), e.g.
            channel.sendString(msg);

            // await a response from the server
            try {
                String result = channel.receiveString("result from server");

                // output response to user.
                outputln(result);

            } catch (ErrorReportException e) {

                outputln(e.getMessage());
            }
        }
    }

    /**
     * Constructor
     */
    public StarterClient() {

        // init any attributes etc. here
    }
}
