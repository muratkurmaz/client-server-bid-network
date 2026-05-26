package auction;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Arrays;

/**
 * Command-line client for the bid network server.
 */
public class Client {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 6001;

    public static void main(String[] args) {
        ClientOptions options = parseOptions(args);
        if (options == null) {
            System.exit(1);
        }

        String[] command = options.command;
        if (!isValidCommand(command)) {
            printUsage();
            System.exit(1);
        }

        String request = String.join(" ", command);

        try (Socket socket = new Socket(options.host, options.port);
             DataOutputStream out = new DataOutputStream(socket.getOutputStream());
             DataInputStream in = new DataInputStream(socket.getInputStream())) {

            out.writeUTF(request);
            out.flush();

            String response = in.readUTF();
            System.out.println(response);
        } catch (IOException exception) {
            System.err.println("Could not connect to server at " + options.host + ":" + options.port);
            System.err.println("Make sure the server is running before sending commands.");
            System.exit(2);
        }
    }

    private static ClientOptions parseOptions(String[] args) {
        String host = DEFAULT_HOST;
        int port = DEFAULT_PORT;
        int index = 0;

        while (index < args.length) {
            if (args[index].equals("--host") && index + 1 < args.length) {
                host = args[index + 1];
                index += 2;
            } else if (args[index].equals("--port") && index + 1 < args.length) {
                try {
                    port = Integer.parseInt(args[index + 1]);
                } catch (NumberFormatException exception) {
                    System.err.println("Port must be an integer.");
                    return null;
                }
                index += 2;
            } else {
                break;
            }
        }

        String[] command = Arrays.copyOfRange(args, index, args.length);
        return new ClientOptions(host, port, command);
    }

    private static boolean isValidCommand(String[] command) {
        if (command.length == 0) {
            return false;
        }

        switch (command[0]) {
            case "show":
            case "quit":
                return command.length == 1;
            case "item":
                return command.length == 2 && !command[1].isBlank();
            case "bid":
                if (command.length != 3 || command[1].isBlank()) {
                    return false;
                }
                try {
                    Double.parseDouble(command[2]);
                    return true;
                } catch (NumberFormatException exception) {
                    return false;
                }
            default:
                return false;
        }
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  java -cp build/classes auction.Client [--host HOST] [--port PORT] show");
        System.out.println("  java -cp build/classes auction.Client [--host HOST] [--port PORT] item <item-name>");
        System.out.println("  java -cp build/classes auction.Client [--host HOST] [--port PORT] bid <item-name> <amount>");
        System.out.println("  java -cp build/classes auction.Client [--host HOST] [--port PORT] quit");
    }

    private static class ClientOptions {
        private final String host;
        private final int port;
        private final String[] command;

        private ClientOptions(String host, int port, String[] command) {
            this.host = host;
            this.port = port;
            this.command = command;
        }
    }
}
