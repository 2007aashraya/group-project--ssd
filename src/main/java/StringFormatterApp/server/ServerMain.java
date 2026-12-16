package StringFormatterApp.server;

import StringFormatterApp.shared.ConfigReader;
import StringFormatterApp.shared.Protocol;

/**
 * Starts the String Formatter server.
 * <p>
 * Reads the settings from server.properties (or uses the defaults if the file
 * is missing), then waits for clients until the program is stopped.
 * See the System Design Specification, section 8.
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class ServerMain {

    /**
     * Private constructor, because this class only holds main() and is never turned into an object.
     */
    private ServerMain() {
    }

    /**
     * Reads the config file and starts the server.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        ConfigReader config = new ConfigReader(Protocol.SERVER_CONFIG_FILE);
        int port = config.getInt("port", Protocol.DEFAULT_PORT);
        int maxTextLength = config.getInt("maxTextLength", Protocol.DEFAULT_MAX_TEXT_LENGTH);
        int maxHistory = config.getInt("maxHistory", Protocol.DEFAULT_MAX_HISTORY);

        System.out.println("String Formatter server - max text " + maxTextLength
                + " characters, max history " + maxHistory);

        // false = run on this thread, so the program keeps serving clients until it is stopped
        new StringFormatterServer(maxTextLength, maxHistory).start(port, false);
    }
}
