package StringFormatterApp.client;

import StringFormatterApp.shared.StatusCode;

/**
 * Turns an error message from the server into a friendly line for the user.
 * <p>
 * The server sends errors like {@code "422 UNKNOWN_STYLE: Unknown style 'SPONGE'"}.
 * This class changes that into
 * {@code "[ERROR 422] Unknown style 'SPONGE' - type 'styles' to see valid styles"}.
 * See the System Design Specification, section 7.3.
 *
 * @author Client-Side Programmer
 * @version 1.0
 */
public class ErrorPrinter {

    /**
     * Private constructor, because this class only has static methods
     * and should never be turned into an object.
     */
    private ErrorPrinter() {
    }

    /**
     * Builds a friendly error line from an error message sent by the server.
     *
     * @param errorMessage the message, for example from ErrorReportException.getMessage()
     * @return the line to show, for example "[ERROR 410] Nothing to undo - there is nothing to undo yet"
     */
    public static String describe(String errorMessage) {
        StatusCode code = StatusCode.fromErrorMessage(errorMessage);
        String detail = StatusCode.getDetail(errorMessage);

        String line = "[ERROR " + code.getNumber() + "] " + detail;

        // only some errors have a hint that helps the user fix the problem
        String hint = hintFor(code);
        if (hint != null) {
            line = line + " - " + hint;
        }
        return line;
    }

    /**
     * Gives a short tip that tells the user how to fix an error.
     *
     * @param code the error that happened
     * @return the tip, or null if there is no tip for this error
     */
    private static String hintFor(StatusCode code) {
        switch (code) {
            case UNKNOWN_STYLE:
                return "type 'styles' to see valid styles";
            case HELLO_REQUIRED:
                return "restart the client";
            case EMPTY_BUFFER:
                return "type 'load <text>' or 'loadfile <file name>'";
            case NOTHING_TO_UNDO:
                return "there is nothing to undo yet";
            case TEXT_TOO_LONG:
                return "use shorter text";
            default:
                return null;
        }
    }
}
