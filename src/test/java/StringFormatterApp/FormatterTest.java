package StringFormatterApp;

import StringFormatterApp.server.FormatterList;
import StringFormatterApp.server.StringFormatterException;
import StringFormatterApp.server.StyleDetector;
import StringFormatterApp.server.WordSplitter;
import StringFormatterApp.shared.StatusCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the formatting rules in spec section 5.
 * <p>
 * These tests call the server's formatting classes directly (no network),
 * using every example from the tables in sections 5.1, 5.2, 5.3 and 5.4,
 * so the expected answers come straight from the specification.
 *
 * @author Automated Test Engineer
 * @version 1.0
 */
class FormatterTest {

    /** The example text used in the section 5.1 table. */
    private static final String TEXT_EXAMPLE = "the qUICK brown-fox. it RAN!";

    /** All 11 formatters, found by name. */
    private final FormatterList formatters = new FormatterList();

    /** The style detector being tested. */
    private final StyleDetector detector = new StyleDetector(formatters);

    /**
     * Converts text using the named style.
     *
     * @param style the style name
     * @param text  the text to convert
     * @return the converted text
     * @throws StringFormatterException if the style is unknown or the text has no words
     */
    private String format(String style, String text) throws StringFormatterException {
        return formatters.find(style).format(text);
    }

    // ------------------------------------------------------------------
    // Section 5.1: text styles
    // ------------------------------------------------------------------

    /** UPPER makes every letter a capital. */
    @Test
    void upperMakesAllCapitals() throws StringFormatterException {
        assertEquals("THE QUICK BROWN-FOX. IT RAN!", format("UPPER", TEXT_EXAMPLE));
    }

    /** LOWER makes every letter small. */
    @Test
    void lowerMakesAllSmall() throws StringFormatterException {
        assertEquals("the quick brown-fox. it ran!", format("LOWER", TEXT_EXAMPLE));
    }

    /** TITLE capitalises the first letter of each space-separated word. */
    @Test
    void titleCapitalisesEachWord() throws StringFormatterException {
        assertEquals("The Quick Brown-fox. It Ran!", format("TITLE", TEXT_EXAMPLE));
    }

    /** SENTENCE capitalises the start and the first letter after ". ", "! " or "? ". */
    @Test
    void sentenceCapitalisesStartOfEachSentence() throws StringFormatterException {
        assertEquals("The quick brown-fox. It ran!", format("SENTENCE", TEXT_EXAMPLE));
    }

    /** SENTENCE also works with a question mark (example from UAT-07). */
    @Test
    void sentenceWorksAfterQuestionMark() throws StringFormatterException {
        assertEquals("Hello there. How are you?", format("SENTENCE", "hELLO there. how ARE you?"));
    }

    /** TOGGLE swaps capitals and small letters. */
    @Test
    void toggleSwapsCase() throws StringFormatterException {
        assertEquals("THE Quick BROWN-FOX. IT ran!", format("TOGGLE", TEXT_EXAMPLE));
    }

    /** Text is trimmed before it is converted. */
    @Test
    void textIsTrimmedBeforeConverting() throws StringFormatterException {
        assertEquals("HELLO", format("UPPER", "   hello   "));
    }

    // ------------------------------------------------------------------
    // Section 5.2: splitting text into words
    // ------------------------------------------------------------------

    /** Spaces separate words. */
    @Test
    void splitOnSpaces() {
        assertEquals(List.of("hello", "world"), WordSplitter.split("hello world"));
    }

    /** A capital after a small letter starts a new word. */
    @Test
    void splitCamelCase() {
        assertEquals(List.of("hello", "world"), WordSplitter.split("helloWorld"));
    }

    /** A capital before a small letter, after other capitals, starts a new word. */
    @Test
    void splitAcronym() {
        assertEquals(List.of("xml", "http", "request"), WordSplitter.split("XMLHttpRequest"));
    }

    /** Underscores, hyphens and spaces all separate words; digits stay as words. */
    @Test
    void splitMixedSeparators() {
        assertEquals(List.of("user", "id", "2", "value"), WordSplitter.split("user_id-2 value"));
    }

    /** Extra spaces and punctuation are ignored. */
    @Test
    void splitIgnoresPunctuationAndExtraSpaces() {
        assertEquals(List.of("hello", "world"), WordSplitter.split("  Hello,   WORLD!  "));
    }

    /** Constant case splits on underscores and becomes small letters. */
    @Test
    void splitConstantCase() {
        assertEquals(List.of("max", "retry", "count"), WordSplitter.split("MAX_RETRY_COUNT"));
    }

