package ch.heigvd.dai.polling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ResponseUtilsTest {

    @Test
    void singleLineResponses() {
        assertTrue(ResponseUtils.isSingleLine("OK"));
        assertTrue(ResponseUtils.isSingleLine("OK 12"));
        assertTrue(ResponseUtils.isSingleLine("END"));
        assertTrue(ResponseUtils.isSingleLine("ERROR 3 Poll not found"));
    }

    @Test
    void multiLineResponses() {
        assertFalse(ResponseUtils.isSingleLine("Java: 0"));
        assertFalse(ResponseUtils.isSingleLine("1 | Favorite language?"));
        assertFalse(ResponseUtils.isSingleLine("OK: 3"));
        assertFalse(ResponseUtils.isSingleLine("ERROR 3 x: 0"));
    }

    @Test
    void errorDetection() {
        assertTrue(ResponseUtils.isError("ERROR 1 Unknown command"));
        assertFalse(ResponseUtils.isError("ERROR 3 x: 0"));
        assertFalse(ResponseUtils.isError("OK"));
    }

    @Test
    void errorHints() {
        assertEquals("Error: Unknown command (ERROR 1) - type HELP to see the commands",
                ResponseUtils.formatError("ERROR 1 Unknown command"));
        assertEquals("Error: Invalid arguments (ERROR 2) - check the syntax with HELP",
                ResponseUtils.formatError("ERROR 2 Invalid arguments"));
        assertEquals("Error: Poll not found (ERROR 3) - use LIST to see existing polls",
                ResponseUtils.formatError("ERROR 3 Poll not found"));
        assertEquals("Error: Option not found (ERROR 4) - use SHOW <poll-id> to see the options",
                ResponseUtils.formatError("ERROR 4 Option not found"));
        assertEquals("Error: Unsupported transport (ERROR 5)",
                ResponseUtils.formatError("ERROR 5 Unsupported transport"));
    }
}
