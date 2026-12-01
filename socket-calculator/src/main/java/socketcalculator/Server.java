package socketcalculator;

import javax.swing.*;
import java.awt.*;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server extends JFrame {

    private static final long serialVersionUID = 1L;
    private ServerThread st;
    private JTextField txtPort;

    private Server() {
        super();
        initialize();
    }

    public static void main(String[] args) {
        new Server();
    }

    private void initialize() {
        this.setSize(new Dimension(367, 225));
        this.setTitle("CalcServer");
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.getContentPane().setLayout(new GridLayout(0, 2));

        this.getContentPane().add(new JLabel("Port:"));
        txtPort = new JTextField("9999");
        this.getContentPane().add(txtPort);
        JButton btnStart = new JButton("START");
        btnStart.addActionListener(e -> {
            try {
                // start a new thread for listening
                st = new ServerThread();
                // start the thread
                st.start();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "ERROR: " + ex.getMessage());
            }
        });

        this.getContentPane().add(btnStart);
        JButton btnStop = new JButton("STOP");
        btnStop.addActionListener(e -> {
            if (st != null) {
                // Stop server thread
                st.stopServer();
            }
            st = null;
        });
        this.getContentPane().add(btnStop);

        this.setVisible(true);
    }

    class ServerThread extends Thread {

        private ServerSocket ss;
        private ExecutorService clientExecutor;

        private boolean isOpen = true;

        /**
         * Baslat dugmesine basilinca runningacak olan start metodu
         */
        public void run() {
            try {
                System.out.println("Starting server!");
                // create server socket for listening
                ss = new ServerSocket(Integer.parseInt(txtPort.getText()));
                clientExecutor = Executors.newVirtualThreadPerTaskExecutor();
                // it will always listen as long as it is not terminated
                isOpen = true;

                while (isOpen) {
                    try {
                        // wait for client connection
                        Socket socket = ss.accept();
                        System.out.println("Client connected from " + socket.getInetAddress().getHostName());
                        clientExecutor.submit(() -> handleClient(socket));
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                }
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }

        void stopServer() {
            try {
                // close the socket
                ss.close();
                if (clientExecutor != null) {
                    clientExecutor.close();
                }
                // don't wait for connections anymore
                isOpen = false;
                // stop thread
                this.interrupt();
                System.out.println("Server terminated!");
            } catch (IOException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }

        private Operation calculate(Operation operation) {
            float result = switch (operation.getOperationType()) {
                case ADD -> operation.getNumber1() + operation.getNumber2();
                case SUBTRACT -> operation.getNumber1() - operation.getNumber2();
                case DIVIDE -> (float) operation.getNumber1() / operation.getNumber2();
                case MULTIPLY -> operation.getNumber1() * operation.getNumber2();
            };
            operation.setResult(result);
            return operation;
        }

        private void handleClient(Socket socket) {
            try (socket;
                 DataInputStream in = new DataInputStream(socket.getInputStream());
                 DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {
                Operation.OperationType operationType =
                        Operation.OperationType.fromWireCode(in.readInt());
                Operation request = new Operation(operationType, in.readInt(), in.readInt());
                out.writeFloat(calculate(request).getResult());
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }
}