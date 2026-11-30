package ch.heigvd.dai.polling.commands;

import ch.heigvd.dai.polling.TcpClient;
import ch.heigvd.dai.polling.UdpClient;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "client",
        description = "Start an interactive client",
        mixinStandardHelpOptions = true)
public class ClientCommand implements Callable<Integer> {

    public enum Transport {
        TCP,
        UDP
    }

    @Option(
            names = {"-H", "--host"},
            description = "server host (default: ${DEFAULT-VALUE})",
            defaultValue = "localhost")
    private String host;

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
            names = {"-T", "--transport"},
            description = "transport protocol: ${COMPLETION-CANDIDATES}"
                    + " (default: ${DEFAULT-VALUE})",
            defaultValue = "TCP")
    private Transport transport;

    @Override
    public Integer call() {

        if (transport == Transport.TCP) {
            new TcpClient(host, port).start();
        } else {
            new UdpClient(host, udpPort).start();
        }

        return 0;
    }
}
