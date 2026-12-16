package StringFormatterApp.server;

import java.util.ArrayList;

/**
 * CAMEL style (camelCase): first word small, every other word starts with a capital, nothing between.
 * Example: "hello world" becomes "helloWorld".
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class CamelFormatter extends IdentifierFormatter {

    /**
     * Creates the CAMEL formatter.
     */
    public CamelFormatter() {
    }

    /**
     * Returns the style name.
     *
     * @return "CAMEL"
     */
    @Override
    public String getName() {
        return "CAMEL";
    }

    /**
     * Joins the words in camelCase.
     *
     * @param words the words, in small letters
     * @return the camelCase text
     */
    @Override
    protected String joinWords(ArrayList<String> words) {
        StringBuilder result = new StringBuilder(words.get(0));
        for (int i = 1; i < words.size(); i++) {
            result.append(capitalise(words.get(i)));
        }
        return result.toString();
    }
}
