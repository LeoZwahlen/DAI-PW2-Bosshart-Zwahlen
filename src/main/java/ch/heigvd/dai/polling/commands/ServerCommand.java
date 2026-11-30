package ch.heigvd.dai.polling.commands;

import ch.heigvd.dai.polling.PollService;
import ch.heigvd.dai.polling.TcpServer;
import ch.heigvd.dai.polling.UdpServer;
import java.io.IOException;
import java.net.BindException;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "server",
        description = "Start the polling server (TCP and UDP)",
        mixinStandardHelpOptions = true)
public class ServerCommand implements Callable<Integer> {

    @Option(
            names = {"-p", "--port"},
            description = "TCP port (default: ${DEFAULT-VALUE})",
            defaultValue = "12345")
    private int port;

    @Option(
            names = {"-u", "--udp-port"},
            description = "UDP port (default: ${DEFAULT-VALUE})",
            defaultValue = "12346")
    private int udpPort;

    @Option(
            names = {"-t", "--threads"},
            description = "maximum number of TCP clients handled at the same"
                    + " time (default: ${DEFAULT-VALUE})",
            defaultValue = "10")
    private int threads;

    @Override
    public Integer call() {

        // One service shared by both servers: same polls for TCP and UDP.
        PollService pollService = new PollService();

        // The UDP server runs in its own thread, the TCP server blocks
        // the main thread.
        Thread udpThread = new Thread(new UdpServer(udpPort, pollService));
        udpThread.setDaemon(true);
        udpThread.start();

        try {
            new TcpServer(port, threads, pollService).start();
        } catch (BindException e) {
            System.err.println("Port " + port
                    + " is already in use. Choose another one with --port.");
            return 1;
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            return 1;
        }

        return 0;
    }
}
