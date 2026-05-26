package auction;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Multi-threaded auction server for a simple client-server bidding protocol.
 */
public class Server {
    private static final int DEFAULT_PORT = 6001;
    private static final int MAX_CLIENT_THREADS = 30;

    private final ExecutorService executorService = Executors.newFixedThreadPool(MAX_CLIENT_THREADS);
    private volatile boolean running = true;
    private ServerSocket serverSocket;
    private Item itemList;

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length == 1) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException exception) {
                System.err.println("Port must be an integer.");
                System.exit(1);
            }
        }

        new Server().runServer(port);
    }

    private void runServer(int port) {
        try {
            initialiseLogFile();
            serverSocket = new ServerSocket(port);
            System.out.println("Bid server listening on port " + port);

            while (running) {
                try {
                    Socket socket = serverSocket.accept();
                    executorService.submit(new ServiceRequest(socket));
                } catch (IOException exception) {
                    if (running) {
                        System.err.println("Error accepting client connection.");
                        exception.printStackTrace();
                    }
                }
            }
        } catch (IOException exception) {
            System.err.println("Error starting server on port " + port);
            exception.printStackTrace();
        } finally {
            executorService.shutdownNow();
        }
    }

    private void initialiseLogFile() throws IOException {
        File logDirectory = new File("logs");
        if (!logDirectory.exists() && !logDirectory.mkdirs()) {
            throw new IOException("Could not create logs directory.");
        }

        File logFile = new File(logDirectory, "server.log");
        if (logFile.exists() && !logFile.delete()) {
            throw new IOException("Could not reset server log file.");
        }
        if (!logFile.createNewFile()) {
            throw new IOException("Could not create server log file.");
        }
    }

    private synchronized String addItem(String itemName) {
        if (findItem(itemName) != null) {
            return "Failure.";
        }

        Item newItem = new Item(itemName);
        if (itemList == null) {
            itemList = newItem;
        } else {
            Item current = itemList;
            while (current.next != null) {
                current = current.next;
            }
            current.next = newItem;
        }
        return "Success.";
    }

    private synchronized String showItems() {
        if (itemList == null) {
            return "There are currently no items in this auction.";
        }

        StringBuilder response = new StringBuilder();
        Item current = itemList;
        while (current != null) {
            String bidder = current.getClientIP().isEmpty() ? "<no bids>" : current.getClientIP();
            response.append(String.format("%-20s : %.1f : %s%n", current.getItem(), current.getQuoteAmount(), bidder));
            current = current.next;
        }
        return response.toString().trim();
    }

    private synchronized String placeBid(String itemName, double amount, String clientIP) {
        Item item = findItem(itemName);
        if (item == null) {
            return "Failure.";
        }

        if (amount > item.getQuoteAmount()) {
            item.setQuoteAmount(amount);
            item.setClientIP(clientIP);
            return "Accepted.";
        }
        return "Rejected.";
    }

    private Item findItem(String itemName) {
        Item current = itemList;
        while (current != null) {
            if (current.getItem().equals(itemName)) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    private void requestShutdown() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException ignored) {
            // Server is already shutting down.
        }
    }

    private class ServiceRequest implements Runnable {
        private final Socket socket;

        private ServiceRequest(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (Socket connection = socket;
                 DataInputStream in = new DataInputStream(connection.getInputStream());
                 DataOutputStream out = new DataOutputStream(connection.getOutputStream())) {

                String request = in.readUTF().trim();
                String clientIP = getClientIP(connection);
                logRequest(clientIP, request);

                String response = processRequest(request, clientIP);
                out.writeUTF(response);
                out.flush();
            } catch (IOException exception) {
                System.err.println("Error processing client request.");
            }
        }

        private String processRequest(String request, String clientIP) {
            String[] command = request.split("\\s+");

            switch (command[0]) {
                case "item":
                    if (command.length != 2) {
                        return "Failure.";
                    }
                    return addItem(command[1]);
                case "show":
                    return showItems();
                case "bid":
                    if (command.length != 3) {
                        return "Failure.";
                    }
                    try {
                        return placeBid(command[1], Double.parseDouble(command[2]), clientIP);
                    } catch (NumberFormatException exception) {
                        return "Failure.";
                    }
                case "quit":
                    requestShutdown();
                    return "Server Shutdown!";
                default:
                    return "Failure.";
            }
        }

        private String getClientIP(Socket connection) {
            InetAddress address = connection.getInetAddress();
            return address.getHostAddress();
        }

        private void logRequest(String clientIP, String request) throws IOException {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy | HH:mm:ss");
            String entry = formatter.format(LocalDateTime.now()) + " | " + clientIP + " | " + request + System.lineSeparator();

            try (FileWriter writer = new FileWriter("logs/server.log", true)) {
                writer.write(entry);
            }
        }
    }
}
