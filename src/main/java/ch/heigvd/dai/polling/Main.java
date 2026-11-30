package ch.heigvd.dai.polling;

import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(
        name = "polling",
        mixinStandardHelpOptions = true,
        version = "1.0",
        description = "A network polling application (TCP and UDP)")
public class Main {

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Main()).execute(args);
        System.exit(exitCode);
    }
}
