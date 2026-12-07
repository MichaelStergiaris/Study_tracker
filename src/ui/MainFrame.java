package ui;

import model.FileStorage;
import model.Task;
import model.TaskManager;
import model.TaskStatus;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final TaskManager taskManager;
    private final FileStorage fileStorage;
    private final Map<TaskStatus, TaskColumnPanel> columns;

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
        setMinimumSize(new Dimension(920, 600));
        setSize(1080, 680);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(new Color(235, 239, 245));
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        root.add(createHeaderPanel(), BorderLayout.NORTH);
        root.add(createBoardPanel(), BorderLayout.CENTER);

        setContentPane(root);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveTasksOnExit();
                dispose();
                System.exit(0);
            }
        });
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 220, 228)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JLabel titleLabel = new JLabel("Study & Task Tracker");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(new Color(30, 41, 59));

        JLabel subtitleLabel = new JLabel("Kanban 3 Στηλών • To Do / In Progress / Done");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(100, 116, 139));

        header.add(titleLabel, BorderLayout.WEST);
        header.add(subtitleLabel, BorderLayout.EAST);
        return header;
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

    private void handleMoveLeft(Task task) {
        if (taskManager.moveTaskLeft(task.getId())) {
            refreshBoard();
        }
    }

    private void handleMoveRight(Task task) {
        if (taskManager.moveTaskRight(task.getId())) {
            refreshBoard();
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

    private void saveTasksOnExit() {
        try {
            fileStorage.save(taskManager.getAllTasks());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Αδυναμία αποθήκευσης εργασιών:\n" + e.getMessage(),
                    "Σφάλμα αποθήκευσης",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
