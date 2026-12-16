package StringFormatterApp.server;

/**
 * SENTENCE style: everything is small, except the first letter of each sentence.
 * A new sentence starts after ".", "!" or "?" when it is followed by a space.
 * Example: "the qUICK brown-fox. it RAN!" becomes "The quick brown-fox. It ran!".
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class SentenceFormatter extends TextFormatter {

    /**
     * Creates the SENTENCE formatter.
     */
    public SentenceFormatter() {
    }

    /**
     * Returns the style name.
     *
     * @return "SENTENCE"
     */
    @Override
    public String getName() {
        return "SENTENCE";
    }

    /**
     * Makes everything small, then capitalises the first letter of each sentence.
     *
     * @param text the trimmed text
     * @return the text in Sentence case
     */
    @Override
    protected String transform(String text) {
        String lower = text.toLowerCase();
        StringBuilder result = new StringBuilder();

        // true when the next letter we meet should be a capital
        boolean capitaliseNext = true;

        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);

            if (capitaliseNext && Character.isLetter(c)) {
                result.append(Character.toUpperCase(c));
                capitaliseNext = false;
            } else {
                result.append(c);
            }

            // ". ", "! " or "? " ends a sentence, so the next letter starts a new one
            if (isSentenceEnd(c) && i + 1 < lower.length() && Character.isWhitespace(lower.charAt(i + 1))) {
                capitaliseNext = true;
            }
        }
        return result.toString();
    }

    /**
     * Checks if a character can end a sentence.
     *
     * @param c the character
     * @return true for '.', '!' or '?'
     */
    private boolean isSentenceEnd(char c) {
        return c == '.' || c == '!' || c == '?';
    }
}
