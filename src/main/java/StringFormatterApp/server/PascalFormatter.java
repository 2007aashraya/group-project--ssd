package StringFormatterApp.server;

import java.util.ArrayList;

/**
 * PASCAL style (PascalCase): every word starts with a capital, nothing between.
 * Example: "hello world" becomes "HelloWorld".
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class PascalFormatter extends IdentifierFormatter {

    /**
     * Creates the PASCAL formatter.
     */
    public PascalFormatter() {
    }

    /**
     * Returns the style name.
     *
     * @return "PASCAL"
     */
    @Override
    public String getName() {
        return "PASCAL";
    }

    /**
     * Joins the words in PascalCase.
     *
     * @param words the words, in small letters
     * @return the PascalCase text
     */
    @Override
    protected String joinWords(ArrayList<String> words) {
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            result.append(capitalise(word));
        }
        return result.toString();
    }
}
