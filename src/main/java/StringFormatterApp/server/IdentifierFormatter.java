package StringFormatterApp.server;

import StringFormatterApp.shared.StatusCode;

import java.util.ArrayList;

/**
 * Parent class of the 6 identifier styles (CAMEL, PASCAL, SNAKE, CONSTANT, KEBAB, DOT).
 * <p>
 * These styles split the text into words with {@link WordSplitter}, then join
 * the words together in their own way in {@link #joinWords(ArrayList)}.
 * Sharing one WordSplitter means the splitting code is written only once.
 * See the System Design Specification, sections 5.2 and 5.3.
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public abstract class IdentifierFormatter implements Formatter {

    /**
     * Creates the formatter. Only the child classes call this.
     */
    protected IdentifierFormatter() {
    }

    /**
     * Trims the text, splits it into words, then joins the words in this style.
     *
     * @param text the text to convert
     * @return the converted text
     * @throws StringFormatterException NO_WORDS if the text has no letters or digits
     */
    @Override
    public String format(String text) throws StringFormatterException {
        ArrayList<String> words = WordSplitter.split(text.trim());
        if (words.isEmpty()) {
            throw new StringFormatterException(StatusCode.NO_WORDS, "Text contains no words to format");
        }
        return joinWords(words);
    }

    /**
     * Joins the words together in this style. Each child class writes this.
     *
     * @param words the words, all in small letters (never empty)
     * @return the joined text
     */
    protected abstract String joinWords(ArrayList<String> words);

    /**
     * Makes the first letter of a word a capital, for example "hello" becomes "Hello".
     * A word that starts with a digit, like "2", stays the same.
     *
     * @param word the word, in small letters
     * @return the word with a capital first letter
     */
    protected String capitalise(String word) {
        if (word.isEmpty()) {
            return word;
        }
        return Character.toUpperCase(word.charAt(0)) + word.substring(1);
    }

    /**
     * Joins the words with a separator between them, for example "_" for snake_case.
     * Used by SNAKE, CONSTANT, KEBAB and DOT so they don't repeat the same loop.
     *
     * @param words     the words to join
     * @param separator the text to put between words
     * @return the joined text
     */
    protected String joinWithSeparator(ArrayList<String> words, String separator) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < words.size(); i++) {
            if (i > 0) {
                result.append(separator);
            }
            result.append(words.get(i));
        }
        return result.toString();
    }
}
