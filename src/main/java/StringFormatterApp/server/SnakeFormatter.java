package StringFormatterApp.server;

import java.util.ArrayList;

/**
 * SNAKE style (snake_case): small letters with "_" between words.
 * Example: "hello world" becomes "hello_world".
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class SnakeFormatter extends IdentifierFormatter {

    /**
     * Creates the SNAKE formatter.
     */
    public SnakeFormatter() {
    }

    /**
     * Returns the style name.
     *
     * @return "SNAKE"
     */
    @Override
    public String getName() {
        return "SNAKE";
    }

    /**
     * Joins the words with "_".
     *
     * @param words the words, in small letters
     * @return the snake_case text
     */
    @Override
    protected String joinWords(ArrayList<String> words) {
        return joinWithSeparator(words, "_");
    }
}
