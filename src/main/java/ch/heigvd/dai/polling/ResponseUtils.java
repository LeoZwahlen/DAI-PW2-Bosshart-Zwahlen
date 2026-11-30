package ch.heigvd.dai.polling;

/**
 * Small pure helpers used by the clients to read server responses.
 */
public class ResponseUtils {

    /**
     * True if the first line of a TCP response is the whole response:
     * OK, OK <id>, END or an error. Otherwise, the client reads lines
     * until END. An error text never contains ':' (options cannot
     * contain it), but a RESULTS line always does, so they are not mixed up.
     */
    public static boolean isSingleLine(String firstLine) {
        return firstLine.matches("^(OK|OK \\d+|END|ERROR \\d+ [^:]*)$");
    }

    /** True if the line is an error response. */
    public static boolean isError(String line) {
        return line.matches("^ERROR \\d+ [^:]*$");
    }

    /**
     * Builds a friendly message from an error line,
     * for example "Error: Poll not found (ERROR 3)".
     * A hint is added when we know how to fix the problem.
     */
    public static String formatError(String line) {

        String[] parts = line.split(" ", 3);
        String code = parts[1];
        String text = parts[2];

        String message = "Error: " + text + " (ERROR " + code + ")";

        String hint = switch (code) {
            case "1" -> "type HELP to see the commands";
            case "2" -> "check the syntax with HELP";
            case "3" -> "use LIST to see existing polls";
            case "4" -> "use SHOW <poll-id> to see the options";
            default -> null;
        };

        if (hint != null) {
            message += " - " + hint;
        }

        return message;
    }
}
