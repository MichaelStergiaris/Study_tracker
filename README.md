# Study & Task Tracker (Java Swing)

Desktop εφαρμογή σε Core Java & Java Swing για διαχείριση φοιτητικών εργασιών (Kanban 3 στηλών) με ενσωματωμένο Pomodoro Timer (50/10) και αποθήκευση σε τοπικό αρχείο CSV.

## Δομή Έργου

### Βήμα 1 – Model & Storage
- `src/model/TaskStatus.java` – Καταστάσεις εργασιών (`TODO`, `IN_PROGRESS`, `DONE`)
- `src/model/Task.java` – Μοντέλο εργασίας (id, τίτλος, μάθημα, προθεσμία, κατάσταση)
- `src/model/TaskManager.java` – Διαχείριση λίστας εργασιών (προσθήκη, διαγραφή, μετακίνηση, φιλτράρισμα/ταξινόμηση)
- `src/model/FileStorage.java` – Αποθήκευση και φόρτωση σε `tasks.csv` (UTF-8 με CSV escaping)
- `src/ModelTest.java` – Δοκιμή λειτουργίας του model και της αποθήκευσης

### Βήμα 2 – Βασικό Παράθυρο & 3 Στήλες Kanban (Swing)
- `src/ui/TaskColumnPanel.java` – Επαναχρησιμοποιήσιμη στήλη Kanban με κάρτες εργασιών και κουμπιά μετακίνησης (`←`, `→`) & διαγραφής
- `src/ui/MainFrame.java` – Κεντρικό παράθυρο (`JFrame`) με τις 3 στήλες, φόρτωση στο άνοιγμα και αποθήκευση στο κλείσιμο
- `src/Main.java` – Entry point της εφαρμογής (`SwingUtilities.invokeLater`)

### Βήμα 3 – Προσθήκη Εργασίας, Validation & Auto-Save
- Φόρμα προσθήκης νέας εργασίας (Τίτλος, Μάθημα, Προθεσμία σε `ΗΗ/ΜΜ/ΕΕΕΕ` ή `ΕΕΕΕ-ΜΜ-ΗΗ`, υποστήριξη Enter για γρήγορη καταχώριση)
- Έλεγχος εγκυρότητας κενού τίτλου και μη έγκυρων ημερομηνιών (με strict ημερολογιακό έλεγχο)
- Αυτόματη αποθήκευση σε `tasks.csv` σε κάθε αλλαγή και κατά το κλείσιμο της εφαρμογής + status bar

### Βήμα 4 – Pomodoro Timer (50/10)
- `src/ui/PomodoroPanel.java` – Ενσωματωμένο Pomodoro Timer με `javax.swing.Timer` (50 λεπτά διάβασμα / 10 λεπτά διάλειμμα), κουμπιά **Start**, **Pause**, **Reset**, χειροκίνητη εναλλαγή Study/Break και ηχητική + οπτική ειδοποίηση στη λήξη κάθε κύκλου

## Μεταγλώττιση & Εκτέλεση

```bash
javac -encoding UTF-8 -d out src/model/*.java src/ui/*.java src/Main.java src/ModelTest.java

# Εκτέλεση της εφαρμογής Swing
java -cp out Main

# Εκτέλεση δοκιμών του Model & Storage
java -cp out ModelTest
```
