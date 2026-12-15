# Study & Task Tracker (Java Swing)

Απλή, καθαρή desktop εφαρμογή σε **Core Java & Java Swing** (χωρίς εξωτερικές βιβλιοθήκες ή βάση δεδομένων) για φοιτητές που θέλουν να οργανώνουν τις εργασίες τους και το διάβασμά τους.

## Χαρακτηριστικά

- **Kanban 3 Στηλών:** `To Do`, `In Progress`, `Done` με ταξινόμηση κατά προθεσμία.
- **Διαχείριση Εργασιών:** Προσθήκη νέας εργασίας (Τίτλος, Μάθημα, Προθεσμία σε `ΗΗ/ΜΜ/ΕΕΕΕ` ή `ΕΕΕΕ-ΜΜ-ΗΗ`), μετακίνηση μεταξύ στηλών (`←`, `→`) και διαγραφή με επιβεβαίωση.
- **Επισήμανση Προθεσμιών:** Εμφάνιση ένδειξης για εργασίες που λήγουν **Σήμερα** ή έχουν **Λήξει** (εκπρόθεσμες), καθώς και μετρητή στο status bar.
- **Ενσωματωμένο Pomodoro Timer (50 / 10):** 50 λεπτά διάβασμα & 10 λεπτά διάλειμμα με κουμπιά **Start**, **Pause**, **Reset**, χειροκίνητη εναλλαγή φάσης και ηχητική/οπτική ειδοποίηση στη λήξη κάθε κύκλου.
- **Αυτόματη Αποθήκευση & Φόρτωση (CSV):** Ασφαλής αποθήκευση σε τοπικό αρχείο `tasks.csv` (UTF-8 με CSV escaping και υποστήριξη ελληνικών χαρακτήρων) σε κάθε αλλαγή και κατά το κλείσιμο, με αυτόματη φόρτωση στο άνοιγμα.

## Δομή Έργου

```text
Study_tracker/
├── src/
│   ├── model/
│   │   ├── TaskStatus.java      # Enum καταστάσεων (TODO, IN_PROGRESS, DONE)
│   │   ├── Task.java            # Μοντέλο εργασίας (id, title, course, deadline, status)
│   │   ├── TaskManager.java     # Λογική διαχείρισης εργασιών & ταξινόμησης
│   │   └── FileStorage.java     # Ασφαλής αποθήκευση/φόρτωση tasks.csv (UTF-8)
│   ├── ui/
│   │   ├── PomodoroPanel.java   # Pomodoro Timer 50'/10' (javax.swing.Timer)
│   │   ├── TaskColumnPanel.java # Επαναχρησιμοποιήσιμη στήλη Kanban με κάρτες
│   │   └── MainFrame.java       # Κεντρικό παράθυρο, φόρμα προσθήκης & auto-save
│   ├── Main.java                # Entry point της εφαρμογής
│   └── ModelTest.java           # Αυτοτελείς δοκιμές (model, CSV, dates, Pomodoro)
├── .gitignore
└── README.md
```

## Απαιτήσεις

- **Java JDK 11+** (δοκιμασμένο σε JDK 25)
- Καμία εξωτερική εξάρτηση (pure Core Java + Swing)

## Μεταγλώττιση & Εκτέλεση

### Windows (PowerShell / CMD)
```powershell
javac -encoding UTF-8 -d out src/model/*.java src/ui/*.java src/Main.java src/ModelTest.java

# Εκτέλεση της εφαρμογής
java -cp out Main

# Εκτέλεση όλων των δοκιμών
java -cp out ModelTest
```

### Linux / macOS (Bash)
```bash
javac -encoding UTF-8 -d out src/model/*.java src/ui/*.java src/Main.java src/ModelTest.java
java -cp out Main
```

## Τοπική Αποθήκευση (`tasks.csv`)

Το αρχείο `tasks.csv` δημιουργείται αυτόματα στον φάκελο εκτέλεσης της εφαρμογής με κεφαλίδα:
```csv
id,title,course,deadline,status
```
- Χρησιμοποιείται κωδικοποίηση **UTF-8** (με ασφαλή ανάγνωση ακόμα κι αν υπάρχει UTF-8 BOM).
- Το `tasks.csv` εξαιρείται από το Git (`.gitignore`) ώστε τα προσωπικά δεδομένα του χρήστη να παραμένουν τοπικά.
