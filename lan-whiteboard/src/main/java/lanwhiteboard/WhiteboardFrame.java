package lanwhiteboard;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class WhiteboardFrame extends JFrame {
    private final WhiteboardConnection connection;
    private final BoardCanvas canvas = new BoardCanvas();
    private final JLabel status = new JLabel("Draw to share with connected clients.");

    public WhiteboardFrame(WhiteboardConnection connection, String title) {
        super(title);
        this.connection = Objects.requireNonNull(connection);
        buildInterface();
        connection.setListener(this::receive);
        connection.setErrorHandler(this::showError);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                connection.close();
            }
        });
    }

    private void buildInterface() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(640, 480));
        setSize(900, 650);
        setLocationByPlatform(true);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton colorButton = new JButton("Choose color");
        JButton clearButton = new JButton("Clear board");
        colorButton.addActionListener(event -> chooseColor());
        clearButton.addActionListener(event -> connection.send(new BoardMessage.Clear()));
        toolbar.add(colorButton);
        toolbar.add(clearButton);

        JPanel content = new JPanel(new BorderLayout(6, 6));
        content.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        content.add(toolbar, BorderLayout.NORTH);
        content.add(canvas, BorderLayout.CENTER);
        content.add(status, BorderLayout.SOUTH);
        setContentPane(content);
    }

    private void receive(BoardMessage message) {
        SwingUtilities.invokeLater(() -> {
            canvas.apply(message);
            status.setText(message instanceof BoardMessage.Clear
                    ? "Board cleared." : "Shared update received.");
        });
    }

    private void chooseColor() {
        Color chosen = JColorChooser.showDialog(this, "Choose drawing color", canvas.color());
        if (chosen != null) {
            canvas.setColor(chosen);
        }
    }

    private void showError(String message) {
        SwingUtilities.invokeLater(() -> {
            status.setText(message);
            JOptionPane.showMessageDialog(this, message, "LAN Whiteboard", JOptionPane.ERROR_MESSAGE);
        });
    }

    private final class BoardCanvas extends JPanel {
        private final List<BoardMessage.Stroke> strokes = new ArrayList<>();
        private Color color = Color.BLUE;
        private Point2D previousPoint;

        private BoardCanvas() {
            setBackground(Color.WHITE);
            setOpaque(true);
            setBorder(BorderFactory.createLineBorder(Color.GRAY));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    previousPoint = event.getPoint();
                }

                @Override
                public void mouseReleased(MouseEvent event) {
                    previousPoint = null;
                }
            });
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseDragged(MouseEvent event) {
                    if (previousPoint == null) {
                        previousPoint = event.getPoint();
                        return;
                    }
                    BoardMessage.Stroke stroke = new BoardMessage.Stroke(
                            coordinate(previousPoint.getX()),
                            coordinate(previousPoint.getY()),
                            coordinate(event.getX()),
                            coordinate(event.getY()),
                            color.getRGB() & 0xFFFFFF
                    );
                    previousPoint = event.getPoint();
                    connection.send(stroke);
                }
            });
        }

        private Color color() {
            return color;
        }

        private void setColor(Color color) {
            this.color = color;
        }

        private void apply(BoardMessage message) {
            if (message instanceof BoardMessage.Clear) {
                strokes.clear();
            } else if (message instanceof BoardMessage.Stroke stroke) {
                strokes.add(stroke);
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D drawing = (Graphics2D) graphics.create();
            try {
                drawing.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                drawing.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (BoardMessage.Stroke stroke : strokes) {
                    drawing.setColor(new Color(stroke.rgb()));
                    drawing.drawLine(stroke.x1(), stroke.y1(), stroke.x2(), stroke.y2());
                }
            } finally {
                drawing.dispose();
            }
        }

        private int coordinate(double value) {
            return Math.max(0, Math.min(8192, (int) value));
        }
    }
}
