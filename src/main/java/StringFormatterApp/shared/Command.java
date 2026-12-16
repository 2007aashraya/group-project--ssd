package StringFormatterApp.shared;

/**
 * The commands a client can send to the String Formatter server.
 * <p>
 * Every request starts with one of these values, sent with
 * {@code channel.sendEnum(Command.X)} and received with
 * {@code channel.receiveEnum(Command.class)}. The parameters that follow
 * each command are listed in the System Design Specification, section 3.2.
 * <p>
 * Do not change the order of these values: the framework sends an enum
 * as its position number, so the client and server must use the same order.
 *
 * @author System Architect
 * @version 1.0
 */
public enum Command {

    /** Start the session. Sends: STRING name. Reply: STRING "WELCOME name". */
    HELLO(false),

    /** List all styles. Sends: nothing. Reply: INT count, then one STRING per style. */
    STYLES(true),

    /** Convert text once. Sends: STRING style, STRING text. Reply: STRING result. */
    FORMAT(true),

    /** Find the style of some text. Sends: STRING text. Reply: STRING style name. */
    DETECT(true),

    /** Put text in the buffer. Sends: STRING text. Reply: INT number of characters. */
    LOAD(true),

    /** Put a file's text in the buffer. Sends: DATA file bytes. Reply: INT number of characters. */
    LOADFILE(true),

    /** Convert the buffer. Sends: STRING style. Reply: STRING new buffer. */
    APPLY(true),

    /** Go back to the previous buffer. Sends: nothing. Reply: STRING buffer. */
    UNDO(true),

    /** Show the buffer. Sends: nothing. Reply: STRING buffer. */
    SHOW(true),

    /** Show what was done. Sends: nothing. Reply: INT count, then one STRING per entry. */
    HISTORY(true),

    /** Show statistics. Sends: nothing. Reply: INT requests, INT formats, STRING most used style. */
    STATS(true),

    /** End the session. Sends: nothing. Reply: STRING "GOODBYE", then the connection closes. */
    BYE(false);

    /** True if HELLO must be sent before this command can be used. */
    private final boolean needsHello;

    /**
     * Creates a command.
     *
     * @param needsHello true if HELLO must be sent before this command
     */
    Command(boolean needsHello) {
        this.needsHello = needsHello;
    }

    /**
     * Tells whether this command can only be used after HELLO.
     *
     * @return true if HELLO is needed first
     */
    public boolean needsHello() {
        return needsHello;
    }
}
