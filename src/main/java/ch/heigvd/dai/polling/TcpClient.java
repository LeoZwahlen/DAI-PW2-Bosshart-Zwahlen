package ch.heigvd.dai.polling;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ConnectException;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;

/**
 * Interactive TCP client: reads commands from the keyboard,
 * sends them to the server and prints the responses.
 */
public class TcpClient {

    private static final String HELP = """
            Commands:
              CREATE "<question>" "<option1>" "<option2>" [...]  create a poll
              LIST                                               list the polls
              SHOW <poll-id>                                     show the options of a poll
              VOTE <poll-id> <option-id>                         vote for an option
              RESULTS <poll-id>                                  show the votes of a poll
              HELP                                               show this help
              QUIT                                               leave

            Example: CREATE "Favorite language?" "Java" "C++" "Python"
            """;

    private final String host;
    private final int port;

    public TcpClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start() {

        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(
                     socket.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(
                     socket.getOutputStream(), StandardCharsets.UTF_8));
             BufferedReader keyboard = new BufferedReader(
                     new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            System.out.println("Connected to " + host + ":" + port);
            System.out.println();
            System.out.print(HELP);
            System.out.println();

            while (true) {

                System.out.print("> ");
                System.out.flush();

                String line = keyboard.readLine();

                // End of the input (Ctrl+D): leave.
                if (line == null) {
                    return;
                }

                line = line.strip();

                if (line.isEmpty()) {
                    continue;
                }

                // HELP is handled by the client, the server does not know it.
                if (line.equals("HELP")) {
                    System.out.print(HELP);
                    continue;
                }

                send(out, line);

                String firstLine = in.readLine();

                if (firstLine == null) {
                    System.out.println("The server closed the connection.");
                    return;
                }

                if (ResponseUtils.isError(firstLine)) {
                    System.out.println(ResponseUtils.formatError(firstLine));
                } else if (ResponseUtils.isSingleLine(firstLine)) {
                    System.out.println(firstLine);
                } else {
                    // Multi-line response: read until the END line.
                    String responseLine = firstLine;

                    while (responseLine != null && !responseLine.equals("END")) {
                        System.out.println(responseLine);
                        responseLine = in.readLine();
                    }

                    if (responseLine == null) {
                        System.out.println("The server closed the connection.");
                        return;
                    }
                }

                if (line.equals("QUIT") && firstLine.equals("OK")) {
                    System.out.println("Bye.");
                    return;
                }
            }

        } catch (UnknownHostException e) {
            System.err.println("Unknown host: " + host);
        } catch (ConnectException e) {
            System.err.println("Cannot connect to " + host + ":" + port
                    + ". Is the server running? Check --host and --port.");
        } catch (IOException e) {
            System.err.println("Connection lost: " + e.getMessage());
        }
    }

    // Every message ends with a newline, then we flush to really send it.
    private void send(BufferedWriter out, String message) throws IOException {
        out.write(message + "\n");
        out.flush();
    }
}
