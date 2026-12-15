import model.FileStorage;
import model.Task;
import model.TaskManager;
import model.TaskStatus;
import ui.MainFrame;
import ui.PomodoroPanel;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ModelTest {
    public static void main(String[] args) throws IOException {
        testTaskManagerAndCsvRoundTrip();
        testMissingFileAndBomAndMalformedLines();
        testOverdueLogic();
        testDeadlineParsing();
        testPomodoroLogic();

        System.out.println("All Study & Task Tracker tests passed!");
    }

    private static void testTaskManagerAndCsvRoundTrip() throws IOException {
        Path tempFile = Files.createTempFile("study-tracker-test-", ".csv");
        try {
            TaskManager manager = new TaskManager();

            Task t1 = manager.addTask(
                    "Άσκηση 1, Δέντρα Αναζήτησης",
                    "Δομές Δεδομένων",
                    LocalDate.now().plusDays(3)
            );
            Task t2 = manager.addTask(
                    "Project \"Study Tracker\" - Τελικό",
                    "Τεχνολογία Λογισμικού",
                    LocalDate.now().plusDays(1)
            );
            Task t3 = manager.addTask(
                    "Επανάληψη Συναρτήσεων",
                    "Μαθηματική Ανάλυση",
                    null
            );

            assertCondition(manager.size() == 3, "Should have 3 tasks");
            assertCondition(manager.moveTaskRight(t1.getId()), "t1 should move to IN_PROGRESS");
            assertCondition(t1.getStatus() == TaskStatus.IN_PROGRESS, "t1 status should be IN_PROGRESS");
            assertCondition(manager.moveTaskRight(t2.getId()), "t2 should move to IN_PROGRESS");
            assertCondition(manager.moveTaskRight(t2.getId()), "t2 should move to DONE");
            assertCondition(!manager.moveTaskRight(t2.getId()), "t2 cannot move past DONE");
            assertCondition(manager.moveTaskLeft(t2.getId()), "t2 should move back to IN_PROGRESS");
            assertCondition(t2.getStatus() == TaskStatus.IN_PROGRESS, "t2 status should be IN_PROGRESS");
            assertCondition(!manager.moveTaskLeft(t3.getId()), "t3 cannot move left of TODO");

            List<Task> inProgress = manager.getTasksByStatus(TaskStatus.IN_PROGRESS);
            assertCondition(inProgress.size() == 2, "Should have 2 tasks in IN_PROGRESS");
            assertCondition(inProgress.get(0).getId().equals(t2.getId()), "Sooner deadline should come first");

            FileStorage storage = new FileStorage(tempFile);
            storage.save(manager.getAllTasks());

            TaskManager reloaded = new TaskManager();
            reloaded.setTasks(storage.load());

            assertCondition(reloaded.size() == 3, "Reloaded manager should have 3 tasks");
            Task reloadedT1 = reloaded.findById(t1.getId());
            Task reloadedT2 = reloaded.findById(t2.getId());
            Task reloadedT3 = reloaded.findById(t3.getId());

            assertCondition(reloadedT1 != null && reloadedT1.getTitle().equals("Άσκηση 1, Δέντρα Αναζήτησης"),
                    "Greek characters and comma should survive CSV round-trip");
            assertCondition(reloadedT2 != null && reloadedT2.getTitle().equals("Project \"Study Tracker\" - Τελικό"),
                    "Quotes should survive CSV round-trip");
            assertCondition(reloadedT3 != null && reloadedT3.getDeadline() == null,
                    "Null deadline should survive CSV round-trip");

            assertCondition(reloaded.deleteTask(t3.getId()), "Should delete t3");
            assertCondition(reloaded.size() == 2, "Should have 2 tasks after deletion");
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static void testMissingFileAndBomAndMalformedLines() throws IOException {
        Path tempDir = Files.createTempDirectory("study-tracker-edge-");
        Path missingFile = tempDir.resolve("non-existent.csv");
        Path bomFile = tempDir.resolve("bom-tasks.csv");

        try {
            FileStorage missingStorage = new FileStorage(missingFile);
            assertCondition(missingStorage.load().isEmpty(), "Missing file should return empty task list");

            String csvWithBomAndBadRows = "\uFEFFid,title,course,deadline,status\n"
                    + "id-1,\"Εργασία, 1\",Αλγόριθμοι,2026-12-20,TODO\n"
                    + "broken-line-with-too-few-columns\n"
                    + "id-2,Κακή ημερομηνία,Δίκτυα,not-a-date,TODO\n"
                    + "id-3,Καλή εργασία,Λειτουργικά,,DONE\n";
            Files.writeString(bomFile, csvWithBomAndBadRows, StandardCharsets.UTF_8);

            FileStorage bomStorage = new FileStorage(bomFile);
            List<Task> loaded = bomStorage.load();
            assertCondition(loaded.size() == 2, "Should load 2 valid rows and skip 2 malformed rows");
            assertCondition(loaded.get(0).getTitle().equals("Εργασία, 1"), "BOM file first task should parse cleanly");
            assertCondition(loaded.get(1).getStatus() == TaskStatus.DONE, "Second valid task should be DONE");
        } finally {
            Files.deleteIfExists(bomFile);
            Files.deleteIfExists(missingFile);
            Files.deleteIfExists(tempDir);
        }
    }

    private static void testOverdueLogic() {
        Task pastTodo = new Task("Past TODO", "CS", LocalDate.now().minusDays(1));
        Task pastDone = new Task("id-done", "Past DONE", "CS", LocalDate.now().minusDays(2), TaskStatus.DONE);
        Task dueToday = new Task("Due Today", "CS", LocalDate.now());
        Task noDeadline = new Task("No Deadline", "CS", null);

        assertCondition(pastTodo.isOverdue(), "Past TODO should be overdue");
        assertCondition(!pastDone.isOverdue(), "Completed task should not be overdue");
        assertCondition(!dueToday.isOverdue(), "Task due today should not be overdue");
        assertCondition(!noDeadline.isOverdue(), "Task without deadline should not be overdue");
    }

    private static void testDeadlineParsing() {
        assertCondition(LocalDate.of(2026, 12, 25).equals(MainFrame.parseDeadline("25/12/2026")), "dd/MM/yyyy");
        assertCondition(LocalDate.of(2027, 1, 5).equals(MainFrame.parseDeadline("5/1/2027")), "d/M/yyyy");
        assertCondition(LocalDate.of(2026, 12, 25).equals(MainFrame.parseDeadline("2026-12-25")), "ISO yyyy-MM-dd");
        assertCondition(MainFrame.parseDeadline("   ") == null, "Blank deadline should be null");

        assertThrowsDateError("31/02/2026");
        assertThrowsDateError("99/99/2026");
        assertThrowsDateError("abc");
    }

    private static void testPomodoroLogic() {
        assertCondition("50:00".equals(PomodoroPanel.formatTime(PomodoroPanel.STUDY_SECONDS)), "50:00 format");
        assertCondition("10:00".equals(PomodoroPanel.formatTime(PomodoroPanel.BREAK_SECONDS)), "10:00 format");
        assertCondition("00:00".equals(PomodoroPanel.formatTime(-5)), "Negative clamp format");

        PomodoroPanel panel = new PomodoroPanel();
        assertCondition(panel.getCurrentMode() == PomodoroPanel.Mode.STUDY, "Starts in STUDY");
        assertCondition(panel.getRemainingSeconds() == PomodoroPanel.STUDY_SECONDS, "Starts at 50:00");

        panel.start();
        assertCondition(panel.isRunning(), "Timer should run after start()");
        panel.pause();
        assertCondition(!panel.isRunning(), "Timer should stop after pause()");

        panel.switchMode();
        assertCondition(panel.getCurrentMode() == PomodoroPanel.Mode.BREAK, "Switched to BREAK");
        assertCondition(panel.getRemainingSeconds() == PomodoroPanel.BREAK_SECONDS, "Reset to 10:00");

        panel.reset();
        assertCondition(!panel.isRunning(), "Stopped after reset()");
        panel.stopTimer();
    }

    private static void assertThrowsDateError(String input) {
        try {
            MainFrame.parseDeadline(input);
            throw new AssertionError("Expected DateTimeParseException for input: " + input);
        } catch (DateTimeParseException expected) {
            // expected
        }
    }

    private static void assertCondition(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Test failed: " + message);
        }
    }
}
