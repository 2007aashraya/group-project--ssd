package StringFormatterApp.server;

import StringFormatterApp.shared.StatusCode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

/**
 * Holds all 11 styles and finds one by its name.
 * <p>
 * The styles are stored in a {@link HashMap} with the style name as the key,
 * so finding a style is fast (O(1)) and needs no long if/else chain.
 * To add a new style, write one class and add it in the constructor.
 *
 * @author Server-Side Programmer
 * @version 1.0
 */
public class FormatterList {

    /** All the styles, found by name, e.g. "SNAKE" → SnakeFormatter. */
    private final HashMap<String, Formatter> formatters;

    /**
     * Creates the list with all 11 styles.
     */
    public FormatterList() {
        formatters = new HashMap<String, Formatter>();
        add(new UpperFormatter());
        add(new LowerFormatter());
        add(new TitleFormatter());
        add(new SentenceFormatter());
        add(new ToggleFormatter());
        add(new CamelFormatter());
        add(new PascalFormatter());
        add(new SnakeFormatter());
        add(new ConstantFormatter());
        add(new KebabFormatter());
        add(new DotFormatter());
    }

    /**
     * Adds a style to the map, using its name as the key.
     *
     * @param formatter the style to add
     */
    private void add(Formatter formatter) {
        formatters.put(formatter.getName(), formatter);
    }

    /**
     * Finds a style by name. The name is not case-sensitive, so "snake" and "SNAKE" both work.
     *
     * @param name the style name sent by the client
     * @return the matching style
     * @throws StringFormatterException UNKNOWN_STYLE if there is no style with that name
     */
    public Formatter find(String name) throws StringFormatterException {
        String key = name.trim().toUpperCase();
        Formatter formatter = formatters.get(key);
        if (formatter == null) {
            throw new StringFormatterException(StatusCode.UNKNOWN_STYLE, "Unknown style '" + key + "'");
        }
        return formatter;
    }

    /**
     * Returns the names of all styles, sorted A–Z.
     *
     * @return the sorted style names
     */
    public ArrayList<String> getSortedNames() {
        ArrayList<String> names = new ArrayList<String>(formatters.keySet());
        Collections.sort(names);
        return names;
    }
}
