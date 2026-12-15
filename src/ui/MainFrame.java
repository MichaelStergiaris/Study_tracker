package ui;

import model.FileStorage;
import model.Task;
import model.TaskManager;
import model.TaskStatus;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.EnumMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private static final DateTimeFormatter GR_DATE_FORMAT =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter ISO_DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-M-d").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private final TaskManager taskManager;
    private final FileStorage fileStorage;
    private final Map<TaskStatus, TaskColumnPanel> columns;

    private JTextField titleField;
    private JTextField courseField;
    private JTextField deadlineField;
    private JLabel statusLabel;
    private PomodoroPanel pomodoroPanel;

    public MainFrame() {
        this(new TaskManager(), new FileStorage());
    }

    public MainFrame(TaskManager taskManager, FileStorage fileStorage) {
        super("Study & Task Tracker");
        this.taskManager = taskManager;
        this.fileStorage = fileStorage;
        this.columns = new EnumMap<>(TaskStatus.class);

        loadTasksOnStartup();
        initUI();
        refreshBoard();
        updateStatusBar("Φορτώθηκαν από " + fileStorage.getFilePath().getFileName());
    }

    private void loadTasksOnStartup() {
        try {
            taskManager.setTasks(fileStorage.load());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Αδυναμία φόρτωσης εργασιών από το αρχείο:\n" + e.getMessage(),
                    "Σφάλμα φόρτωσης",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1020, 640));
        setSize(1160, 720);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(new Color(235, 239, 245));
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));

        JPanel topSection = new JPanel(new BorderLayout(0, 10));
        topSection.setOpaque(false);
        topSection.add(createHeaderPanel(), BorderLayout.NORTH);
        topSection.add(createAddTaskPanel(), BorderLayout.SOUTH);

        root.add(topSection, BorderLayout.NORTH);
        root.add(createBoardPanel(), BorderLayout.CENTER);
        root.add(createStatusBar(), BorderLayout.SOUTH);

        setContentPane(root);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (saveTasks(true)) {
                    if (pomodoroPanel != null) {
                        pomodoroPanel.stopTimer();
                    }
                    dispose();
                    System.exit(0);
                } else {
                    int choice = JOptionPane.showConfirmDialog(
                            MainFrame.this,
                            "Η αποθήκευση απέτυχε. Θέλεις να κλείσεις την εφαρμογή παρ' όλα αυτά;",
                            "Σφάλμα αποθήκευσης",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );
                    if (choice == JOptionPane.YES_OPTION) {
                        if (pomodoroPanel != null) {
                            pomodoroPanel.stopTimer();
                        }
                        dispose();
                        System.exit(0);
                    }
                }
            }
        });
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 220, 228)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JPanel titlesPanel = new JPanel();
        titlesPanel.setLayout(new BoxLayout(titlesPanel, BoxLayout.Y_AXIS));
        titlesPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Study & Task Tracker");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(new Color(30, 41, 59));

        JLabel subtitleLabel = new JLabel("Kanban 3 Στηλών • To Do / In Progress / Done");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(100, 116, 139));

        titlesPanel.add(titleLabel);
        titlesPanel.add(subtitleLabel);

        pomodoroPanel = new PomodoroPanel();

        header.add(titlesPanel, BorderLayout.WEST);
        header.add(pomodoroPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel createAddTaskPanel() {
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 220, 228)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        Font labelFont = new Font("SansSerif", Font.BOLD, 12);
        Font fieldFont = new Font("SansSerif", Font.PLAIN, 13);

        titleField = new JTextField(20);
        titleField.setFont(fieldFont);
        titleField.setToolTipText("Υποχρεωτικός τίτλος εργασίας");

        courseField = new JTextField(14);
        courseField.setFont(fieldFont);
        courseField.setToolTipText("Π.χ. Δομές Δεδομένων, Βάσεις Δεδομένων");

        deadlineField = new JTextField(10);
        deadlineField.setFont(fieldFont);
        deadlineField.setToolTipText("ΗΗ/ΜΜ/ΕΕΕΕ (π.χ. 25/12/2026) ή ΕΕΕΕ-ΜΜ-ΗΗ. Προαιρετικό.");

        JButton addButton = new JButton("+ Προσθήκη") {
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
        addButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        addButton.setBackground(new Color(37, 99, 235));
        addButton.setForeground(Color.WHITE);
        addButton.setOpaque(false);
        addButton.setContentAreaFilled(false);
        addButton.setBorderPainted(false);
        addButton.setFocusPainted(false);
        addButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addButton.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));

        ActionListener submitAction = e -> handleAddTask();
        addButton.addActionListener(submitAction);
        titleField.addActionListener(submitAction);
        courseField.addActionListener(submitAction);
        deadlineField.addActionListener(submitAction);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 6, 2, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel titleLbl = new JLabel("Τίτλος*:");
        titleLbl.setFont(labelFont);
        formCard.add(titleLbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formCard.add(titleField, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        JLabel courseLbl = new JLabel("Μάθημα:");
        courseLbl.setFont(labelFont);
        formCard.add(courseLbl, gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.65;
        formCard.add(courseField, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        JLabel deadlineLbl = new JLabel("Προθεσμία (ΗΗ/ΜΜ/ΕΕΕΕ):");
        deadlineLbl.setFont(labelFont);
        formCard.add(deadlineLbl, gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.35;
        formCard.add(deadlineField, gbc);

        gbc.gridx = 6;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        formCard.add(addButton, gbc);

        return formCard;
    }

    private JPanel createBoardPanel() {
        JPanel board = new JPanel(new GridLayout(1, 3, 12, 0));
        board.setOpaque(false);

        TaskColumnPanel todoColumn = new TaskColumnPanel(
                TaskStatus.TODO,
                new Color(59, 130, 246),
                this::handleMoveLeft,
                this::handleMoveRight,
                this::handleDelete
        );
        TaskColumnPanel inProgressColumn = new TaskColumnPanel(
                TaskStatus.IN_PROGRESS,
                new Color(245, 158, 11),
                this::handleMoveLeft,
                this::handleMoveRight,
                this::handleDelete
        );
        TaskColumnPanel doneColumn = new TaskColumnPanel(
                TaskStatus.DONE,
                new Color(34, 197, 94),
                this::handleMoveLeft,
                this::handleMoveRight,
                this::handleDelete
        );

        columns.put(TaskStatus.TODO, todoColumn);
        columns.put(TaskStatus.IN_PROGRESS, inProgressColumn);
        columns.put(TaskStatus.DONE, doneColumn);

        board.add(todoColumn);
        board.add(inProgressColumn);
        board.add(doneColumn);

        return board;
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 4));

        statusLabel = new JLabel();
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(100, 116, 139));
        bar.add(statusLabel, BorderLayout.WEST);

        JLabel hintLabel = new JLabel("Αυτόματη αποθήκευση ενεργή");
        hintLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        hintLabel.setForeground(new Color(120, 132, 150));
        bar.add(hintLabel, BorderLayout.EAST);

        return bar;
    }

    private void handleAddTask() {
        String title = titleField.getText().trim();
        String course = courseField.getText().trim();
        String deadlineText = deadlineField.getText().trim();

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ο τίτλος της εργασίας είναι υποχρεωτικός.",
                    "Ελλιπή στοιχεία",
                    JOptionPane.WARNING_MESSAGE
            );
            titleField.requestFocusInWindow();
            return;
        }

        LocalDate deadline;
        try {
            deadline = parseDeadline(deadlineText);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Μη έγκυρη ημερομηνία προθεσμίας.\n"
                            + "Χρησιμοποίησε μορφή ΗΗ/ΜΜ/ΕΕΕΕ (π.χ. 25/12/2026) ή ΕΕΕΕ-ΜΜ-ΗΗ,\n"
                            + "ή άφησε το πεδίο κενό αν δεν υπάρχει προθεσμία.",
                    "Μη έγκυρη προθεσμία",
                    JOptionPane.WARNING_MESSAGE
            );
            deadlineField.selectAll();
            deadlineField.requestFocusInWindow();
            return;
        }

        taskManager.addTask(title, course, deadline);
        titleField.setText("");
        courseField.setText("");
        deadlineField.setText("");
        titleField.requestFocusInWindow();

        refreshBoard();
        saveTasks(true);
    }

    public static LocalDate parseDeadline(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return null;
        }
        String trimmed = rawText.trim();
        try {
            return LocalDate.parse(trimmed, GR_DATE_FORMAT);
        } catch (DateTimeParseException ignored) {
            return LocalDate.parse(trimmed, ISO_DATE_FORMAT);
        }
    }

    private void handleMoveLeft(Task task) {
        if (taskManager.moveTaskLeft(task.getId())) {
            refreshBoard();
            saveTasks(true);
        }
    }

    private void handleMoveRight(Task task) {
        if (taskManager.moveTaskRight(task.getId())) {
            refreshBoard();
            saveTasks(true);
        }
    }

    private void handleDelete(Task task) {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Να διαγραφεί η εργασία \"" + task.getTitle() + "\";",
                "Επιβεβαίωση διαγραφής",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION && taskManager.deleteTask(task.getId())) {
            refreshBoard();
            saveTasks(true);
        }
    }

    public void refreshBoard() {
        for (TaskStatus status : TaskStatus.values()) {
            TaskColumnPanel column = columns.get(status);
            if (column != null) {
                column.setTasks(taskManager.getTasksByStatus(status));
            }
        }
    }

    private boolean saveTasks(boolean showErrorDialog) {
        try {
            fileStorage.save(taskManager.getAllTasks());
            updateStatusBar("Αποθηκεύτηκε στις " + LocalTime.now().format(TIME_FORMAT)
                    + " (" + fileStorage.getFilePath().getFileName() + ")");
            return true;
        } catch (IOException e) {
            updateStatusBar("Σφάλμα αποθήκευσης στο " + fileStorage.getFilePath().getFileName());
            if (showErrorDialog) {
                JOptionPane.showMessageDialog(
                        this,
                        "Αδυναμία αποθήκευσης εργασιών:\n" + e.getMessage(),
                        "Σφάλμα αποθήκευσης",
                        JOptionPane.ERROR_MESSAGE
                );
            }
            return false;
        }
    }

    private void updateStatusBar(String saveInfo) {
        if (statusLabel != null) {
            int count = taskManager.size();
            long overdueCount = taskManager.getAllTasks().stream().filter(Task::isOverdue).count();
            String tasksWord = (count == 1) ? "εργασία" : "εργασίες";
            String overduePart = "";
            if (overdueCount > 0) {
                String overdueWord = (overdueCount == 1) ? "εκπρόθεσμη" : "εκπρόθεσμες";
                overduePart = " (" + overdueCount + " " + overdueWord + ")";
            }
            statusLabel.setText("Σύνολο: " + count + " " + tasksWord + overduePart + " • " + saveInfo);
        }
    }
}
