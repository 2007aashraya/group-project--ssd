package StringFormatterApp.server;

/**
 * TITLE style: the first letter of each word is a capital, the rest are small.
 * A word is anything between spaces, so "brown-fox" counts as one word.
 * Example: "the qUICK brown-fox. it RAN!" becomes "The Quick Brown-fox. It Ran!".
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class TitleFormatter extends TextFormatter {

    /**
     * Creates the TITLE formatter.
     */
    public TitleFormatter() {
    }

    /**
     * Returns the style name.
     *
     * @return "TITLE"
     */
    @Override
    public String getName() {
        return "TITLE";
    }

    /**
     * Makes the first letter of each space-separated word a capital and the rest small.
     *
     * @param text the trimmed text
     * @return the text in Title Case
     */
    @Override
    protected String transform(String text) {
        String lower = text.toLowerCase();
        StringBuilder result = new StringBuilder();

        // true when the next character is the start of a new word
        boolean startOfWord = true;

        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (startOfWord) {
                result.append(Character.toUpperCase(c));
            } else {
                result.append(c);
            }
            // a space (or new line) means the next character starts a new word
            startOfWord = Character.isWhitespace(c);
        }
        return result.toString();
    }
}
