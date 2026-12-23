import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Line2D;
import java.util.Random;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Lab4Task2 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Lab4Task2::createWindow);
    }

    private static void createWindow() {
        JFrame frame = new JFrame("Зимний снегопад");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        SnowPanel snowPanel = new SnowPanel();
        frame.add(snowPanel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        snowPanel.timer.start();
    }

    private static class SnowPanel extends JPanel {
        private static final int INITIAL_WIDTH = 800;
        private static final int INITIAL_HEIGHT = 600;
        private final Random random = new Random();
        private final Snowflake[] snowflakes = new Snowflake[100];
        private final Timer timer = new Timer(16, event -> updateSnow());

        SnowPanel() {
            setPreferredSize(new Dimension(INITIAL_WIDTH, INITIAL_HEIGHT));
            for (int i = 0; i < snowflakes.length; i++) {
                snowflakes[i] = new Snowflake(random, INITIAL_WIDTH, INITIAL_HEIGHT);
            }
        }

        private void updateSnow() {
            for (Snowflake snowflake : snowflakes) {
                snowflake.move(getWidth(), getHeight(), random);
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setPaint(new GradientPaint(0, 0, new Color(9, 17, 39),
                        0, getHeight(), new Color(30, 55, 85)));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(new Color(222, 239, 255));
                g.setStroke(new BasicStroke(1.15f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (Snowflake snowflake : snowflakes) {
                    snowflake.draw(g);
                }
            } finally {
                g.dispose();
            }
        }
    }
}

class Snowflake {
    private double x;
    private double y;
    private final double radius;
    private final double fallSpeed;
    private final double swayAmplitude;
    private final double swaySpeed;
    private double phase;

    Snowflake(Random random, int width, int height) {
        x = random.nextDouble() * width;
        y = random.nextDouble() * height;
        radius = random.nextDouble(2, 7);
        fallSpeed = random.nextDouble(0.7, 2.8);
        swayAmplitude = random.nextDouble(4, 17);
        swaySpeed = random.nextDouble(0.015, 0.045);
        phase = random.nextDouble(2 * Math.PI);
    }

    void move(int width, int height, Random random) {
        y += fallSpeed;
        phase = (phase + swaySpeed) % (2 * Math.PI);

        // Переносим снежинку наверх, когда она целиком скрылась за нижней границей.
        if (y - radius > height) {
            x = random.nextDouble() * width;
            y = -radius;
        }
    }

    void draw(Graphics2D g) {
        double centerX = x + swayAmplitude * Math.sin(phase);
        // Три диаметра под углом 60° образуют шесть лучей.
        for (int i = 0; i < 3; i++) {
            double angle = i * Math.PI / 3;
            double dx = radius * Math.cos(angle);
            double dy = radius * Math.sin(angle);
            g.draw(new Line2D.Double(centerX - dx, y - dy, centerX + dx, y + dy));
        }
    }
}
