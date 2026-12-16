package StringFormatterApp.server;

import StringFormatterApp.shared.Protocol;

/**
 * Works out which style some text is written in (the DETECT command).
 * <p>
 * The rules are checked in order and the first one that matches wins.
 * Text with spaces is compared with the text styles; text without spaces is
 * checked with regular expressions. See the System Design Specification, section 5.4.
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class StyleDetector {

    /** Used to convert the text, so it can be compared with the original. */
    private final FormatterList formatters;

    /**
     * Creates a style detector.
     *
     * @param formatters the list of styles to compare against
     */
    public StyleDetector(FormatterList formatters) {
        this.formatters = formatters;
    }

    /**
     * Finds the style of the text.
     *
     * @param text the text to check
     * @return a style name such as "SNAKE", or "MIXED", or "NONE" if the text has no letters
     * @throws StringFormatterException never in practice, because only built-in style names are used
     */
    public String detect(String text) throws StringFormatterException {
        String trimmed = text.trim();

        // rule 0: no letters at all
        if (!hasLetter(trimmed)) {
            return Protocol.NONE;
        }

        if (trimmed.contains(" ")) {
            return detectWithSpaces(trimmed);
        }
        return detectWithoutSpaces(trimmed);
    }

    /**
     * Rules 1 to 5: text with spaces. The text matches a style if converting it
     * to that style gives back exactly the same text.
     *
     * @param text the trimmed text
     * @return UPPER, LOWER, TITLE, SENTENCE or MIXED
     * @throws StringFormatterException never in practice
     */
    private String detectWithSpaces(String text) throws StringFormatterException {
        String[] stylesToTry = {"UPPER", "LOWER", "TITLE", "SENTENCE"};
        for (String style : stylesToTry) {
            if (text.equals(formatters.find(style).format(text))) {
                return style;
            }
        }
        return Protocol.MIXED;
    }

    /**
     * Rules 6 to 15: text without spaces, checked with regular expressions in order.
     *
     * @param text the trimmed text
     * @return the matching style name, or MIXED
     */
    private String detectWithoutSpaces(String text) {
        if (text.matches("[a-z0-9]+")) {
            return "LOWER";
        }
        if (text.matches("[A-Z0-9]+")) {
            return "UPPER";
        }
        if (text.matches("[A-Z][a-z0-9]*")) {
            return "TITLE";
        }
        if (text.matches("[A-Z][A-Z0-9]*(_[A-Z0-9]+)+")) {
            return "CONSTANT";
        }
        if (text.matches("[a-z][a-z0-9]*(_[a-z0-9]+)+")) {
            return "SNAKE";
        }
        if (text.matches("[a-z][a-z0-9]*(-[a-z0-9]+)+")) {
            return "KEBAB";
        }
        if (text.matches("[a-z][a-z0-9]*(\\.[a-z0-9]+)+")) {
            return "DOT";
        }
        if (text.matches("[a-z][a-z0-9]*([A-Z][a-z0-9]*)+")) {
            return "CAMEL";
        }
        if (text.matches("[A-Z][a-z0-9]+([A-Z][a-z0-9]*)+")) {
            return "PASCAL";
        }
        return Protocol.MIXED;
    }

    /**
     * Checks if the text contains at least one letter.
     *
     * @param text the text to check
     * @return true if there is a letter
     */
    private boolean hasLetter(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isLetter(text.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}
