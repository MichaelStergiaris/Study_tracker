package model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class FileStorage {
    private static final String CSV_HEADER = "id,title,course,deadline,status";

    private final Path filePath;

    public FileStorage() {
        this(Paths.get("tasks.csv"));
    }

    public FileStorage(String filePath) {
        this(Paths.get(filePath));
    }

    public FileStorage(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException("File path cannot be null.");
        }
        this.filePath = filePath;
    }

    public Path getFilePath() {
        return filePath;
    }

    public void save(List<Task> tasks) throws IOException {
        Path parent = filePath.toAbsolutePath().getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }

        List<Task> safeTasks = (tasks == null) ? List.of() : tasks;
        Path tempFile = Files.createTempFile(parent, "tasks-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                writer.write(CSV_HEADER);
                writer.newLine();

                for (Task task : safeTasks) {
                    String deadlineText = (task.getDeadline() == null) ? "" : task.getDeadline().toString();
                    String line = String.join(",",
                            escapeCsv(task.getId()),
                            escapeCsv(task.getTitle()),
                            escapeCsv(task.getCourse()),
                            escapeCsv(deadlineText),
                            escapeCsv(task.getStatus().name())
                    );
                    writer.write(line);
                    writer.newLine();
                }
            }
            Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Files.deleteIfExists(tempFile);
            throw e;
        }
    }

    public List<Task> load() throws IOException {
        List<Task> tasks = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return tasks;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    if (!line.isEmpty() && line.charAt(0) == '\uFEFF') {
                        line = line.substring(1);
                    }
                    if (line.trim().equalsIgnoreCase(CSV_HEADER)) {
                        continue;
                    }
                }
                if (line.trim().isEmpty()) {
                    continue;
                }

                List<String> fields = parseCsvLine(line);
                if (fields.size() != 5) {
                    System.err.println("Skipping malformed CSV line: " + line);
                    continue;
                }

                try {
                    String id = fields.get(0);
                    String title = fields.get(1);
                    String course = fields.get(2);
                    LocalDate deadline = fields.get(3).isEmpty() ? null : LocalDate.parse(fields.get(3));
                    TaskStatus status = TaskStatus.valueOf(fields.get(4));

                    tasks.add(new Task(id, title, course, deadline, status));
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    System.err.println("Skipping invalid task entry: " + line + " (" + e.getMessage() + ")");
                }
            }
        }

        return tasks;
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replace("\r", " ").replace("\n", " ");
        boolean needsQuotes = sanitized.contains(",") || sanitized.contains("\"");
        if (!needsQuotes) {
            return sanitized;
        }
        return "\"" + sanitized.replace("\"", "\"\"") + "\"";
    }

    private List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }
        fields.add(current.toString());
        return fields;
    }
}
