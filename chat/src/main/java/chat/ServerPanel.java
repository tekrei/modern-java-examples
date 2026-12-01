package chat;

import javax.swing.*;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Bu sinif server panelin olusturup tabpanede ilgili alanlarin yerlesmesini ve
 * server operationlerinin gerceklestirilmesini saglar
 */
class ServerPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private JTextField txtPortNumber = null;

    private JButton btnConnect = null;

    private JButton btnKop = null;

    private JScrollPane scrPane = null;

    private JTextArea txtMessagelar = null;

    // Servernun dinleme isini surdurecek olan thread
    private ServerThread _thread = null;

    ServerPanel() {
        super();
        // Arayuzu olusturalim
        initialize();
    }

    private void initialize() {
        JLabel lblPortNumber = new JLabel();
        lblPortNumber.setBounds(new java.awt.Rectangle(15, 15, 171, 31));
        lblPortNumber.setText("Port:");
        this.setLayout(null);
        this.setBounds(new java.awt.Rectangle(0, 0, 300, 300));
        this.add(lblPortNumber, null);
        this.add(getTxtPortNumber(), null);
        this.add(getBtnConnect(), null);
        this.add(getBtnKop(), null);

        this.add(getTxtMessagelar(), null);
    }

    private JTextField getTxtPortNumber() {
        if (txtPortNumber == null) {
            txtPortNumber = new JTextField();
            txtPortNumber.setBounds(new java.awt.Rectangle(195, 15, 91, 31));
        }
        return txtPortNumber;
    }

    private JScrollPane getTxtMessagelar() {
        if (scrPane == null) {
            txtMessagelar = new JTextArea();
            scrPane = new JScrollPane(txtMessagelar);
            scrPane.setBounds(new java.awt.Rectangle(15, 105, 271, 181));
        }
        return scrPane;
    }

    private JButton getBtnConnect() {
        if (btnConnect == null) {
            btnConnect = new JButton();
            btnConnect.setBounds(new java.awt.Rectangle(15, 60, 121, 31));
            btnConnect.setText("START");
            // Alt tusuyla beraber b tusuna basilinca eylem olussun
            btnConnect.setMnemonic('b');
            // Tiklamada, Alt+b'de enterda olusacak eylem
            btnConnect.addActionListener(e -> {
                try {
                    // Girilen port number bos degil ve number
                    // ise connectsin
                    connect(Integer.parseInt(txtPortNumber.getText()));
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null,
                            "Please check the port number.");
                }
            });
        }
        return btnConnect;
    }

    private JButton getBtnKop() {
        if (btnKop == null) {
            btnKop = new JButton("STOP");
            btnKop.setBounds(new java.awt.Rectangle(180, 60, 106, 31));
            // Alt+K kombinasyonunda eylem olussun
            btnKop.setMnemonic('k');
            // Eylemi ayarlayalim
            btnKop.addActionListener(e -> {
                // dugmeye basilinca connectionyi disconnect
                disconnect();
            });
        }
        return btnKop;
    }

    private void connect(int port) {
        try {
            _thread = new ServerThread(port);
            _thread.execute();
            this.updateUI();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "An error occurred:"
                    + e.getMessage());
        }
    }

    private void disconnect() {
        // While dongusunu kirmaliyiz
        if (_thread != null) {
            _thread.stopServer();
            _thread = null;
        }
    }

    private void messageEkle(String message) {
        if (message != null && !message.equals("")) {
            txtMessagelar.setText(message + "\n" + txtMessagelar.getText());
        }
    }

    /**
     * Bu thread sinifi Swing'teki thread problemleri nedeniyle SwingWorker
     * sinifindan turetilmistir. Boylece Swing+Thread runningmasi duzelmistir.
     */
    class ServerThread extends SwingWorker<String, Object> {

        private final int _port;

        private boolean running = true;

        private ServerSocket server = null;

        private ServerThread(int port) {
            _port = port;
        }

        public String doInBackground() {
            try {
                messageEkle("Server started.");
                // Server soketini yarat
                server = new ServerSocket(_port);

                // running dogru oldukca runningacak
                while (running) {
                    // Beklemeye basliyor
                    messageEkle("Waiting for clients.");
                    // Soketimiz client dinlemeye basladi
                    Socket client = server.accept();
                    // Bir client gelince chat kotarici devreye giriyor
                    messageEkle(client.getInetAddress()
                            + " addressnden client kabul edildi!");
                    ChatHandler c = new ChatHandler(client);
                    // Use a virtual thread for each blocking socket handler.
                    Thread.startVirtualThread(c);
                }
            } catch (IOException e) {
                System.err.println("Error: " + e.getMessage());
            }
            return null;
        }

        void stopServer() {
            // thread stopulacak
            // runningmayi stopalim
            running = false;
            try {
                // soketi kapatalim
                server.close();
                messageEkle("Server stopped.");
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }
}
