package StringFormatterApp.server;

import java.util.ArrayList;

/**
 * KEBAB style (kebab-case): small letters with "-" between words.
 * Example: "hello world" becomes "hello-world".
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class KebabFormatter extends IdentifierFormatter {

    /**
     * Creates the KEBAB formatter.
     */
    public KebabFormatter() {
    }

    /**
     * Returns the style name.
     *
     * @return "KEBAB"
     */
    @Override
    public String getName() {
        return "KEBAB";
    }

    /**
     * Joins the words with "-".
     *
     * @param words the words, in small letters
     * @return the kebab-case text
     */
    @Override
    protected String joinWords(ArrayList<String> words) {
        return joinWithSeparator(words, "-");
    }
}
