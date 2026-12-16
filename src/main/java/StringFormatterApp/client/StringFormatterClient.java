package StringFormatterApp.client;

import App.Client;
import App.DataChannel;
import App.ErrorReportException;
import App.ProtocolViolationException;
import StringFormatterApp.shared.Command;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/**
 * The command-line client for the String Formatter.
 * <p>
 * It says HELLO to the server, then reads commands typed by the user
 * (for example {@code format snake Hello World}), sends them to the server
 * and shows the replies. See the System Design Specification, section 7.
 *
 * @author Client-Side Programmer
 * @version 1.0
 */
public class StringFormatterClient extends Client {

    /** The name sent to the server with HELLO. */
    private final String name;

    /** The last text result shown to the user, so 'save' can write it to a file. */
    private String lastResult;

    /** Reads the lines the user types. */
    private final Scanner scanner;

    /**
     * Creates a client.
     *
     * @param name the name to send to the server with HELLO
     */
    public StringFormatterClient(String name) {
        this.name = name;
        this.lastResult = null;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Says HELLO, then keeps reading and running the user's commands until they type 'quit'.
     *
     * @param channel the channel used to talk to the server
     * @throws IOException                if the connection to the server fails
     * @throws ProtocolViolationException if the HELLO messages are the wrong type
     * @throws ErrorReportException       never in practice, errors are caught for each command
     */
    @Override
    public void applyLogic(DataChannel channel) throws IOException, ProtocolViolationException, ErrorReportException {
        sayHello(channel);
        outputln("Type 'help' to see the commands.");

        boolean running = true;
        while (running) {
            outputPrompt();

            // no more input (for example the input was a file that has ended), so finish politely
            if (!scanner.hasNextLine()) {
                sendBye(channel);
                return;
            }
            String line = scanner.nextLine();

            // each command is in its own try, so one error does not stop the client
            try {
                running = runCommand(line, channel);
            } catch (ErrorReportException e) {
                outputln(ErrorPrinter.describe(e.getMessage()));
            } catch (ProtocolViolationException e) {
                outputln("Protocol error: " + e.getMessage());
            }
        }
    }

    /**
     * Sends HELLO with the client's name and shows the welcome message.
     *
     * @param channel the channel used to talk to the server
     * @throws IOException                if the connection fails
     * @throws ProtocolViolationException if a message is the wrong type
     */
    private void sayHello(DataChannel channel) throws IOException, ProtocolViolationException {
        channel.sendEnum(Command.HELLO);
        channel.sendString(name);
        try {
            outputln(channel.receiveString("welcome"));
        } catch (ErrorReportException e) {
            outputln(ErrorPrinter.describe(e.getMessage()));
        }
    }

    /**
     * Works out which command the user typed and runs it.
     *
     * @param line    the line the user typed, for example "format snake Hello World"
     * @param channel the channel used to talk to the server
     * @return false if the user typed 'quit', otherwise true
     * @throws IOException                if the connection fails
     * @throws ProtocolViolationException if a message is the wrong type
     * @throws ErrorReportException       if the server replied with an error
     */
    private boolean runCommand(String line, DataChannel channel)
            throws IOException, ProtocolViolationException, ErrorReportException {

        // split into the command word and the rest, e.g. "load" and "user account id"
        String[] parts = line.trim().split(" ", 2);
        String word = parts[0].toLowerCase();
        String rest = "";
        if (parts.length == 2) {
            rest = parts[1].trim();
        }

        switch (word) {
            case "":
                // the user just pressed Enter, so do nothing
                break;
            case "format":
                sendFormat(rest, channel);
                break;
            case "detect":
                sendDetect(rest, channel);
                break;
            case "load":
                sendLoad(rest, channel);
                break;
            case "loadfile":
                sendLoadFile(rest, channel);
                break;
            case "apply":
                sendApply(rest, channel);
                break;
            case "undo":
                channel.sendEnum(Command.UNDO);
                showResult(channel.receiveString("buffer after undo"));
                break;
            case "show":
                channel.sendEnum(Command.SHOW);
                showResult(channel.receiveString("buffer"));
                break;
            case "history":
                channel.sendEnum(Command.HISTORY);
                showList(channel);
                break;
            case "styles":
                channel.sendEnum(Command.STYLES);
                showList(channel);
                break;
            case "stats":
                sendStats(channel);
                break;
            case "save":
                saveResult(rest);
                break;
            case "help":
                printHelp();
                break;
            case "quit":
                sendBye(channel);
                return false;
            default:
                outputln("Unknown command - type 'help'");
        }
        return true;
    }

    /**
     * Sends FORMAT with a style and some text, then shows the result.
     *
     * @param rest    what the user typed after "format", for example "snake Hello World"
     * @param channel the channel used to talk to the server
     * @throws IOException                if the connection fails
     * @throws ProtocolViolationException if a message is the wrong type
     * @throws ErrorReportException       if the server replied with an error
     */
    private void sendFormat(String rest, DataChannel channel)
            throws IOException, ProtocolViolationException, ErrorReportException {
        String[] parts = rest.split(" ", 2);

        // we need both a style and some text, otherwise send nothing and show how to use it
        if (parts.length < 2 || parts[1].trim().isEmpty()) {
            outputln("Usage: format <style> <text>");
            return;
        }
        channel.sendEnum(Command.FORMAT);
        channel.sendString(parts[0]);
        channel.sendString(parts[1]);
        showResult(channel.receiveString("formatted text"));
    }

    /**
     * Sends DETECT with some text, then shows the style the server found.
     *
     * @param text    the text to check
     * @param channel the channel used to talk to the server
     * @throws IOException                if the connection fails
     * @throws ProtocolViolationException if a message is the wrong type
     * @throws ErrorReportException       if the server replied with an error
     */
    private void sendDetect(String text, DataChannel channel)
            throws IOException, ProtocolViolationException, ErrorReportException {
        if (text.isEmpty()) {
            outputln("Usage: detect <text>");
            return;
        }
        channel.sendEnum(Command.DETECT);
        channel.sendString(text);
        outputln("Detected style: " + channel.receiveString("style name"));
    }

    /**
     * Sends LOAD with some text, which becomes the server's working text (the buffer).
     *
     * @param text    the text to load
     * @param channel the channel used to talk to the server
     * @throws IOException                if the connection fails
     * @throws ProtocolViolationException if a message is the wrong type
     * @throws ErrorReportException       if the server replied with an error
     */
    private void sendLoad(String text, DataChannel channel)
            throws IOException, ProtocolViolationException, ErrorReportException {
        if (text.isEmpty()) {
            outputln("Usage: load <text>");
            return;
        }
        channel.sendEnum(Command.LOAD);
        channel.sendString(text);
        int count = channel.receiveInt("number of characters");
        outputln("Loaded " + count + " characters");
    }

    /**
     * Sends a file's contents with LOADFILE, which become the server's working text.
     * <p>
     * The file is checked first. If it does not exist nothing is sent,
     * so the server never gets half a request.
     *
     * @param fileName the name of the file to send
     * @param channel  the channel used to talk to the server
     * @throws IOException                if the file cannot be read or the connection fails
     * @throws ProtocolViolationException if a message is the wrong type
     * @throws ErrorReportException       if the server replied with an error
     */
    private void sendLoadFile(String fileName, DataChannel channel)
            throws IOException, ProtocolViolationException, ErrorReportException {
        if (fileName.isEmpty()) {
            outputln("Usage: loadfile <file name>");
            return;
        }
        File file = new File(fileName);
        if (!file.isFile()) {
            outputln("File not found: " + fileName);
            return;
        }

        // open the file before sending the command, so a problem here sends nothing
        try (FileInputStream in = new FileInputStream(file)) {
            channel.sendEnum(Command.LOADFILE);
            channel.sendData(in, (int) file.length());
        }
        int count = channel.receiveInt("number of characters");
        outputln("Loaded " + count + " characters from " + fileName);
    }

    /**
     * Sends APPLY with a style, which changes the server's working text, then shows the new text.
     *
     * @param style   the style to apply, for example "pascal"
     * @param channel the channel used to talk to the server
     * @throws IOException                if the connection fails
     * @throws ProtocolViolationException if a message is the wrong type
     * @throws ErrorReportException       if the server replied with an error
     */
    private void sendApply(String style, DataChannel channel)
            throws IOException, ProtocolViolationException, ErrorReportException {
        if (style.isEmpty()) {
            outputln("Usage: apply <style>");
            return;
        }
        channel.sendEnum(Command.APPLY);
        channel.sendString(style);
        showResult(channel.receiveString("new buffer"));
    }

    /**
     * Sends STATS and shows the three numbers/words the server sends back.
     *
     * @param channel the channel used to talk to the server
     * @throws IOException                if the connection fails
     * @throws ProtocolViolationException if a message is the wrong type
     * @throws ErrorReportException       if the server replied with an error
     */
    private void sendStats(DataChannel channel)
            throws IOException, ProtocolViolationException, ErrorReportException {
        channel.sendEnum(Command.STATS);
        int requests = channel.receiveInt("total requests");
        int formats = channel.receiveInt("total formats");
        String mostUsed = channel.receiveString("most used style");
        outputln("Requests: " + requests);
        outputln("Formats: " + formats);
        outputln("Most used: " + mostUsed);
    }

    /**
     * Sends BYE and shows the server's goodbye message.
     *
     * @param channel the channel used to talk to the server
     * @throws IOException                if the connection fails
     * @throws ProtocolViolationException if a message is the wrong type
     */
    private void sendBye(DataChannel channel) throws IOException, ProtocolViolationException {
        channel.sendEnum(Command.BYE);
        try {
            outputln(channel.receiveString("goodbye"));
        } catch (ErrorReportException e) {
            outputln(ErrorPrinter.describe(e.getMessage()));
        }
    }

    /**
     * Reads a list from the server (a count, then one string per item) and shows one item per line.
     * Used by both HISTORY and STYLES, so the code is not written twice.
     *
     * @param channel the channel used to talk to the server
     * @throws IOException                if the connection fails
     * @throws ProtocolViolationException if a message is the wrong type
     * @throws ErrorReportException       if the server replied with an error
     */
    private void showList(DataChannel channel)
            throws IOException, ProtocolViolationException, ErrorReportException {
        int count = channel.receiveInt("number of items");
        if (count == 0) {
            outputln("(nothing yet)");
        }
        for (int i = 0; i < count; i++) {
            outputln(channel.receiveString("list item"));
        }
    }

    /**
     * Shows a text result and remembers it, so 'save' can write it to a file later.
     *
     * @param result the text sent back by the server
     */
    private void showResult(String result) {
        lastResult = result;
        outputln(result);
    }

    /**
     * Writes the last text result to a file. Nothing is sent to the server.
     *
     * @param fileName the name of the file to write
     */
    private void saveResult(String fileName) {
        if (fileName.isEmpty()) {
            outputln("Usage: save <file name>");
            return;
        }
        if (lastResult == null) {
            outputln("Nothing to save yet");
            return;
        }
        // try-with-resources closes the file for us, even if writing fails
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(lastResult);
            outputln("Saved to " + fileName);
        } catch (IOException e) {
            outputln("Could not save to " + fileName + ": " + e.getMessage());
        }
    }

    /**
     * Shows the list of commands. Nothing is sent to the server.
     */
    private void printHelp() {
        outputln("Commands:");
        outputln("  format <style> <text>   convert some text once");
        outputln("  detect <text>           find out which style some text is in");
        outputln("  load <text>             put text in your working buffer");
        outputln("  loadfile <file name>    put a file's text in your working buffer");
        outputln("  apply <style>           convert the working buffer");
        outputln("  undo                    go back to the previous buffer");
        outputln("  show                    show the working buffer");
        outputln("  history                 show what you have done");
        outputln("  styles                  list all the styles");
        outputln("  stats                   show your statistics");
        outputln("  save <file name>        save the last result to a file");
        outputln("  help                    show this list");
        outputln("  quit                    end the session");
    }
}
