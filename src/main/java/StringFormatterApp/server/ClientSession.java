package StringFormatterApp.server;

import StringFormatterApp.shared.Protocol;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Stack;

/**
 * Everything the server remembers about one connected user (the "state").
 * <p>
 * The framework uses the same server object for every client, so this data
 * can't be stored in the server's fields: two users would then share one buffer.
 * Instead, {@code applyLogic} creates a new ClientSession for each client.
 * See the System Design Specification, section 4.
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class ClientSession {

    /** True after the client has sent HELLO. */
    private boolean started;

    /** The name sent with HELLO. */
    private String clientName;

    /** The working text. null means nothing has been loaded yet. */
    private String buffer;

    /** Old versions of the buffer, newest on top, so UNDO can go back. */
    private final Stack<String> undoList;

    /** The last operations, oldest first, e.g. "1 FORMAT SNAKE". */
    private final ArrayList<String> history;

    /** The number given to the next history entry. Keeps counting up. */
    private int historyCounter;

    /** How many times each style has been used, e.g. "SNAKE" → 2. */
    private final HashMap<String, Integer> styleCounts;

    /** Every request in this session, including failed ones. */
    private int requestCount;

    /** Successful FORMAT and APPLY requests. */
    private int formatCount;

    /** Maximum number of undo items and history entries kept. */
    private final int maxHistory;

    /**
     * Creates a new, empty session.
     *
     * @param maxHistory the maximum number of undo items and history entries to keep
     */
    public ClientSession(int maxHistory) {
        this.maxHistory = maxHistory;
        this.started = false;
        this.clientName = "";
        this.buffer = null;
        this.undoList = new Stack<String>();
        this.history = new ArrayList<String>();
        this.historyCounter = 1;
        this.styleCounts = new HashMap<String, Integer>();
        this.requestCount = 0;
        this.formatCount = 0;
    }

    /**
     * Starts the session after HELLO.
     *
     * @param name the client's name
     */
    public void start(String name) {
        started = true;
        clientName = name;
    }

    /**
     * Tells whether HELLO has been sent.
     *
     * @return true if the session has started
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Returns the name sent with HELLO.
     *
     * @return the client's name
     */
    public String getClientName() {
        return clientName;
    }

    /**
     * Puts new text in the buffer. The undo list is emptied, because the old
     * versions belong to a different text.
     *
     * @param text the text to load
     */
    public void load(String text) {
        buffer = text;
        undoList.clear();
    }

    /**
     * Tells whether something has been loaded.
     *
     * @return true if the buffer has text
     */
    public boolean hasBuffer() {
        return buffer != null;
    }

    /**
     * Returns the working text.
     *
     * @return the buffer, or null if nothing has been loaded
     */
    public String getBuffer() {
        return buffer;
    }

    /**
     * Replaces the buffer with a converted version, saving the old one so it can be undone.
     *
     * @param newText the converted text
     */
    public void applyResult(String newText) {
        undoList.push(buffer);
        // keep at most maxHistory old buffers: remove the oldest (at the bottom of the stack)
        if (undoList.size() > maxHistory) {
            undoList.remove(0);
        }
        buffer = newText;
    }

    /**
     * Tells whether there is anything to undo.
     *
     * @return true if the undo list is not empty
     */
    public boolean canUndo() {
        return !undoList.isEmpty();
    }

    /**
     * Goes back to the previous buffer. Call {@link #canUndo()} first.
     *
     * @return the buffer after undoing
     */
    public String undo() {
        buffer = undoList.pop();
        return buffer;
    }

    /**
     * Adds an operation to the history, numbered automatically, e.g. "3 APPLY PASCAL".
     *
     * @param entry the operation, e.g. "APPLY PASCAL"
     */
    public void addHistory(String entry) {
        history.add(historyCounter + " " + entry);
        historyCounter++;
        // keep only the last maxHistory entries: remove the oldest first
        if (history.size() > maxHistory) {
            history.remove(0);
        }
    }

    /**
     * Returns the history, oldest first.
     *
     * @return the history entries
     */
    public ArrayList<String> getHistory() {
        return history;
    }

    /**
     * Records a successful FORMAT or APPLY with the given style.
     *
     * @param style the style name, e.g. "SNAKE"
     */
    public void countStyle(String style) {
        Integer count = styleCounts.get(style);
        if (count == null) {
            count = 0;
        }
        styleCounts.put(style, count + 1);
        formatCount++;
    }

    /**
     * Finds the style used most often. If two styles are tied, the one that
     * comes first alphabetically wins.
     *
     * @return the most used style, or "NONE" if no style has been used
     */
    public String getMostUsedStyle() {
        String best = Protocol.NONE;
        int bestCount = 0;
        for (String style : styleCounts.keySet()) {
            int count = styleCounts.get(style);
            boolean moreUses = count > bestCount;
            boolean tieButEarlier = count == bestCount && style.compareTo(best) < 0;
            if (moreUses || tieButEarlier) {
                best = style;
                bestCount = count;
            }
        }
        return best;
    }

    /**
     * Counts one more request.
     */
    public void countRequest() {
        requestCount++;
    }

    /**
     * Returns the number of requests in this session.
     *
     * @return all requests, including failed ones
     */
    public int getRequestCount() {
        return requestCount;
    }

    /**
     * Returns the number of successful FORMAT and APPLY requests.
     *
     * @return the number of formats
     */
    public int getFormatCount() {
        return formatCount;
    }
}
