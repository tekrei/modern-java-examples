package chat;

import javax.swing.*;
import java.io.*;
import java.net.Socket;

/**
 * Bu sinif client panelini olusturup tabpanede ilgili sahalarin yerlesmesini
 * client operationlerinin gerceklestirilmesini saglar
 */
class ClientPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private JTextField txtPortNumber = null;

    private JButton btnConnect = null;

    private JButton btnDisconnect = null;

    private JTextField txtMessage = null;

    private JButton btnSend = null;

    private JTextArea txtMessagelar = null;

    private JScrollPane scrMessagelar = null;

    private JTextField txtServerAddress = null;

    // Gelen messagelari bu akimdan okuyoruz
    private DataInputStream dis;

    // Gidecek messagelari bu akima yaziyoruz
    private DataOutputStream dos;

    // Clientnin connectmasiyla acilan soket
    private Socket s;

    // Serverdan gelen messagelari surekli dinlemek icin bu threade ihtiyacimiz
    // var
    private MessageDinleyici messageDinleyici;

    ClientPanel() {
        super();
        // Arayuzu olusturalim
        initialize();
    }

    private void initialize() {
        JLabel lblHost = new JLabel();
        lblHost.setBounds(new java.awt.Rectangle(15, 15, 166, 30));
        lblHost.setText("Server Address:");
        JLabel lblPortNumber = new JLabel();
        lblPortNumber.setBounds(new java.awt.Rectangle(15, 45, 166, 31));
        lblPortNumber.setText("Port:");
        this.setLayout(null);
        this.setBounds(new java.awt.Rectangle(0, 0, 400, 400));
        this.add(lblPortNumber, null);
        this.add(getTxtPortNumber(), null);
        this.add(getBtnConnect(), null);
        this.add(getBtnDisconnect(), null);
        this.add(getTxtMessage(), null);
        this.add(getBtnSend(), null);
        this.add(getTxtMessagelar(), null);

        this.add(lblHost, null);
        this.add(getTxtServerAddress(), null);
    }

    private JTextField getTxtPortNumber() {
        if (txtPortNumber == null) {
            txtPortNumber = new JTextField();
            txtPortNumber.setBounds(new java.awt.Rectangle(195, 45, 121, 31));
        }
        return txtPortNumber;
    }

    private JButton getBtnConnect() {
        if (btnConnect == null) {
            btnConnect = new JButton();
            btnConnect.setBounds(new java.awt.Rectangle(45, 90, 136, 31));
            btnConnect.setMnemonic(java.awt.event.KeyEvent.VK_B);
            btnConnect.setText("CONNECT");
            btnConnect.addActionListener(e -> {
                try {
                    // Server addressni ve port numberni kullanarak
                    // connectalim
                    connect(txtServerAddress.getText(), Integer
                            .parseInt(txtPortNumber.getText()));
                } catch (Exception ex) {
                    JOptionPane
                            .showMessageDialog(null,
                                    "Please check the port number and server address.");
                    System.err.println("Error: " + ex.getMessage());
                }
            });
        }
        return btnConnect;
    }

    private JButton getBtnDisconnect() {
        if (btnDisconnect == null) {
            btnDisconnect = new JButton();
            btnDisconnect.setBounds(new java.awt.Rectangle(210, 90, 136, 31));
            btnDisconnect.setActionCommand("DISCONNECT");
            btnDisconnect.setMnemonic(java.awt.event.KeyEvent.VK_K);
            btnDisconnect.setText("DISCONNECT");
            btnDisconnect.addActionListener(e -> {
                // Var olan connection disconnectilacak
                disconnect();
            });
        }
        return btnDisconnect;
    }

    private JTextField getTxtServerAddress() {
        if (txtServerAddress == null) {
            txtServerAddress = new JTextField();
            txtServerAddress.setBounds(new java.awt.Rectangle(195, 15, 195, 29));
        }
        return txtServerAddress;
    }

    private JTextField getTxtMessage() {
        if (txtMessage == null) {
            txtMessage = new JTextField();
            txtMessage.setBounds(new java.awt.Rectangle(15, 135, 287, 31));
        }
        return txtMessage;
    }

    private JScrollPane getTxtMessagelar() {
        if (scrMessagelar == null) {
            txtMessagelar = new JTextArea();
            scrMessagelar = new JScrollPane(txtMessagelar);
            scrMessagelar.setBounds(new java.awt.Rectangle(15, 174, 376, 217));
        }
        return scrMessagelar;
    }

    private JButton getBtnSend() {
        if (btnSend == null) {
            btnSend = new JButton();
            btnSend.setBounds(new java.awt.Rectangle(300, 135, 91, 31));
            btnSend.setMnemonic(java.awt.event.KeyEvent.VK_G);
            btnSend.setText("SEND");
            btnSend.addActionListener(e -> {
                // Kullanicinin girdigi message serverya sendilsin
                send();
            });
            btnSend.setEnabled(false);
        }
        return btnSend;
    }

    /**
     * Bu metod serverya connectmada kullanilmaktadir parametre olarak server
     * address ve port numberni almaktadir connect dugmesine basilinca
     * runningmaktadir
     */
    private void connect(String server, int port) {
        // Eger bir connection yoksa
        if (s == null) {
            try {
                // Yeni bir soket connectionsi ac
                s = new Socket(server, port);
                // Okuyacagimiz akimi olustur
                this.dis = new DataInputStream(new BufferedInputStream(s
                        .getInputStream()));
                // Yazacagimiz akimi olustur
                this.dos = new DataOutputStream(new BufferedOutputStream(s
                        .getOutputStream()));
                // Message kutusuna odaklan
                txtMessage.requestFocus();
                // Message dinlemeye baslamak icin
                // threadi yarat
                messageDinleyici = new MessageDinleyici();
                // connection oldugu icin sendme dugmesini aktifle
                btnSend.setEnabled(true);

            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "An error occurred:"
                        + e.getMessage());
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    /**
     * Bu metod eger aktif bir connection varsa onu kapatmamizi sagliyor disconnect
     * dugmesine basilinca cagrilmaktadir
     */
    private void disconnect() {
        // Eger soket aciksa
        if (s != null) {
            try {
                // yazilan akimi kapat
                dos.close();
                // okunan akimi kapat
                dis.close();
                // soketi kapat
                s.close();
                // message dinleyici threadini stop
                if (messageDinleyici != null) {
                    messageDinleyici.stopListening();
                }
                // connection kapandigi icin sendme dugmesini disable et
                messageDinleyici = null;
                s = null;
                btnSend.setEnabled(false);
            } catch (IOException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }

    /**
     * Bu metod kullanicinin girdigi messagei serverya sendmektedir
     */
    private void send() {
        try {
            // Metin kutusuna yazilan messagei yazma akimina yaz
            dos.writeUTF(txtMessage.getText());
            // yazma akimini bosalt
            dos.flush();
            // message kutusunu bosalt
            txtMessage.setText("");
            // message kutusuna odaklan
            txtMessage.requestFocus();
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }

    }

    /**
     * Bu sinif serverdan gelen messagelari connection oldugu surece dinleyen thread
     * sinifidir
     */
    class MessageDinleyici extends Thread {
        // connection kapanirsa runningmasi duracak
        private boolean running = true;

        MessageDinleyici() {
            // runningmaya yaratilir yaratilmaz basla
            this.start();
        }

        /**
         * Bu metod asil runningan kisimdir, thread'ten gelmistir doldurulmasi
         * gerekmektedir
         */
        public void run() {
            try {
                // running dogru oldukca runningmaya devam et
                while (running) {
                    // okuma akimindan veri oku
                    String line = dis.readUTF();
                    // bu okunan veriyi message alanina ekle
                    txtMessagelar.setText(line + "\n" + txtMessagelar.getText());
                }
            } catch (IOException ex) {
                System.err.println("Error: " + ex.getMessage());
            }
        }

        void stopListening() {
            // runningmayi stop
            running = false;
        }
    }
}
