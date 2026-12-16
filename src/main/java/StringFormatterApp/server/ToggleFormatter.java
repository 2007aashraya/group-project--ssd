package StringFormatterApp.server;

/**
 * TOGGLE style: every capital becomes small and every small letter becomes a capital.
 * Example: "the qUICK brown-fox. it RAN!" becomes "THE Quick BROWN-FOX. IT ran!".
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class ToggleFormatter extends TextFormatter {

    /**
     * Creates the TOGGLE formatter.
     */
    public ToggleFormatter() {
    }

    /**
     * Returns the style name.
     *
     * @return "TOGGLE"
     */
    @Override
    public String getName() {
        return "TOGGLE";
    }

    /**
     * Swaps capitals and small letters. Other characters stay the same.
     *
     * @param text the trimmed text
     * @return the text with the case of every letter swapped
     */
    @Override
    protected String transform(String text) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isUpperCase(c)) {
                result.append(Character.toLowerCase(c));
            } else if (Character.isLowerCase(c)) {
                result.append(Character.toUpperCase(c));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}
