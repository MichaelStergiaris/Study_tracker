package ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;

public class PomodoroPanel extends JPanel {
    public static final int STUDY_SECONDS = 50 * 60;
    public static final int BREAK_SECONDS = 10 * 60;

    public enum Mode {
        STUDY("Διάβασμα", STUDY_SECONDS, new Color(37, 99, 235)),
        BREAK("Διάλειμμα", BREAK_SECONDS, new Color(22, 163, 74));

        private final String displayName;
        private final int durationSeconds;
        private final Color accentColor;

        Mode(String displayName, int durationSeconds, Color accentColor) {
            this.displayName = displayName;
            this.durationSeconds = durationSeconds;
            this.accentColor = accentColor;
        }

        public String getDisplayName() {
            return displayName;
        }

        public int getDurationSeconds() {
            return durationSeconds;
        }

        public Color getAccentColor() {
            return accentColor;
        }

        public Mode opposite() {
            return (this == STUDY) ? BREAK : STUDY;
        }
    }

    private Mode currentMode;
    private int remainingSeconds;
    private final Timer swingTimer;

    private final JLabel modeBadge;
    private final JLabel timeLabel;
    private final JButton startButton;
    private final JButton pauseButton;
    private final JButton resetButton;
    private final JButton switchModeButton;

    public PomodoroPanel() {
        this.currentMode = Mode.STUDY;
        this.remainingSeconds = currentMode.getDurationSeconds();
        this.swingTimer = new Timer(1000, e -> tick(true));
        this.swingTimer.setInitialDelay(1000);

        setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        setOpaque(false);

        modeBadge = new JLabel();
        modeBadge.setFont(new Font("SansSerif", Font.BOLD, 12));
        modeBadge.setForeground(Color.WHITE);
        modeBadge.setOpaque(true);
        modeBadge.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        timeLabel = new JLabel();
        timeLabel.setFont(new Font("Monospaced", Font.BOLD, 22));
        timeLabel.setForeground(new Color(30, 41, 59));
        timeLabel.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

        startButton = createActionButton("Start", new Color(37, 99, 235), Color.WHITE);
        startButton.addActionListener(e -> start());

        pauseButton = createActionButton("Pause", new Color(245, 158, 11), Color.WHITE);
        pauseButton.addActionListener(e -> pause());

        resetButton = createActionButton("Reset", new Color(226, 232, 240), new Color(30, 41, 59));
        resetButton.addActionListener(e -> reset());

        switchModeButton = createActionButton("Διάλειμμα", new Color(241, 245, 249), new Color(51, 65, 85));
        switchModeButton.setToolTipText("Εναλλαγή μεταξύ 50' διαβάσματος και 10' διαλείμματος");
        switchModeButton.addActionListener(e -> switchMode());

        add(modeBadge);
        add(timeLabel);
        add(startButton);
        add(pauseButton);
        add(resetButton);
        add(switchModeButton);

        updateDisplay();
    }

    private JButton createActionButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        return button;
    }

    public void start() {
        if (!swingTimer.isRunning()) {
            if (remainingSeconds <= 0) {
                remainingSeconds = currentMode.getDurationSeconds();
            }
            swingTimer.start();
            updateDisplay();
        }
    }

    public void pause() {
        if (swingTimer.isRunning()) {
            swingTimer.stop();
            updateDisplay();
        }
    }

    public void reset() {
        swingTimer.stop();
        remainingSeconds = currentMode.getDurationSeconds();
        updateDisplay();
    }

    public void switchMode() {
        swingTimer.stop();
        currentMode = currentMode.opposite();
        remainingSeconds = currentMode.getDurationSeconds();
        updateDisplay();
    }

    public void stopTimer() {
        swingTimer.stop();
    }

    public Mode getCurrentMode() {
        return currentMode;
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    public boolean isRunning() {
        return swingTimer.isRunning();
    }

    public static String formatTime(int totalSeconds) {
        int safeSeconds = Math.max(0, totalSeconds);
        int minutes = safeSeconds / 60;
        int seconds = safeSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    void tick(boolean notifyUser) {
        if (remainingSeconds > 0) {
            remainingSeconds--;
        }

        if (remainingSeconds == 0) {
            swingTimer.stop();
            Mode finishedMode = currentMode;
            currentMode = currentMode.opposite();
            remainingSeconds = currentMode.getDurationSeconds();
            updateDisplay();

            if (notifyUser) {
                Toolkit.getDefaultToolkit().beep();
                String message = (finishedMode == Mode.STUDY)
                        ? "Ολοκληρώθηκαν τα 50 λεπτά διαβάσματος!\nΏρα για 10 λεπτά διάλειμμα."
                        : "Ολοκληρώθηκε το διάλειμμα των 10 λεπτών!\nΈτοιμος για το επόμενο 50λεπτο διάβασμα;";
                JOptionPane.showMessageDialog(
                        SwingUtilities.getWindowAncestor(this),
                        message,
                        "Pomodoro Timer",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
            return;
        }

        updateDisplay();
    }

    private void updateDisplay() {
        int minutesTotal = currentMode.getDurationSeconds() / 60;
        modeBadge.setText(currentMode.getDisplayName() + " (" + minutesTotal + "')");
        modeBadge.setBackground(currentMode.getAccentColor());
        timeLabel.setText(formatTime(remainingSeconds));

        boolean running = swingTimer.isRunning();
        startButton.setEnabled(!running);
        startButton.setBackground(running ? new Color(148, 163, 184) : new Color(37, 99, 235));
        pauseButton.setEnabled(running);
        pauseButton.setBackground(running ? new Color(245, 158, 11) : new Color(148, 163, 184));
        switchModeButton.setText(currentMode == Mode.STUDY ? "→ 10' Break" : "→ 50' Study");
    }
}
