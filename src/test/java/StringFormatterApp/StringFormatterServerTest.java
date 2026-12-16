package StringFormatterApp;

import App.DataChannel;
import App.ErrorReportException;
import App.ProtocolViolationException;
import App.Server;
import App.ServerTest;
import StringFormatterApp.server.StringFormatterServer;
import StringFormatterApp.shared.Command;
import StringFormatterApp.shared.StatusCode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for the String Formatter server, written against the
 * System Design Specification (docs/01).
 * <p>
 * These tests act as a "dummy client": they only talk to the server through
 * the communication protocol, never by calling server methods directly.
 * <p>
 * Part 1 (Order 1 to 16) follows the example session in spec section 6, step by step,
 * using the shared {@link #channel} from {@link ServerTest}.
 * Part 2 (Order 101 and above) opens a fresh connection in each test, so every
 * test starts with a brand-new user and does not depend on the others.
 *
 * @author Automated Test Engineer
 * @version 1.0
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class StringFormatterServerTest extends ServerTest {

    /** Sockets opened by the fresh-connection tests, closed after each test. */
    private final ArrayList<Socket> openSockets = new ArrayList<>();

    /**
     * Starts the String Formatter server and connects the shared channel.
     *
     * @throws IOException if the server cannot be started
     */
    @BeforeAll
    public static void beforeAll() throws IOException {
        startServer(new StringFormatterServer());
    }

    /**
     * Closes every fresh connection opened during the test.
     *
     * @throws IOException if a socket cannot be closed
     */
    @AfterEach
    public void closeFreshConnections() throws IOException {
        for (Socket socket : openSockets) {
            socket.close();
        }
        openSockets.clear();
    }

    // ------------------------------------------------------------------
    // Helper methods
    // ------------------------------------------------------------------

    /**
     * Opens a new connection to the server, so the test gets a brand-new session.
     *
     * @return a data channel for the new connection
     * @throws IOException if the connection fails
     */
    private DataChannel openFreshChannel() throws IOException {
        Socket socket = new Socket((String) null, Server.DEFAULT_PORT);
        openSockets.add(socket);
        return new DataChannel("test", socket);
    }

    /**
     * Opens a new connection and sends HELLO, so the session is ready to use.
     *
     * @param name the name to send with HELLO
     * @return a data channel for the started session
     * @throws Exception if the connection or HELLO fails
     */
    private DataChannel openStartedChannel(String name) throws Exception {
        DataChannel fresh = openFreshChannel();
        fresh.sendEnum(Command.HELLO);
        fresh.sendString(name);
        assertEquals("WELCOME " + name, fresh.receiveString());
        return fresh;
    }

    /**
     * Checks that the next reply is an error with the expected status code and detail.
     *
     * @param ch             the channel to read the reply from
     * @param expected       the status code the error should have
     * @param expectedDetail the exact detail text, or null to skip checking it
     */
    private void assertError(DataChannel ch, StatusCode expected, String expectedDetail) {
        ErrorReportException e = assertThrows(ErrorReportException.class, () -> ch.receiveString());
        assertEquals(expected, StatusCode.fromErrorMessage(e.getMessage()));
        if (expectedDetail != null) {
            assertEquals(expectedDetail, StatusCode.getDetail(e.getMessage()));
        }
    }

    /**
     * Sends a FORMAT request.
     *
     * @param ch    the channel to send on
     * @param style the style name
     * @param text  the text to convert
     * @throws Exception if sending fails
     */
    private void sendFormat(DataChannel ch, String style, String text) throws Exception {
        ch.sendEnum(Command.FORMAT);
        ch.sendString(style);
        ch.sendString(text);
    }

    /**
     * Sends a LOAD request.
     *
     * @param ch   the channel to send on
     * @param text the text to load into the buffer
     * @throws Exception if sending fails
     */
    private void sendLoad(DataChannel ch, String text) throws Exception {
        ch.sendEnum(Command.LOAD);
        ch.sendString(text);
    }

    /**
     * Sends an APPLY request.
     *
     * @param ch    the channel to send on
     * @param style the style to apply to the buffer
     * @throws Exception if sending fails
     */
    private void sendApply(DataChannel ch, String style) throws Exception {
        ch.sendEnum(Command.APPLY);
        ch.sendString(style);
    }

    // ------------------------------------------------------------------
    // Part 1: the example session from spec section 6 (shared channel)
    // ------------------------------------------------------------------

    /** Step 1: FORMAT before HELLO gives error 401. */
    @Test
    @Order(1)
    void step01FormatBeforeHelloReturns401() throws Exception {
        sendFormat(channel, "SNAKE", "hello");
        assertError(channel, StatusCode.HELLO_REQUIRED, "Send HELLO first");
    }

    /** Step 2: HELLO starts the session and the server welcomes the user. */
    @Test
    @Order(2)
    void step02HelloReturnsWelcome() throws Exception {
        channel.sendEnum(Command.HELLO);
        channel.sendString("alice");
        assertEquals("WELCOME alice", channel.receiveString());
    }

    /** Step 3: a second HELLO gives error 403. */
    @Test
    @Order(3)
    void step03SecondHelloReturns403() throws Exception {
        channel.sendEnum(Command.HELLO);
        channel.sendString("alice");
        assertError(channel, StatusCode.ALREADY_STARTED, "Session already started");
    }

    /** Step 4: FORMAT with a lower-case style name converts the text. */
    @Test
    @Order(4)
    void step04FormatSnakeReturnsSnakeCase() throws Exception {
        sendFormat(channel, "snake", "Hello World");
        assertEquals("hello_world", channel.receiveString());
    }

    /** Step 5: an unknown style gives error 422 with the style name in upper case. */
    @Test
    @Order(5)
    void step05UnknownStyleReturns422() throws Exception {
        sendFormat(channel, "SPONGE", "Hello");
        assertError(channel, StatusCode.UNKNOWN_STYLE, "Unknown style 'SPONGE'");
    }

    /** Step 6: APPLY before LOAD gives error 409. */
    @Test
    @Order(6)
    void step06ApplyBeforeLoadReturns409() throws Exception {
        sendApply(channel, "CAMEL");
        assertError(channel, StatusCode.EMPTY_BUFFER, "Nothing loaded - use LOAD first");
    }

    /** Step 7: LOAD replies with the number of characters loaded. */
    @Test
    @Order(7)
    void step07LoadReturnsCharacterCount() throws Exception {
        sendLoad(channel, "user account id");
        assertEquals(15, channel.receiveInt());
    }

    /** Step 8: APPLY PASCAL converts the buffer. */
    @Test
    @Order(8)
    void step08ApplyPascalReturnsPascalCase() throws Exception {
        sendApply(channel, "PASCAL");
        assertEquals("UserAccountId", channel.receiveString());
    }

    /** Step 9: APPLY KEBAB converts the already converted buffer. */
    @Test
    @Order(9)
    void step09ApplyKebabReturnsKebabCase() throws Exception {
        sendApply(channel, "KEBAB");
        assertEquals("user-account-id", channel.receiveString());
    }

    /** Step 10: UNDO goes back to the PASCAL version. */
    @Test
    @Order(10)
    void step10UndoReturnsPreviousBuffer() throws Exception {
        channel.sendEnum(Command.UNDO);
        assertEquals("UserAccountId", channel.receiveString());
    }

    /** Step 11: a second UNDO goes back to the loaded text. */
    @Test
    @Order(11)
    void step11SecondUndoReturnsOriginalText() throws Exception {
        channel.sendEnum(Command.UNDO);
        assertEquals("user account id", channel.receiveString());
    }

    /** Step 12: a third UNDO gives error 410 because there is nothing left. */
    @Test
    @Order(12)
    void step12ThirdUndoReturns410() throws Exception {
        channel.sendEnum(Command.UNDO);
        assertError(channel, StatusCode.NOTHING_TO_UNDO, "Nothing to undo");
    }

    /** Step 13: DETECT recognises snake_case. */
    @Test
    @Order(13)
    void step13DetectReturnsSnake() throws Exception {
        channel.sendEnum(Command.DETECT);
        channel.sendString("user_account_id");
        assertEquals("SNAKE", channel.receiveString());
    }

    /** Step 14: HISTORY lists the 7 successful operations, oldest first. */
    @Test
    @Order(14)
    void step14HistoryReturnsSevenEntries() throws Exception {
        channel.sendEnum(Command.HISTORY);
        assertEquals(7, channel.receiveInt());
        assertEquals("1 FORMAT SNAKE", channel.receiveString());
        assertEquals("2 LOAD", channel.receiveString());
        assertEquals("3 APPLY PASCAL", channel.receiveString());
        assertEquals("4 APPLY KEBAB", channel.receiveString());
        assertEquals("5 UNDO", channel.receiveString());
        assertEquals("6 UNDO", channel.receiveString());
        assertEquals("7 DETECT", channel.receiveString());
    }

    /** Step 15: STATS gives 15 requests, 3 formats and KEBAB (tie broken A-Z). */
    @Test
    @Order(15)
    void step15StatsReturnsCounts() throws Exception {
        channel.sendEnum(Command.STATS);
        assertEquals(15, channel.receiveInt());
        assertEquals(3, channel.receiveInt());
        assertEquals("KEBAB", channel.receiveString());
    }

    /** Step 16: BYE gets GOODBYE. */
    @Test
    @Order(16)
    void step16ByeReturnsGoodbye() throws Exception {
        channel.sendEnum(Command.BYE);
        assertEquals("GOODBYE", channel.receiveString());
    }

    // ------------------------------------------------------------------
    // Part 2: independent tests, each with a fresh connection
    // ------------------------------------------------------------------

    /** HELLO with an empty name gives error 400. */
    @Test
    @Order(101)
    void helloWithEmptyNameReturns400() throws Exception {
        DataChannel fresh = openFreshChannel();
        fresh.sendEnum(Command.HELLO);
        fresh.sendString("   ");
        assertError(fresh, StatusCode.BAD_REQUEST, "Name must not be empty");
    }

    /** FORMAT with empty text gives error 400. */
    @Test
    @Order(102)
    void formatWithEmptyTextReturns400() throws Exception {
        DataChannel fresh = openStartedChannel("bob");
        sendFormat(fresh, "UPPER", "");
        assertError(fresh, StatusCode.BAD_REQUEST, "Text must not be empty");
    }

    /** LOAD with only spaces gives error 400. */
    @Test
    @Order(103)
    void loadWithOnlySpacesReturns400() throws Exception {
        DataChannel fresh = openStartedChannel("bob");
        sendLoad(fresh, "     ");
        assertError(fresh, StatusCode.BAD_REQUEST, "Text must not be empty");
    }

    /** Rule 1: after a FORMAT before HELLO, its parameters were read, so HELLO still works. */
    @Test
    @Order(104)
    void formatBeforeHelloConsumesParametersSoHelloStillWorks() throws Exception {
        DataChannel fresh = openFreshChannel();
        sendFormat(fresh, "SNAKE", "hello");
        assertError(fresh, StatusCode.HELLO_REQUIRED, "Send HELLO first");

        fresh.sendEnum(Command.HELLO);
        fresh.sendString("carol");
        assertEquals("WELCOME carol", fresh.receiveString());
    }

    /** STYLES before HELLO gives error 401. */
    @Test
    @Order(105)
    void stylesBeforeHelloReturns401() throws Exception {
        DataChannel fresh = openFreshChannel();
        fresh.sendEnum(Command.STYLES);
        assertError(fresh, StatusCode.HELLO_REQUIRED, "Send HELLO first");
    }

    /** The 401 check comes before the style check, so a bad style before HELLO still gives 401. */
    @Test
    @Order(106)
    void helloCheckComesBeforeStyleCheck() throws Exception {
        DataChannel fresh = openFreshChannel();
        sendFormat(fresh, "SPONGE", "hello");
        assertError(fresh, StatusCode.HELLO_REQUIRED, null);
    }

    /** A second HELLO on a started session gives error 403. */
    @Test
    @Order(107)
    void helloTwiceReturns403() throws Exception {
        DataChannel fresh = openStartedChannel("dave");
        fresh.sendEnum(Command.HELLO);
        fresh.sendString("dave");
        assertError(fresh, StatusCode.ALREADY_STARTED, "Session already started");
    }

    /** APPLY before LOAD gives error 409. */
    @Test
    @Order(108)
    void applyBeforeLoadReturns409() throws Exception {
        DataChannel fresh = openStartedChannel("erin");
        sendApply(fresh, "UPPER");
        assertError(fresh, StatusCode.EMPTY_BUFFER, "Nothing loaded - use LOAD first");
    }

    /** SHOW before LOAD gives error 409. */
    @Test
    @Order(109)
    void showBeforeLoadReturns409() throws Exception {
        DataChannel fresh = openStartedChannel("erin");
        fresh.sendEnum(Command.SHOW);
        assertError(fresh, StatusCode.EMPTY_BUFFER, "Nothing loaded - use LOAD first");
    }

    /** UNDO straight after LOAD gives error 410. */
    @Test
    @Order(110)
    void undoAfterLoadOnlyReturns410() throws Exception {
        DataChannel fresh = openStartedChannel("frank");
        sendLoad(fresh, "some text");
        assertEquals(9, fresh.receiveInt());
        fresh.sendEnum(Command.UNDO);
        assertError(fresh, StatusCode.NOTHING_TO_UNDO, "Nothing to undo");
    }

    /** Text of 10001 characters gives error 413. */
    @Test
    @Order(111)
    void textLongerThanLimitReturns413() throws Exception {
        DataChannel fresh = openStartedChannel("gina");
        sendFormat(fresh, "UPPER", "a".repeat(10001));
        assertError(fresh, StatusCode.TEXT_TOO_LONG, "Text exceeds 10000 characters");
    }

    /** Text of exactly 10000 characters is accepted. */
    @Test
    @Order(112)
    void textAtLimitIsAccepted() throws Exception {
        DataChannel fresh = openStartedChannel("gina");
        sendLoad(fresh, "a".repeat(10000));
        assertEquals(10000, fresh.receiveInt());
    }

    /** An unknown style sent in lower case is reported in upper case with error 422. */
    @Test
    @Order(113)
    void unknownStyleReturns422() throws Exception {
        DataChannel fresh = openStartedChannel("hank");
        sendFormat(fresh, "sponge", "hi");
        assertError(fresh, StatusCode.UNKNOWN_STYLE, "Unknown style 'SPONGE'");
    }

    /** APPLY with an unknown style gives 422, even when nothing is loaded (422 is checked before 409). */
    @Test
    @Order(114)
    void applyUnknownStyleBeforeLoadReturns422() throws Exception {
        DataChannel fresh = openStartedChannel("hank");
        sendApply(fresh, "SPONGE");
        assertError(fresh, StatusCode.UNKNOWN_STYLE, "Unknown style 'SPONGE'");
    }

    /** An identifier style on text with no letters or digits gives error 424. */
    @Test
    @Order(115)
    void identifierStyleOnTextWithNoWordsReturns424() throws Exception {
        DataChannel fresh = openStartedChannel("ivy");
        sendFormat(fresh, "SNAKE", "!!! ---");
        assertError(fresh, StatusCode.NO_WORDS, "Text contains no words to format");
    }

    /** A text style on text with no letters is fine and returns the text unchanged. */
    @Test
    @Order(116)
    void textStyleOnTextWithNoWordsIsAllowed() throws Exception {
        DataChannel fresh = openStartedChannel("ivy");
        sendFormat(fresh, "UPPER", "!!! ---");
        assertEquals("!!! ---", fresh.receiveString());
    }

    /** STYLES returns all 11 style names, sorted A to Z. */
    @Test
    @Order(117)
    void stylesReturnsElevenNamesSorted() throws Exception {
        DataChannel fresh = openStartedChannel("jack");
        fresh.sendEnum(Command.STYLES);

        String[] expected = {"CAMEL", "CONSTANT", "DOT", "KEBAB", "LOWER", "PASCAL",
                "SENTENCE", "SNAKE", "TITLE", "TOGGLE", "UPPER"};
        assertEquals(expected.length, fresh.receiveInt());
        for (String name : expected) {
            assertEquals(name, fresh.receiveString());
        }
    }

    /** Style names work in any mix of capital and small letters. */
    @Test
    @Order(118)
    void styleNamesAreNotCaseSensitive() throws Exception {
        DataChannel fresh = openStartedChannel("kate");
        String[] names = {"snake", "Snake", "SNAKE", "sNaKe"};
        for (String name : names) {
            sendFormat(fresh, name, "Hello World");
            assertEquals("hello_world", fresh.receiveString());
        }
    }

    /** LOADFILE replies with the number of characters, and SHOW returns the file's text. */
    @Test
    @Order(119)
    void loadFileReturnsCharacterCountAndShowReturnsText() throws Exception {
        DataChannel fresh = openStartedChannel("liam");
        String text = "line one\nline two";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);

        fresh.sendEnum(Command.LOADFILE);
        fresh.sendData(new ByteArrayInputStream(bytes), bytes.length);
        assertEquals(text.length(), fresh.receiveInt());

        fresh.sendEnum(Command.SHOW);
        assertEquals(text, fresh.receiveString());
    }

    /** Applying UPPER to a loaded file keeps the line breaks. */
    @Test
    @Order(120)
    void loadFileThenApplyUpperKeepsLineBreaks() throws Exception {
        DataChannel fresh = openStartedChannel("liam");
        byte[] bytes = "first line\nsecond line".getBytes(StandardCharsets.UTF_8);

        fresh.sendEnum(Command.LOADFILE);
        fresh.sendData(new ByteArrayInputStream(bytes), bytes.length);
        fresh.receiveInt();

        sendApply(fresh, "UPPER");
        assertEquals("FIRST LINE\nSECOND LINE", fresh.receiveString());
    }

    /** Sending an INT instead of a command is a protocol violation, and the connection still works after it. */
    @Test
    @Order(121)
    void wrongMessageTypeIsProtocolViolationAndServerCarriesOn() throws Exception {
        DataChannel fresh = openFreshChannel();
        assertThrows(ProtocolViolationException.class, () -> fresh.sendInt(5));

        fresh.sendEnum(Command.HELLO);
        fresh.sendString("mia");
        assertEquals("WELCOME mia", fresh.receiveString());
    }

    /** Sending an INT where the style should be is a protocol violation, and the next request still works. */
    @Test
    @Order(122)
    void wrongParameterTypeIsProtocolViolationAndServerCarriesOn() throws Exception {
        DataChannel fresh = openStartedChannel("noah");
        fresh.sendEnum(Command.FORMAT);
        assertThrows(ProtocolViolationException.class, () -> fresh.sendInt(1));

        sendFormat(fresh, "UPPER", "hi");
        assertEquals("HI", fresh.receiveString());
    }

    /** Two clients have their own sessions: one user's buffer is not seen by the other. */
    @Test
    @Order(123)
    void twoClientsHaveIndependentSessions() throws Exception {
        DataChannel clientA = openStartedChannel("anna");
        DataChannel clientB = openStartedChannel("ben");

        sendLoad(clientA, "aaa");
        assertEquals(3, clientA.receiveInt());

        clientB.sendEnum(Command.SHOW);
        assertError(clientB, StatusCode.EMPTY_BUFFER, null);
    }

    /** HISTORY keeps only the last 20 entries, but the numbers keep counting up. */
    @Test
    @Order(124)
    void historyKeepsOnlyLast20Entries() throws Exception {
        DataChannel fresh = openStartedChannel("olga");
        for (int i = 0; i < 25; i++) {
            fresh.sendEnum(Command.DETECT);
            fresh.sendString("hello");
            assertEquals("LOWER", fresh.receiveString());
        }

        fresh.sendEnum(Command.HISTORY);
        assertEquals(20, fresh.receiveInt());
        assertEquals("6 DETECT", fresh.receiveString());
        for (int i = 7; i <= 25; i++) {
            assertEquals(i + " DETECT", fresh.receiveString());
        }
    }

    /** The undo list keeps only 20 old buffers. */
    @Test
    @Order(125)
    void undoListKeepsOnly20Items() throws Exception {
        DataChannel fresh = openStartedChannel("paul");
        sendLoad(fresh, "abc");
        fresh.receiveInt();

        // 25 changes, but only the last 20 old buffers are kept
        for (int i = 0; i < 25; i++) {
            sendApply(fresh, "TOGGLE");
            fresh.receiveString();
        }
        for (int i = 0; i < 20; i++) {
            fresh.sendEnum(Command.UNDO);
            fresh.receiveString();
        }
        fresh.sendEnum(Command.UNDO);
        assertError(fresh, StatusCode.NOTHING_TO_UNDO, "Nothing to undo");
    }

    /** BYE is allowed before HELLO. */
    @Test
    @Order(126)
    void byeBeforeHelloIsAllowed() throws Exception {
        DataChannel fresh = openFreshChannel();
        fresh.sendEnum(Command.BYE);
        assertEquals("GOODBYE", fresh.receiveString());
    }

    /** STATS on a new session: 2 requests (HELLO and STATS), 0 formats, most used style NONE. */
    @Test
    @Order(127)
    void statsOnNewSessionShowsNone() throws Exception {
        DataChannel fresh = openStartedChannel("rosa");
        fresh.sendEnum(Command.STATS);
        assertEquals(2, fresh.receiveInt());
        assertEquals(0, fresh.receiveInt());
        assertEquals("NONE", fresh.receiveString());
    }

    /** DETECT over the network returns the style name. */
    @Test
    @Order(128)
    void detectReturnsCamel() throws Exception {
        DataChannel fresh = openStartedChannel("sam");
        fresh.sendEnum(Command.DETECT);
        fresh.sendString("helloWorld");
        assertEquals("CAMEL", fresh.receiveString());
    }

    /** DETECT on text with no letters returns NONE. */
    @Test
    @Order(129)
    void detectOnNumbersReturnsNone() throws Exception {
        DataChannel fresh = openStartedChannel("sam");
        fresh.sendEnum(Command.DETECT);
        fresh.sendString("123");
        assertEquals("NONE", fresh.receiveString());
    }

    /** A failed request is not added to the history. */
    @Test
    @Order(130)
    void failedRequestIsNotAddedToHistory() throws Exception {
        DataChannel fresh = openStartedChannel("tom");
        sendFormat(fresh, "SPONGE", "hi");
        assertError(fresh, StatusCode.UNKNOWN_STYLE, null);

        fresh.sendEnum(Command.HISTORY);
        assertEquals(0, fresh.receiveInt());
    }
}
