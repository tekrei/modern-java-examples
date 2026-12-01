package xox;

import xox.ui.BoardPanel;
import xox.ui.SidePanel;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.Dimension;
import java.awt.Rectangle;

public final class Main extends JFrame {
    private static final long serialVersionUID = 1L;

    private BoardPanel boardPanel;
    private SidePanel sidePanel;

    private Main() {
        super("Modern Java Tic-Tac-Toe");
        initialize();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }

    private void initialize() {
        setSize(new Dimension(295, 180));
        setResizable(false);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(null);
        add(getBoardPanel());
        add(getSidePanel());
        setVisible(true);
    }

    private BoardPanel getBoardPanel() {
        if (boardPanel == null) {
            boardPanel = new BoardPanel(this);
            boardPanel.setBounds(new Rectangle(135, 0, 150, 150));
        }
        return boardPanel;
    }

    private SidePanel getSidePanel() {
        if (sidePanel == null) {
            sidePanel = new SidePanel();
            sidePanel.setBounds(new Rectangle(0, 0, 135, 130));
        }
        return sidePanel;
    }

    public void addScore(String winner) {
        sidePanel.addPoint(winner);
        JOptionPane.showMessageDialog(this, "Winner is " + winner);
    }
}