    /** Digits stay in the word they are in. */
    @Test
    void splitKeepsDigitsInWord() {
        assertEquals(List.of("utf8", "string"), WordSplitter.split("utf8String"));
    }

    /** Text with no letters or digits gives no words. */
    @Test
    void splitWithNoWordsGivesEmptyList() {
        ArrayList<String> words = WordSplitter.split("!!! ---");
        assertTrue(words.isEmpty());
    }

    // ------------------------------------------------------------------
    // Section 5.3: identifier styles
    // ------------------------------------------------------------------

    /**
     * Every example in the section 5.3 table.
     *
     * @param style    the style name
     * @param input    the text to convert
     * @param expected the expected result
     * @throws StringFormatterException if the conversion fails
     */
    @ParameterizedTest(name = "{0}: {1} -> {2}")
    @CsvSource(delimiter = '|', value = {
            "CAMEL    | hello world     | helloWorld",
            "CAMEL    | XMLHttpRequest  | xmlHttpRequest",
            "CAMEL    | user_id-2 value | userId2Value",
            "PASCAL   | hello world     | HelloWorld",
            "PASCAL   | XMLHttpRequest  | XmlHttpRequest",
            "PASCAL   | user_id-2 value | UserId2Value",
            "SNAKE    | hello world     | hello_world",
            "SNAKE    | XMLHttpRequest  | xml_http_request",
            "SNAKE    | user_id-2 value | user_id_2_value",
            "CONSTANT | hello world     | HELLO_WORLD",
            "CONSTANT | XMLHttpRequest  | XML_HTTP_REQUEST",
            "CONSTANT | user_id-2 value | USER_ID_2_VALUE",
            "KEBAB    | hello world     | hello-world",
            "KEBAB    | XMLHttpRequest  | xml-http-request",
            "KEBAB    | user_id-2 value | user-id-2-value",
            "DOT      | hello world     | hello.world",
            "DOT      | XMLHttpRequest  | xml.http.request",
            "DOT      | user_id-2 value | user.id.2.value"
    })
    void identifierStylesMatchSpecTable(String style, String input, String expected) throws StringFormatterException {
        assertEquals(expected, format(style, input));
    }

    /** An identifier style on text with no words throws NO_WORDS (error 424). */
    @Test
    void identifierStyleWithNoWordsThrowsNoWords() {
        StringFormatterException e = assertThrows(StringFormatterException.class, () -> format("SNAKE", "!!! ---"));
        assertEquals(StatusCode.NO_WORDS, e.getStatus());
    }

    // ------------------------------------------------------------------
    // Section 5.4: detecting the style
    // ------------------------------------------------------------------

    /**
     * Every example listed under the section 5.4 table, plus one check for each rule.
     *
     * @param text     the text to detect
     * @param expected the expected style name
     * @throws StringFormatterException if detecting fails
     */
    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(delimiter = '|', value = {
            "hello_world    | SNAKE",
            "helloWorld     | CAMEL",
            "HelloWorld     | PASCAL",
            "HELLO_WORLD    | CONSTANT",
            "Hello world    | SENTENCE",
            "Hello World    | TITLE",
            "hello          | LOWER",
            "123            | NONE",
            "XMLHttpRequest | MIXED",
            "HELLO WORLD    | UPPER",
            "hello world    | LOWER",
            "hELLO wORLD    | MIXED",
            "HELLO          | UPPER",
            "Hello          | TITLE",
            "hello-world    | KEBAB",
            "hello.world    | DOT",
            "hello_World    | MIXED"
    })
    void detectMatchesSpecExamples(String text, String expected) throws StringFormatterException {
        assertEquals(expected, detector.detect(text));
    }

    // ------------------------------------------------------------------
    // FormatterList
    // ------------------------------------------------------------------

    /** Finding an unknown style throws UNKNOWN_STYLE (error 422). */
    @Test
    void unknownStyleThrowsUnknownStyle() {
        StringFormatterException e = assertThrows(StringFormatterException.class, () -> formatters.find("SPONGE"));
        assertEquals(StatusCode.UNKNOWN_STYLE, e.getStatus());
    }

    /** Style names are not case-sensitive. */
    @Test
    void findIsNotCaseSensitive() throws StringFormatterException {
        assertEquals("SNAKE", formatters.find("sNaKe").getName());
    }

    /** The list of names has all 11 styles, sorted A to Z. */
    @Test
    void sortedNamesHasElevenStylesInOrder() {
        List<String> expected = List.of("CAMEL", "CONSTANT", "DOT", "KEBAB", "LOWER", "PASCAL",
                "SENTENCE", "SNAKE", "TITLE", "TOGGLE", "UPPER");
        assertEquals(expected, formatters.getSortedNames());
    }
}
