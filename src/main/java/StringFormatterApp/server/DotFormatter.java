package StringFormatterApp.server;

import java.util.ArrayList;

/**
 * DOT style (dot.case): small letters with "." between words.
 * Example: "hello world" becomes "hello.world".
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class DotFormatter extends IdentifierFormatter {

    /**
     * Creates the DOT formatter.
     */
    public DotFormatter() {
    }

    /**
     * Returns the style name.
     *
     * @return "DOT"
     */
    @Override
    public String getName() {
        return "DOT";
    }

    /**
     * Joins the words with ".".
     *
     * @param words the words, in small letters
     * @return the dot.case text
     */
    @Override
    protected String joinWords(ArrayList<String> words) {
        return joinWithSeparator(words, ".");
    }
}
