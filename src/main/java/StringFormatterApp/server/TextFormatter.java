package StringFormatterApp.server;

/**
 * Parent class of the 5 text styles (UPPER, LOWER, TITLE, SENTENCE, TOGGLE).
 * <p>
 * These styles keep the words and punctuation and only change capital
 * letters. This class trims the text, then each child class does its own
 * conversion in {@link #transform(String)}.
 * See the System Design Specification, section 5.1.
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public abstract class TextFormatter implements Formatter {

    /**
     * Creates the formatter. Only the child classes call this.
     */
    protected TextFormatter() {
    }

    /**
     * Trims the text, then converts it.
     *
     * @param text the text to convert
     * @return the converted text
     */
    @Override
    public String format(String text) {
        return transform(text.trim());
    }

    /**
     * Converts text that has already been trimmed. Each child class writes this.
     *
     * @param text the trimmed text
     * @return the converted text
     */
    protected abstract String transform(String text);
}
