package StringFormatterApp.server;

/**
 * LOWER style: every letter becomes a small letter.
 * Example: "the qUICK brown-fox. it RAN!" becomes "the quick brown-fox. it ran!".
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class LowerFormatter extends TextFormatter {

    /**
     * Creates the LOWER formatter.
     */
    public LowerFormatter() {
    }

    /**
     * Returns the style name.
     *
     * @return "LOWER"
     */
    @Override
    public String getName() {
        return "LOWER";
    }

    /**
     * Makes every letter small.
     *
     * @param text the trimmed text
     * @return the text in small letters
     */
    @Override
    protected String transform(String text) {
        return text.toLowerCase();
    }
}
