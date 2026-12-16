package StringFormatterApp.shared;

import App.Application;

/**
 * Fixed values shared by the server, the client and the JUnit tests.
 * <p>
 * Everyone uses these constants instead of typing the values again,
 * so the parts of the system always agree.
 * See the System Design Specification, sections 3 and 8.
 *
 * @author System Architect
 * @version 1.0
 */
public class Protocol {

    /** Default computer the client connects to. */
    public static final String DEFAULT_HOST = "localhost";

    /** Default port number (the framework's default port, 2048). */
    public static final int DEFAULT_PORT = Application.DEFAULT_PORT;

    /** Default longest text allowed, in characters. */
    public static final int DEFAULT_MAX_TEXT_LENGTH = 10000;

    /** Default maximum number of undo items and history entries per user. */
    public static final int DEFAULT_MAX_HISTORY = 20;

    /** Default name the client sends with HELLO. */
    public static final String DEFAULT_NAME = "guest";

    /** Start of the reply to HELLO. The client's name is added after it. */
    public static final String WELCOME = "WELCOME ";

    /** Reply to BYE. */
    public static final String GOODBYE = "GOODBYE";

    /** Used by DETECT when the text has no letters, and by STATS when no style has been used. */
    public static final String NONE = "NONE";

    /** Used by DETECT when the text does not match any single style. */
    public static final String MIXED = "MIXED";

    /** Name of the server's config file. */
    public static final String SERVER_CONFIG_FILE = "server.properties";

    /** Name of the client's config file. */
    public static final String CLIENT_CONFIG_FILE = "client.properties";

    /**
     * Private constructor, because this class only holds constants
     * and should never be turned into an object.
     */
    private Protocol() {
    }
}
