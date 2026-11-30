package ch.heigvd.dai.polling;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

/**
 * UDP server: answers each request datagram with one response datagram.
 */
public class UdpServer implements Runnable {

    // Maximum size of a datagram (see PROTOCOL.md).
    private static final int MAX_DATAGRAM_SIZE = 1024;

    private final int port;
    private final UdpRequestHandler handler;

    public UdpServer(int port, PollService pollService) {
        this.port = port;
        this.handler = new UdpRequestHandler(pollService);
    }

    @Override
    public void run() {

        // new DatagramSocket(port) listens on all interfaces.
        try (DatagramSocket socket = new DatagramSocket(port)) {

            System.out.println("UDP server started on port " + port);

            byte[] buffer = new byte[MAX_DATAGRAM_SIZE];

            while (true) {

                try {
                    DatagramPacket request =
                            new DatagramPacket(buffer, buffer.length);

                    // Wait for a request.
                    socket.receive(request);

                    // Only use the bytes that were really received.
                    String message = new String(
                            request.getData(),
                            request.getOffset(),
                            request.getLength(),
                            StandardCharsets.UTF_8);

                    System.out.println("UDP request from "
                            + request.getSocketAddress() + ": "
                            + message.strip());

                    byte[] response = handler.handle(message)
                            .getBytes(StandardCharsets.UTF_8);

                    // Answer to the address and port of the sender.
                    socket.send(new DatagramPacket(
                            response,
                            response.length,
                            request.getSocketAddress()));

                } catch (IOException e) {
                    // A problem with one packet must not stop the server.
                    System.err.println("UDP error: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.err.println("Cannot start the UDP server on port "
                    + port + ": " + e.getMessage());
        }
    }
}
