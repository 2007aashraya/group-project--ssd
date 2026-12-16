package StarterApp;

import App.ErrorReportException;
import App.ProtocolViolationException;
import App.ServerTest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A {@link ServerTest} ready to be edited with logic.
 *
 * <p>
 * Use this as the starting point for the server testing code.
 * </p>
 * <p>
 * This acts as a client to the server, to test the expected results are returned.
 * <p>
 * Tests should use the {@link #channel} attribute to communicate with the server being tested.
 *
 * @author mdixon
 */
class StarterServerTest extends ServerTest {

    @BeforeAll
    public static void beforeAll() throws IOException {

        // create and start the server being tested, and set up the communications channel ready for testing
        startServer(new StarterServer());
    }

    @Test
    void testEcho() throws IOException, ProtocolViolationException, ErrorReportException {

        // send a string to the server
        channel.sendString("Hello");

        // gets the response form the server (as a string)
        String result = channel.receiveString("response from server");

        // ensure response from server equals the message sent (since that is what the simple starter server should do).
        assertEquals("Hello", result);
    }

    @Test
    void testWrongType() {

        assertThrows(ProtocolViolationException.class, () -> {
            channel.sendDouble(0);  // send double instead of a string, to ensure error reported from the server in the form of a ProtocolViolationException
            channel.receiveString("response from server");
        });
    }

    // Add more tests here!

}