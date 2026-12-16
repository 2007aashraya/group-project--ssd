package StringFormatterApp.server;

import StringFormatterApp.shared.StatusCode;

/**
 * An error that the server reports back to the client.
 * <p>
 * Each error carries a {@link StatusCode} (for example UNKNOWN_STYLE) and a
 * detail message (for example "Unknown style 'SPONGE'"). The server loop
 * catches this exception and sends it to the client as an error message.
 * See the System Design Specification, section 3.3.
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class StringFormatterException extends Exception {

    /** Version number Java needs for any Exception class (it can be saved/sent as bytes). */
    private static final long serialVersionUID = 1L;

    /** Which error this is. */
    private final StatusCode status;

    /**
     * Creates a new error.
     *
     * @param status which error happened
     * @param detail an explanation, for example "Nothing to undo"
     */
    public StringFormatterException(StatusCode status, String detail) {
        super(detail);
        this.status = status;
    }

    /**
     * Returns which error this is.
     *
     * @return the status code
     */
    public StatusCode getStatus() {
        return status;
    }
}
