# Study & Task Tracker (Java Swing)

Desktop εφαρμογή σε Core Java & Java Swing για διαχείριση φοιτητικών εργασιών (Kanban 3 στηλών) με ενσωματωμένο Pomodoro Timer (50/10) και αποθήκευση σε τοπικό αρχείο CSV.

## Δομή Έργου (Βήμα 1 - Model & Storage)

- `src/model/TaskStatus.java` – Καταστάσεις εργασιών (`TODO`, `IN_PROGRESS`, `DONE`)
- `src/model/Task.java` – Μοντέλο εργασίας (id, τίτλος, μάθημα, προθεσμία, κατάσταση)
- `src/model/TaskManager.java` – Διαχείριση λίστας εργασιών (προσθήκη, διαγραφή, μετακίνηση, φιλτράρισμα/ταξινόμηση)
- `src/model/FileStorage.java` – Αποθήκευση και φόρτωση σε `tasks.csv` (UTF-8 με CSV escaping)
- `src/ModelTest.java` – Δοκιμή λειτουργίας του model και της αποθήκευσης

## Μεταγλώττιση & Εκτέλεση Δοκιμής

```bash
javac -encoding UTF-8 -d out src/model/*.java src/ModelTest.java
java -cp out ModelTest
```
