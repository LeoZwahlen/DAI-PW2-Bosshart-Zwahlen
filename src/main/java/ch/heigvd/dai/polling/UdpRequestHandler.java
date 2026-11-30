package ch.heigvd.dai.polling;

import java.util.List;

/**
 * Handles one UDP request and builds the response.
 * It does not use the network, so it is easy to test.
 */
public class UdpRequestHandler {

    private final PollService pollService;
    private final CommandParser parser = new CommandParser();

    private static final String UNKNOWN_COMMAND =
            "ERROR 1 Unknown command";

    private static final String INVALID_ARGUMENTS =
            "ERROR 2 Invalid arguments";

    private static final String POLL_NOT_FOUND =
            "ERROR 3 Poll not found";

    private static final String UNSUPPORTED_TRANSPORT =
            "ERROR 5 Unsupported transport";

    public UdpRequestHandler(PollService pollService) {
        this.pollService = pollService;
    }

    public String handle(String message) {

        // The end of the datagram is the end of the message,
        // so a trailing \n or \r\n is simply ignored.
        String request = message.stripTrailing();

        // Look at the command name first: a TCP-only command is
        // refused whatever its arguments are.
        String command = request.strip().split(" +", 2)[0];

        switch (command) {

            case "RESULTS":
                return results(request);

            case "CREATE":
            case "LIST":
            case "SHOW":
            case "VOTE":
            case "QUIT":
                return UNSUPPORTED_TRANSPORT;

            case "":
                return INVALID_ARGUMENTS;

            default:
                return UNKNOWN_COMMAND;
        }
    }

    private String results(String request) {

        try {
            List<String> arguments = parser.parse(request);

            if (arguments.size() != 2) {
                return INVALID_ARGUMENTS;
            }

            int pollId = parser.parseId(arguments.get(1));
            Poll poll = pollService.getPoll(pollId);

            if (poll == null) {
                return POLL_NOT_FOUND;
            }

            // Format: option=votes;option=votes;...
            StringBuilder response = new StringBuilder();

            for (PollOption option : poll.getOptions()) {
                if (response.length() > 0) {
                    response.append(";");
                }
                response.append(option.getText())
                        .append("=")
                        .append(option.getVotes());
            }

            return response.toString();

        } catch (IllegalArgumentException e) {
            return INVALID_ARGUMENTS;
        }
    }
}
