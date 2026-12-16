package StringFormatterApp.server;

/**
 * A style that can convert text, for example SNAKE or UPPER.
 * <p>
 * Every style class implements this interface, so the server can treat all
 * 11 styles the same way: it just calls {@link #format(String)}.
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public interface Formatter {

    /**
     * Returns the name of the style, in capitals.
     *
     * @return the style name, for example "SNAKE"
     */
    String getName();

    /**
     * Converts the text to this style.
     *
     * @param text the text to convert
     * @return the converted text
     * @throws StringFormatterException if the text cannot be converted (for example it has no words)
     */
    String format(String text) throws StringFormatterException;
}
