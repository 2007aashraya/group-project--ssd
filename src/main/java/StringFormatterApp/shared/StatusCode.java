package StringFormatterApp.shared;

/**
 * The errors the server can report to a client.
 * <p>
 * The server sends an error with {@code channel.sendErrorMessage(...)}.
 * The message always has this format:
 * <pre>
 *     number NAME: detail          for example:  422 UNKNOWN_STYLE: Unknown style 'SPONGE'
 * </pre>
 * The server builds the message with {@link #toErrorMessage(String)}.
 * The client and the JUnit tests read it back with
 * {@link #fromErrorMessage(String)} and {@link #getDetail(String)}.
 * See the System Design Specification, section 3.3.
 *
 * @author System Architect
 * @version 1.0
 */
public enum StatusCode {

    /** The name or text was empty. */
    BAD_REQUEST(400),

    /** A command was sent before HELLO. */
    HELLO_REQUIRED(401),

    /** HELLO was sent a second time. */
    ALREADY_STARTED(403),

    /** APPLY or SHOW was sent before anything was loaded. */
    EMPTY_BUFFER(409),

    /** UNDO was sent but there is nothing to undo. */
    NOTHING_TO_UNDO(410),

    /** The text is longer than the maximum allowed. */
    TEXT_TOO_LONG(413),

    /** The style name is not one of the supported styles. */
    UNKNOWN_STYLE(422),

    /** An identifier style was used on text with no letters or digits. */
    NO_WORDS(424),

    /** Something unexpected went wrong on the server. */
    SERVER_ERROR(500);

    /** The text placed between the code and the detail. */
    private static final String SEPARATOR = ": ";

    /** The three-digit error number. */
    private final int number;

    /**
     * Creates a status code.
     *
     * @param number the three-digit error number
     */
    StatusCode(int number) {
        this.number = number;
    }

    /**
     * Returns the three-digit error number.
     *
     * @return the error number, for example 422
     */
    public int getNumber() {
        return number;
    }

    /**
     * Builds the error message that the server sends.
     *
     * @param detail an explanation of the error, for example "Unknown style 'SPONGE'"
     * @return the full message, for example "422 UNKNOWN_STYLE: Unknown style 'SPONGE'"
     */
    public String toErrorMessage(String detail) {
        return number + " " + name() + SEPARATOR + detail;
    }

    /**
     * Finds which status code is inside a received error message.
     *
     * @param message the error message, for example from ErrorReportException.getMessage()
     * @return the matching status code, or SERVER_ERROR if none is found
     */
    public static StatusCode fromErrorMessage(String message) {
        if (message == null) {
            return SERVER_ERROR;
        }
        for (StatusCode code : values()) {
            String start = code.number + " " + code.name();
            if (message.contains(start)) {
                return code;
            }
        }
        return SERVER_ERROR;
    }

    /**
     * Gets just the explanation part of an error message (the text after ": ").
     *
     * @param message the error message received
     * @return the detail, or the whole message if there is no ": " in it
     */
    public static String getDetail(String message) {
        if (message == null) {
            return "";
        }
        int position = message.indexOf(SEPARATOR);
        if (position == -1) {
            return message;
        }
        return message.substring(position + SEPARATOR.length());
    }
}
