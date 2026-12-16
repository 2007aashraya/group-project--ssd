package StringFormatterApp.server;

import java.util.ArrayList;

/**
 * Splits text into words, for the 6 identifier styles.
 * <p>
 * It goes through the text once, one character at a time (so it is fast, O(n)):
 * <ol>
 *     <li>A character that is not a letter or digit ends the current word.</li>
 *     <li>A capital after a small letter or digit starts a new word: "helloWorld" → hello, World.</li>
 *     <li>A capital after a capital, followed by a small letter, starts a new word: "XMLHttp" → XML, Http.</li>
 *     <li>Digits stay in the word they are in: "utf8String" → utf8, String.</li>
 *     <li>All words are made small at the end.</li>
 * </ol>
 * See the System Design Specification, section 5.2.
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class WordSplitter {

    /**
     * Private constructor, because this class only has a static method.
     */
    private WordSplitter() {
    }

    /**
     * Splits text into small-letter words.
     *
     * @param text the text to split, for example "XMLHttpRequest"
     * @return the words, for example [xml, http, request]; empty if the text has no letters or digits
     */
    public static ArrayList<String> split(String text) {
        ArrayList<String> words = new ArrayList<String>();
        StringBuilder currentWord = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            // Rule 1: anything that isn't a letter or digit ends the word
            if (!Character.isLetterOrDigit(c)) {
                addWord(words, currentWord);
                continue;
            }

            // Rules 2 and 3: some capital letters start a new word
            if (Character.isUpperCase(c) && currentWord.length() > 0 && startsNewWord(text, i)) {
                addWord(words, currentWord);
            }

            currentWord.append(c);
        }

        // don't forget the last word
        addWord(words, currentWord);
        return words;
    }

    /**
     * Checks if the capital letter at the given position starts a new word (rules 2 and 3).
     *
     * @param text     the whole text
     * @param position the position of a capital letter (never 0 when called)
     * @return true if a new word starts here
     */
    private static boolean startsNewWord(String text, int position) {
        char before = text.charAt(position - 1);

        // Rule 2: capital after a small letter or a digit, e.g. hello|World, utf8|String
        if (Character.isLowerCase(before) || Character.isDigit(before)) {
            return true;
        }

        // Rule 3: capital after a capital, followed by a small letter, e.g. XML|Http
        boolean hasNext = position + 1 < text.length();
        return Character.isUpperCase(before) && hasNext && Character.isLowerCase(text.charAt(position + 1));
    }

    /**
     * Adds the current word to the list (in small letters) if it is not empty, then clears it.
     *
     * @param words       the list of words found so far
     * @param currentWord the word being built
     */
    private static void addWord(ArrayList<String> words, StringBuilder currentWord) {
        if (currentWord.length() > 0) {
            // Rule 5: all words are small letters
            words.add(currentWord.toString().toLowerCase());
            currentWord.setLength(0);
        }
    }
}
