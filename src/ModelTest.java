import model.FileStorage;
import model.Task;
import model.TaskManager;
import model.TaskStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class ModelTest {
    public static void main(String[] args) throws IOException {
        Path tempFile = Files.createTempFile("study-tracker-test-", ".csv");
        try {
            TaskManager manager = new TaskManager();

            Task t1 = manager.addTask(
                    "Άσκηση 1, Δέντρα Αναζήτησης",
                    "Δομές Δεδομένων",
                    LocalDate.now().plusDays(3)
            );
            Task t2 = manager.addTask(
                    "Project \"Study Tracker\" - Βήμα 1",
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

            // Check sorting by deadline in IN_PROGRESS (t2 is due sooner than t1)
            List<Task> inProgress = manager.getTasksByStatus(TaskStatus.IN_PROGRESS);
            assertCondition(inProgress.size() == 2, "Should have 2 tasks in IN_PROGRESS");
            assertCondition(inProgress.get(0).getId().equals(t2.getId()), "Sooner deadline should come first");

            // Save to CSV and reload into a fresh TaskManager
            FileStorage storage = new FileStorage(tempFile);
            storage.save(manager.getAllTasks());

            TaskManager reloadedManager = new TaskManager();
            reloadedManager.setTasks(storage.load());

            assertCondition(reloadedManager.size() == 3, "Reloaded manager should have 3 tasks");
            Task reloadedT1 = reloadedManager.findById(t1.getId());
            Task reloadedT2 = reloadedManager.findById(t2.getId());
            Task reloadedT3 = reloadedManager.findById(t3.getId());

            assertCondition(reloadedT1 != null && reloadedT1.getTitle().equals("Άσκηση 1, Δέντρα Αναζήτησης"),
                    "Greek characters and comma should survive CSV round-trip");
            assertCondition(reloadedT2 != null && reloadedT2.getTitle().equals("Project \"Study Tracker\" - Βήμα 1"),
                    "Quotes should survive CSV round-trip");
            assertCondition(reloadedT3 != null && reloadedT3.getDeadline() == null,
                    "Null deadline should survive CSV round-trip");

            // Test deletion
            assertCondition(reloadedManager.deleteTask(t3.getId()), "Should delete t3");
            assertCondition(reloadedManager.size() == 2, "Should have 2 tasks after deletion");

            System.out.println("All Step 1 model & storage tests passed!");
            for (Task task : reloadedManager.getAllTasks()) {
                System.out.println(" - " + task);
            }
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    private static void assertCondition(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Test failed: " + message);
        }
    }
}
