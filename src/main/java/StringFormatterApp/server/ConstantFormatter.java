package StringFormatterApp.server;

import java.util.ArrayList;

/**
 * CONSTANT style (CONSTANT_CASE): capitals with "_" between words.
 * Example: "hello world" becomes "HELLO_WORLD".
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class ConstantFormatter extends IdentifierFormatter {

    /**
     * Creates the CONSTANT formatter.
     */
    public ConstantFormatter() {
    }

    /**
     * Returns the style name.
     *
     * @return "CONSTANT"
     */
    @Override
    public String getName() {
        return "CONSTANT";
    }

    /**
     * Joins the words with "_" and makes everything capitals.
     *
     * @param words the words, in small letters
     * @return the CONSTANT_CASE text
     */
    @Override
    protected String joinWords(ArrayList<String> words) {
        return joinWithSeparator(words, "_").toUpperCase();
    }
}
