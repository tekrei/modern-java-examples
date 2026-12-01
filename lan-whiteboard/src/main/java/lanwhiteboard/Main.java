package lanwhiteboard;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.net.InetAddress;

public final class Main {
    private static final int DEFAULT_PORT = 5555;

    private Main() {
    }

    public static void main(String[] args) {
        if (args.length < 2 || args.length > 3
                || !(args[0].equals("--host") || args[0].equals("--connect"))) {
            usage();
            System.exit(2);
        }

        try {
            int port = args.length == 3 ? Integer.parseInt(args[2]) : DEFAULT_PORT;
            WhiteboardConnection connection;
            String title;
            if (args[0].equals("--host")) {
                connection = new WhiteboardServer(InetAddress.getByName(args[1]), port);
                title = "LAN Whiteboard - Hosting on port " + port;
            } else {
                connection = new WhiteboardClient(args[1], port);
                title = "LAN Whiteboard - Connected to " + args[1] + ":" + port;
            }
            SwingUtilities.invokeLater(() -> {
                WhiteboardFrame frame = new WhiteboardFrame(connection, title);
                frame.setVisible(true);
                connection.start();
            });
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("Could not start whiteboard: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static void usage() {
        System.err.println("Usage:");
        System.err.println("  lan-whiteboard --host <bind-address> [port]");
        System.err.println("  lan-whiteboard --connect <host> [port]");
        System.err.println("Use 0.0.0.0 as bind-address to accept clients on LAN interfaces.");
    }
}
