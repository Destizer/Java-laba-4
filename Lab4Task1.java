import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Lab4Task1 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Lab4Task1::createWindow);
    }

    private static void createWindow() {
        JFrame frame = new JFrame("Движущийся шар");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        BallPanel ballPanel = new BallPanel();
        JButton pauseButton = new JButton("Пауза");
        pauseButton.addActionListener(event -> {
            boolean running = ballPanel.toggleAnimation();
            pauseButton.setText(running ? "Пауза" : "Старт");
        });

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER));
        controls.add(pauseButton);
        frame.add(ballPanel, BorderLayout.CENTER);
        frame.add(controls, BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        ballPanel.timer.start();
    }

    private static class BallPanel extends JPanel {
        private static final int DIAMETER = 42;
        private int x = 70;
        private int y = 55;
        private int dx = 4;
        private int dy = 3;
        private final Timer timer = new Timer(16, event -> moveBall());

        BallPanel() {
            setPreferredSize(new Dimension(600, 360));
            setBackground(new Color(238, 245, 252));
        }

        boolean toggleAnimation() {
            if (timer.isRunning()) {
                timer.stop();
                return false;
            }
            timer.start();
            return true;
        }

        private void moveBall() {
            int maxX = Math.max(0, getWidth() - DIAMETER);
            int maxY = Math.max(0, getHeight() - DIAMETER);
            x += dx;
            y += dy;

            // Учитываем диаметр шара, чтобы границы касался его край.
            if (x <= 0 || x >= maxX) {
                x = Math.clamp(x, 0, maxX);
                dx = x == 0 ? Math.abs(dx) : -Math.abs(dx);
            }
            if (y <= 0 || y >= maxY) {
                y = Math.clamp(y, 0, maxY);
                dy = y == 0 ? Math.abs(dy) : -Math.abs(dy);
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(32, 109, 200));
                g.fillOval(x, y, DIAMETER, DIAMETER);
            } finally {
                g.dispose();
            }
        }
    }
}
