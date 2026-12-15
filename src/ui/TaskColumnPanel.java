package ui;

import model.Task;
import model.TaskStatus;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;

public class TaskColumnPanel extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final TaskStatus status;
    private final JLabel headerLabel;
    private final JPanel cardsContainer;

    private final Consumer<Task> onMoveLeft;
    private final Consumer<Task> onMoveRight;
    private final Consumer<Task> onDelete;

    public TaskColumnPanel(
            TaskStatus status,
            Color accentColor,
            Consumer<Task> onMoveLeft,
            Consumer<Task> onMoveRight,
            Consumer<Task> onDelete
    ) {
        this.status = status;
        this.onMoveLeft = onMoveLeft;
        this.onMoveRight = onMoveRight;
        this.onDelete = onDelete;

        setLayout(new BorderLayout(0, 8));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        headerLabel = new JLabel(status.getDisplayName() + " (0)", SwingConstants.CENTER);
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setOpaque(true);
        headerLabel.setBackground(accentColor);
        headerLabel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add(headerLabel, BorderLayout.NORTH);

        cardsContainer = new ScrollableCardsPanel();
        cardsContainer.setLayout(new BoxLayout(cardsContainer, BoxLayout.Y_AXIS));
        cardsContainer.setBackground(new Color(245, 247, 250));

        JScrollPane scrollPane = new JScrollPane(cardsContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(new Color(245, 247, 250));
        add(scrollPane, BorderLayout.CENTER);
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setTasks(List<Task> tasks) {
        cardsContainer.removeAll();
        headerLabel.setText(status.getDisplayName() + " (" + tasks.size() + ")");

        if (tasks.isEmpty()) {
            JLabel emptyLabel = new JLabel("Δεν υπάρχουν εργασίες", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("SansSerif", Font.ITALIC, 13));
            emptyLabel.setForeground(new Color(140, 148, 160));
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            cardsContainer.add(Box.createVerticalStrut(20));
            cardsContainer.add(emptyLabel);
        } else {
            for (Task task : tasks) {
                cardsContainer.add(createTaskCard(task));
                cardsContainer.add(Box.createVerticalStrut(8));
            }
        }

        cardsContainer.revalidate();
        cardsContainer.repaint();
    }

    private JPanel createTaskCard(Task task) {
        boolean overdue = task.isOverdue();
        boolean dueToday = task.getDeadline() != null
                && task.getStatus() != TaskStatus.DONE
                && task.getDeadline().equals(LocalDate.now());

        Color borderColor = overdue
                ? new Color(220, 76, 70)
                : (dueToday ? new Color(217, 119, 6) : new Color(215, 220, 228));

        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(10, 12, 8, 12)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(task.getTitle());
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLabel.setForeground(new Color(33, 37, 41));
        titleLabel.setToolTipText(task.getTitle());
        infoPanel.add(titleLabel);

        if (!task.getCourse().isEmpty()) {
            JLabel courseLabel = new JLabel("Μάθημα: " + task.getCourse());
            courseLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
            courseLabel.setForeground(new Color(85, 95, 110));
            courseLabel.setToolTipText(task.getCourse());
            infoPanel.add(Box.createVerticalStrut(3));
            infoPanel.add(courseLabel);
        }

        String deadlineText = (task.getDeadline() == null)
                ? "Χωρίς προθεσμία"
                : "Προθεσμία: " + task.getDeadline().format(DATE_FORMAT);
        if (overdue) {
            deadlineText += " (Έληξε)";
        } else if (dueToday) {
            deadlineText += " (Σήμερα)";
        }

        Color deadlineColor = overdue
                ? new Color(200, 45, 45)
                : (dueToday ? new Color(180, 83, 9) : new Color(108, 117, 125));

        JLabel deadlineLabel = new JLabel(deadlineText);
        deadlineLabel.setFont(new Font("SansSerif", (overdue || dueToday) ? Font.BOLD : Font.PLAIN, 12));
        deadlineLabel.setForeground(deadlineColor);
        infoPanel.add(Box.createVerticalStrut(3));
        infoPanel.add(deadlineLabel);

        card.add(infoPanel, BorderLayout.CENTER);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actionsPanel.setBackground(Color.WHITE);

        JButton leftBtn = new JButton("←");
        leftBtn.setToolTipText("Μετακίνηση αριστερά");
        leftBtn.setEnabled(status.canMoveLeft());
        leftBtn.setFocusable(false);
        leftBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        leftBtn.addActionListener(e -> onMoveLeft.accept(task));

        JButton rightBtn = new JButton("→");
        rightBtn.setToolTipText("Μετακίνηση δεξιά");
        rightBtn.setEnabled(status.canMoveRight());
        rightBtn.setFocusable(false);
        rightBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        rightBtn.addActionListener(e -> onMoveRight.accept(task));

        JButton deleteBtn = new JButton("Διαγραφή");
        deleteBtn.setToolTipText("Διαγραφή εργασίας");
        deleteBtn.setForeground(new Color(190, 40, 40));
        deleteBtn.setFocusable(false);
        deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteBtn.addActionListener(e -> onDelete.accept(task));

        actionsPanel.add(leftBtn);
        actionsPanel.add(rightBtn);
        actionsPanel.add(deleteBtn);

        card.add(actionsPanel, BorderLayout.SOUTH);
        Dimension preferred = card.getPreferredSize();
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
        return card;
    }

    private static class ScrollableCardsPanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
