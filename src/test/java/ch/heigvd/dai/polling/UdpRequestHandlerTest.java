package ch.heigvd.dai.polling;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UdpRequestHandlerTest {

    private PollService pollService;
    private UdpRequestHandler handler;

    @BeforeEach
    void setUp() {
        pollService = new PollService();
        handler = new UdpRequestHandler(pollService);
        pollService.createPoll("Favorite language?",
                List.of("Java", "C++", "Python"));
    }

    @Test
    void resultsFormat() {
        assertEquals("Java=0;C++=0;Python=0",
                handler.handle("RESULTS 1"));
    }

    @Test
    void resultsAfterVotes() {
        pollService.vote(1, 2);
        pollService.vote(1, 2);
        pollService.vote(1, 3);

        assertEquals("Java=0;C++=2;Python=1",
                handler.handle("RESULTS 1"));
    }

    @Test
    void pollNotFound() {
        assertEquals("ERROR 3 Poll not found",
                handler.handle("RESULTS 99"));
    }

    @Test
    void invalidArguments() {
        assertEquals("ERROR 2 Invalid arguments",
                handler.handle("RESULTS abc"));
        assertEquals("ERROR 2 Invalid arguments",
                handler.handle("RESULTS"));
        assertEquals("ERROR 2 Invalid arguments",
                handler.handle("RESULTS 1 2"));
    }

    @Test
    void unknownCommand() {
        assertEquals("ERROR 1 Unknown command",
                handler.handle("HELLO"));
    }

    @Test
    void unsupportedTransport() {
        assertEquals("ERROR 5 Unsupported transport",
                handler.handle("VOTE 1 1"));
        assertEquals("ERROR 5 Unsupported transport",
                handler.handle("CREATE \"Q?\" \"A\" \"B\""));
        assertEquals("ERROR 5 Unsupported transport",
                handler.handle("LIST"));
    }

    @Test
    void trailingNewlineAccepted() {
        assertEquals("Java=0;C++=0;Python=0",
                handler.handle("RESULTS 1\n"));
        assertEquals("Java=0;C++=0;Python=0",
                handler.handle("RESULTS 1\r\n"));
    }
}
