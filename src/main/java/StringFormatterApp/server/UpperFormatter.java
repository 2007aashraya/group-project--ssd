package StringFormatterApp.server;

/**
 * UPPER style: every letter becomes a capital.
 * Example: "the qUICK brown-fox. it RAN!" becomes "THE QUICK BROWN-FOX. IT RAN!".
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class UpperFormatter extends TextFormatter {

    /**
     * Creates the UPPER formatter.
     */
    public UpperFormatter() {
    }

    /**
     * Returns the style name.
     *
     * @return "UPPER"
     */
    @Override
    public String getName() {
        return "UPPER";
    }

    /**
     * Makes every letter a capital.
     *
     * @param text the trimmed text
     * @return the text in capitals
     */
    @Override
    protected String transform(String text) {
        return text.toUpperCase();
    }
}
