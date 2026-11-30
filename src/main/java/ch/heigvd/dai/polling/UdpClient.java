package ch.heigvd.dai.polling;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;

/**
 * Interactive UDP client: sends each line as one datagram
 * and prints the answer.
 */
public class UdpClient {

    private static final int TIMEOUT_MS = 2000;
    private static final int MAX_DATAGRAM_SIZE = 1024;

    private static final String HELP = """
            Commands (UDP only supports RESULTS):
              RESULTS <poll-id>   show the votes of a poll
              HELP                show this help
              QUIT                leave

            Example: RESULTS 1
            """;

    private final String host;
    private final int port;

    public UdpClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start() {

        try (DatagramSocket socket = new DatagramSocket();
             BufferedReader keyboard = new BufferedReader(
                     new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            InetAddress address = InetAddress.getByName(host);

            // Do not wait forever for an answer: UDP can lose datagrams.
            socket.setSoTimeout(TIMEOUT_MS);

            System.out.println("UDP client for " + host + ":" + port);
            System.out.println();
            System.out.print(HELP);
            System.out.println();

            while (true) {

                System.out.print("> ");
                System.out.flush();

                String line = keyboard.readLine();

                if (line == null) {
                    System.out.println();
                    return;
                }

                line = line.strip();

                if (line.isEmpty()) {
                    continue;
                }

                if (line.equals("HELP")) {
                    System.out.print(HELP);
                    continue;
                }

                // UDP has no connection to close, so QUIT is local:
                // we just stop, no datagram is sent.
                if (line.equals("QUIT")) {
                    System.out.println("Bye.");
                    return;
                }

                byte[] data = line.getBytes(StandardCharsets.UTF_8);
                socket.send(new DatagramPacket(data, data.length, address, port));

                try {
                    byte[] buffer = new byte[MAX_DATAGRAM_SIZE];
                    DatagramPacket response =
                            new DatagramPacket(buffer, buffer.length);

                    socket.receive(response);

                    String answer = new String(response.getData(),
                            response.getOffset(), response.getLength(),
                            StandardCharsets.UTF_8).strip();

                    printAnswer(answer);

                } catch (SocketTimeoutException e) {
                    System.out.println("No answer from " + host + ":" + port
                            + " within 2 seconds. UDP does not guarantee"
                            + " delivery: check that the server is running"
                            + " and try again.");
                }
            }

        } catch (UnknownHostException e) {
            System.err.println("Unknown host: " + host);
        } catch (SocketException e) {
            System.err.println("UDP error: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Connection lost: " + e.getMessage());
        }
    }

    private void printAnswer(String answer) {

        if (ResponseUtils.isError(answer)) {
            System.out.println(ResponseUtils.formatError(answer));
            return;
        }

        // Success: "Java=0;C++=1" becomes one "Java: 0" line per option.
        for (String result : answer.split(";")) {
            System.out.println(result.replace("=", ": "));
        }
    }
}
