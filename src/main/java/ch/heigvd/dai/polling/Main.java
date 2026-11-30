package ch.heigvd.dai.polling;

import ch.heigvd.dai.polling.commands.ClientCommand;
import ch.heigvd.dai.polling.commands.ServerCommand;
import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(
        name = "polling",
        mixinStandardHelpOptions = true,
        version = "1.0",
        description = "A network polling application (TCP and UDP)",
        subcommands = {ServerCommand.class, ClientCommand.class})
public class Main {

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Main())
                .setCaseInsensitiveEnumValuesAllowed(true)
                .execute(args);
        System.exit(exitCode);
    }
}
