package StringFormatterApp.server;

import App.DataChannel;
import App.ErrorReportException;
import App.ProtocolViolationException;
import App.Server;
import StringFormatterApp.shared.Command;
import StringFormatterApp.shared.Protocol;
import StringFormatterApp.shared.StatusCode;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * The String Formatter server.
 * <p>
 * For each connected client, {@link #applyLogic(DataChannel)} reads a command,
 * reads that command's parameters, does the work and sends back a reply or an
 * error message. It keeps going until the client sends BYE or disconnects.
 * The protocol is described in the System Design Specification, section 3.
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class StringFormatterServer extends Server {

    /** Longest text allowed, in characters. */
    private final int maxTextLength;

    /** Maximum number of undo items and history entries per client. */
    private final int maxHistory;

    /** All 11 styles. Shared by every client, which is safe because styles never change. */
    private final FormatterList formatters;

    /** Works out the style of some text, for DETECT. */
    private final StyleDetector detector;

    /**
     * Creates a server with the default limits from {@link Protocol}.
     */
    public StringFormatterServer() {
        this(Protocol.DEFAULT_MAX_TEXT_LENGTH, Protocol.DEFAULT_MAX_HISTORY);
    }

    /**
     * Creates a server with the given limits.
     *
     * @param maxTextLength longest text allowed, in characters
     * @param maxHistory    maximum number of undo items and history entries per client
     */
    public StringFormatterServer(int maxTextLength, int maxHistory) {
        this.maxTextLength = maxTextLength;
        this.maxHistory = maxHistory;
        this.formatters = new FormatterList();
        this.detector = new StyleDetector(formatters);
    }

    /**
     * Serves one client: reads commands and replies until BYE.
     * <p>
     * Rule 2: the session is a local variable, so every client gets its own.
     *
     * @param channel the channel used to talk to this client
     * @throws IOException          if the connection fails or the client disconnects
     * @throws ErrorReportException if the client sends an error message (not part of our protocol)
     */
    @Override
    public void applyLogic(DataChannel channel) throws IOException, ErrorReportException {
        ClientSession session = new ClientSession(maxHistory);
        boolean running = true;

        while (running) {
            try {
                Command command = channel.receiveEnum(Command.class, "command");
                session.countRequest();
                try {
                    running = handleCommand(command, channel, session);
                } catch (StringFormatterException e) {
                    // an expected problem, e.g. unknown style: tell the client and carry on
                    channel.sendErrorMessage(e.getStatus().toErrorMessage(e.getMessage()));
                } catch (RuntimeException e) {
                    // an unexpected bug: report it, but never let the server crash
                    outputln("Server: internal error - " + e);
                    channel.sendErrorMessage(StatusCode.SERVER_ERROR.toErrorMessage("Internal error"));
                }
            } catch (ProtocolViolationException e) {
                // wrong message type: the framework has already told the client, so just log it
                outputln(e.getMessage());
            }
        }
    }

    /**
     * Runs the handler for one command.
     *
     * @param command the command received
     * @param channel the channel to the client
     * @param session this client's session
     * @return false if the session should end (BYE), true otherwise
     * @throws IOException                if the connection fails
     * @throws ProtocolViolationException if a parameter has the wrong type
     * @throws ErrorReportException       if the client sends an error message
     * @throws StringFormatterException   if the request can't be done
     */
    private boolean handleCommand(Command command, DataChannel channel, ClientSession session)
            throws IOException, ProtocolViolationException, ErrorReportException, StringFormatterException {
        switch (command) {
            case HELLO:
                handleHello(channel, session);
                break;
            case STYLES:
                handleStyles(channel, session);
                break;
            case FORMAT:
                handleFormat(channel, session);
                break;
            case DETECT:
                handleDetect(channel, session);
                break;
            case LOAD:
                handleLoad(channel, session);
                break;
            case LOADFILE:
                handleLoadFile(channel, session);
                break;
            case APPLY:
                handleApply(channel, session);
                break;
            case UNDO:
                handleUndo(channel, session);
                break;
            case SHOW:
                handleShow(channel, session);
                break;
            case HISTORY:
                handleHistory(channel, session);
                break;
            case STATS:
                handleStats(channel, session);
                break;
            case BYE:
                channel.sendString(Protocol.GOODBYE);
                return false;
        }
        return true;
    }

    /**
     * HELLO: STRING name → STRING "WELCOME name".
     *
     * @param channel the channel used to talk to the client
     * @param session this client's session
     * @throws IOException if the connection fails
     * @throws ProtocolViolationException if a message of the wrong type arrives
     * @throws ErrorReportException if the client sends an error message
     * @throws StringFormatterException if the request breaks a rule in spec section 3.3
     */
    private void handleHello(DataChannel channel, ClientSession session)
            throws IOException, ProtocolViolationException, ErrorReportException, StringFormatterException {
        String name = channel.receiveString("name");
        if (session.isStarted()) {
            throw new StringFormatterException(StatusCode.ALREADY_STARTED, "Session already started");
        }
        if (name.trim().isEmpty()) {
            throw new StringFormatterException(StatusCode.BAD_REQUEST, "Name must not be empty");
        }
        session.start(name.trim());
        channel.sendString(Protocol.WELCOME + session.getClientName());
    }

    /**
     * STYLES: nothing → INT count, then one STRING per style, sorted A–Z.
     *
     * @param channel the channel used to talk to the client
     * @param session this client's session
     * @throws IOException if the connection fails
     * @throws ProtocolViolationException if a message of the wrong type arrives
     * @throws StringFormatterException if the request breaks a rule in spec section 3.3
     */
    private void handleStyles(DataChannel channel, ClientSession session)
            throws IOException, ProtocolViolationException, StringFormatterException {
        checkStarted(session);
        ArrayList<String> names = formatters.getSortedNames();
        channel.sendInt(names.size());
        for (String name : names) {
            channel.sendString(name);
        }
    }

    /**
     * FORMAT: STRING style, STRING text → STRING result.
     * Rule 1: both parameters are read before anything is checked.
     *
     * @param channel the channel used to talk to the client
     * @param session this client's session
     * @throws IOException if the connection fails
     * @throws ProtocolViolationException if a message of the wrong type arrives
     * @throws ErrorReportException if the client sends an error message
     * @throws StringFormatterException if the request breaks a rule in spec section 3.3
     */
    private void handleFormat(DataChannel channel, ClientSession session)
            throws IOException, ProtocolViolationException, ErrorReportException, StringFormatterException {
        String style = channel.receiveString("style");
        String text = channel.receiveString("text");
        checkStarted(session);                          // 401
        checkText(text);                                // 400, 413
        Formatter formatter = formatters.find(style);   // 422
        String result = formatter.format(text);         // 424
        session.countStyle(formatter.getName());
        session.addHistory("FORMAT " + formatter.getName());
        channel.sendString(result);
    }

    /**
     * DETECT: STRING text → STRING style name.
     *
     * @param channel the channel used to talk to the client
     * @param session this client's session
     * @throws IOException if the connection fails
     * @throws ProtocolViolationException if a message of the wrong type arrives
     * @throws ErrorReportException if the client sends an error message
     * @throws StringFormatterException if the request breaks a rule in spec section 3.3
     */
    private void handleDetect(DataChannel channel, ClientSession session)
            throws IOException, ProtocolViolationException, ErrorReportException, StringFormatterException {
        String text = channel.receiveString("text");
        checkStarted(session);
        checkText(text);
        String style = detector.detect(text);
        session.addHistory("DETECT");
        channel.sendString(style);
    }

    /**
     * LOAD: STRING text → INT number of characters.
     *
     * @param channel the channel used to talk to the client
     * @param session this client's session
     * @throws IOException if the connection fails
     * @throws ProtocolViolationException if a message of the wrong type arrives
     * @throws ErrorReportException if the client sends an error message
     * @throws StringFormatterException if the request breaks a rule in spec section 3.3
     */
    private void handleLoad(DataChannel channel, ClientSession session)
            throws IOException, ProtocolViolationException, ErrorReportException, StringFormatterException {
        String text = channel.receiveString("text");
        loadText(channel, session, text, "LOAD");
    }

    /**
     * LOADFILE: DATA file bytes → INT number of characters.
     * The bytes are turned back into text as UTF-8.
     *
     * @param channel the channel used to talk to the client
     * @param session this client's session
     * @throws IOException if the connection fails
     * @throws ProtocolViolationException if a message of the wrong type arrives
     * @throws ErrorReportException if the client sends an error message
     * @throws StringFormatterException if the request breaks a rule in spec section 3.3
     */
    private void handleLoadFile(DataChannel channel, ClientSession session)
            throws IOException, ProtocolViolationException, ErrorReportException, StringFormatterException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        channel.receiveData(bytes, "file data");
        String text = new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        loadText(channel, session, text, "LOADFILE");
    }

    /**
     * Shared by LOAD and LOADFILE: checks the text, puts it in the buffer and replies with its length.
     *
     * @param channel the channel to the client
     * @param session this client's session
     * @param text    the text received
     * @param command "LOAD" or "LOADFILE", for the history
     *
     * @throws IOException if the connection fails
     * @throws ProtocolViolationException if a message of the wrong type arrives
     * @throws StringFormatterException if the request breaks a rule in spec section 3.3
     */
    private void loadText(DataChannel channel, ClientSession session, String text, String command)
            throws IOException, ProtocolViolationException, StringFormatterException {
        checkStarted(session);
        checkText(text);
        session.load(text);
        session.addHistory(command);
        channel.sendInt(text.length());
    }

    /**
     * APPLY: STRING style → STRING new buffer.
     *
     * @param channel the channel used to talk to the client
     * @param session this client's session
     * @throws IOException if the connection fails
     * @throws ProtocolViolationException if a message of the wrong type arrives
     * @throws ErrorReportException if the client sends an error message
     * @throws StringFormatterException if the request breaks a rule in spec section 3.3
     */
    private void handleApply(DataChannel channel, ClientSession session)
            throws IOException, ProtocolViolationException, ErrorReportException, StringFormatterException {
        String style = channel.receiveString("style");
        checkStarted(session);                              // 401
        Formatter formatter = formatters.find(style);       // 422
        checkBuffer(session);                               // 409
        String result = formatter.format(session.getBuffer()); // 424
        session.applyResult(result);
        session.countStyle(formatter.getName());
        session.addHistory("APPLY " + formatter.getName());
        channel.sendString(result);
    }

    /**
     * UNDO: nothing → STRING previous buffer.
     *
     * @param channel the channel used to talk to the client
     * @param session this client's session
     * @throws IOException if the connection fails
     * @throws ProtocolViolationException if a message of the wrong type arrives
     * @throws StringFormatterException if the request breaks a rule in spec section 3.3
     */
    private void handleUndo(DataChannel channel, ClientSession session)
            throws IOException, ProtocolViolationException, StringFormatterException {
        checkStarted(session);
        if (!session.canUndo()) {
            throw new StringFormatterException(StatusCode.NOTHING_TO_UNDO, "Nothing to undo");
        }
        String text = session.undo();
        session.addHistory("UNDO");
        channel.sendString(text);
    }

    /**
     * SHOW: nothing → STRING buffer.
     *
     * @param channel the channel used to talk to the client
     * @param session this client's session
     * @throws IOException if the connection fails
     * @throws ProtocolViolationException if a message of the wrong type arrives
     * @throws StringFormatterException if the request breaks a rule in spec section 3.3
     */
    private void handleShow(DataChannel channel, ClientSession session)
            throws IOException, ProtocolViolationException, StringFormatterException {
        checkStarted(session);
        checkBuffer(session);
        channel.sendString(session.getBuffer());
    }

    /**
     * HISTORY: nothing → INT count, then one STRING per entry, oldest first.
     *
     * @param channel the channel used to talk to the client
     * @param session this client's session
     * @throws IOException if the connection fails
     * @throws ProtocolViolationException if a message of the wrong type arrives
     * @throws StringFormatterException if the request breaks a rule in spec section 3.3
     */
    private void handleHistory(DataChannel channel, ClientSession session)
            throws IOException, ProtocolViolationException, StringFormatterException {
        checkStarted(session);
        ArrayList<String> history = session.getHistory();
        channel.sendInt(history.size());
        for (String entry : history) {
            channel.sendString(entry);
        }
    }

    /**
     * STATS: nothing → INT total requests, INT total formats, STRING most used style.
     *
     * @param channel the channel used to talk to the client
     * @param session this client's session
     * @throws IOException if the connection fails
     * @throws ProtocolViolationException if a message of the wrong type arrives
     * @throws StringFormatterException if the request breaks a rule in spec section 3.3
     */
    private void handleStats(DataChannel channel, ClientSession session)
            throws IOException, ProtocolViolationException, StringFormatterException {
        checkStarted(session);
        channel.sendInt(session.getRequestCount());
        channel.sendInt(session.getFormatCount());
        channel.sendString(session.getMostUsedStyle());
    }

    /**
     * Error 401 if HELLO has not been sent yet.
     *
     * @param session this client's session
     * @throws StringFormatterException HELLO_REQUIRED if the session has not started
     */
    private void checkStarted(ClientSession session) throws StringFormatterException {
        if (!session.isStarted()) {
            throw new StringFormatterException(StatusCode.HELLO_REQUIRED, "Send HELLO first");
        }
    }

    /**
     * Error 400 if the text is empty, error 413 if it is too long.
     *
     * @param text the text to check
     * @throws StringFormatterException BAD_REQUEST or TEXT_TOO_LONG
     */
    private void checkText(String text) throws StringFormatterException {
        if (text.trim().isEmpty()) {
            throw new StringFormatterException(StatusCode.BAD_REQUEST, "Text must not be empty");
        }
        if (text.length() > maxTextLength) {
            throw new StringFormatterException(StatusCode.TEXT_TOO_LONG,
                    "Text exceeds " + maxTextLength + " characters");
        }
    }

    /**
     * Error 409 if nothing has been loaded yet.
     *
     * @param session this client's session
     * @throws StringFormatterException EMPTY_BUFFER if the buffer is empty
     */
    private void checkBuffer(ClientSession session) throws StringFormatterException {
        if (!session.hasBuffer()) {
            throw new StringFormatterException(StatusCode.EMPTY_BUFFER, "Nothing loaded - use LOAD first");
        }
    }
}
