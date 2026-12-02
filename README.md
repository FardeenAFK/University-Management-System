# University Management System

**Students, courses, enrollment, marks, GPA and reports in one desktop app.**

A university office runs on records. This app keeps them in one place: register undergraduate and postgraduate students, create courses with a fixed number of seats, enroll students, record marks, and get grades, GPA, fees and printable reports straight away. Every rule (full courses, credit limits, marks 0 to 100, duplicate enrollments) is checked for you. Data is saved automatically as plain text files. It runs on Windows and macOS.

![Overview](docs/screenshots/01-overview.png)

## Watch it in under a minute

Press play (turn the sound on):

https://github.com/user-attachments/assets/3b05421d-8150-43c5-86f5-c1b53c26f17f

## Download

Go to **[Releases](../../releases/latest)** and pick your computer. Java is already inside these downloads, so there is nothing else to install.

| Computer | Download | Then |
|---|---|---|
| **Windows** | `UMS-Windows.zip` | Unzip it, open the `UMS` folder, double-click **UMS.exe** |
| **Mac** | `UMS-macOS.zip` | Unzip it, right-click **UMS.app** › **Open** (first time only) |
| Any computer with Java 17+ | `UMS.jar` | `java -jar UMS.jar` |

> **Windows says "Windows protected your PC"?** Click **More info**, then **Run anyway**. The app isn't signed by Microsoft (that costs money); it's safe to run.

## Show the demo

The app can run a whole semester by itself: it types into the forms, highlights each button before pressing it, and explains every step in a caption bar. It uses its own sample data, so your real data is never touched.

- In the app: click **▶ Play demo** at the top right. Use **Pause**, **Next** or **Stop demo** at any time.
- Windows download: double-click **Play-Demo.bat**. Mac download: double-click **Play Demo.command**.
- From the jar: `java -jar UMS.jar --demo`

New here with no data yet? The Overview page offers **Load sample university** (8 students, 7 courses) so you can try everything at once.

## How to use it

1. **Students.** Pick Undergraduate or Postgraduate, fill in the name, email and program, and click **Register**. The next free ID is suggested. Click any row to edit or remove that student. Filter by program or search by name, ID or email.
2. **Courses.** Enter the code, title, credit hours, seats and department, then **Create course**.
3. **Enrollment.** Choose a student and a course and click **Enroll**. Credits used and the semester fee update straight away. Full courses, duplicate enrollments and going over the credit limit are refused with a clear message.
4. **Results.** Choose a course, select a student, type the marks and press **Save marks** (or Enter). The grade and the student's GPA are worked out for you.
5. **Reports.** A student's transcript, a course's class report, or the whole university summary. **Export to text file** saves it.

Find any student from anywhere: type the ID in the search box at the top and press Enter (⌘F / Ctrl+F).

| Rule | Undergraduate | Postgraduate |
|---|---|---|
| Fee | BDT 5,000 per credit | BDT 8,000 per credit + 10,000 thesis fee |
| Pass mark | 40 | 50 |
| Credit limit per semester | 18 | 12 |

Grades: A 80+, A- 75, B+ 70, B 65, B- 60, C+ 55, C 50, C- 45, D 40, F below the pass mark. GPA is weighted by credit hours.

## Screenshots

| Students | Enrollment |
|---|---|
| ![Students](docs/screenshots/02-students.png) | ![Enrollment](docs/screenshots/04-enrollment.png) |
| **Results** | **Reports** |
| ![Results](docs/screenshots/05-results.png) | ![Reports](docs/screenshots/06-reports.png) |

## Where the data is kept

In a folder called `UniversityManagementSystem-Data` in your home folder, as three plain text files, one record per line:

```
students.txt     UG|S001|Ayesha Rahman|ayesha.rahman@uni.edu.bd|BSc Computer Science|
courses.txt      CSC1101|Programming Fundamentals|3|40|Computer Science
enrollments.txt  S001|CSC1101|86.00          (-1 = not marked yet)
```

Every change is saved on a background thread, so the window never freezes. To use another folder: `java -Dums.data=/path/to/folder -jar UMS.jar`.

## How it's built

Java 17, Swing for the window, no outside libraries. Built for **BIC1224 Object-Oriented Programming**.

![Class diagram](docs/diagram/class-diagram.png)

| OOP idea | Where |
|---|---|
| **Classes and objects, constructors** | `Person`, `Student`, `Course`, `Department`, `Enrollment`, `UniversityManager`, `FileManager` |
| **Encapsulation** | Every field is private. Marks change only through `Enrollment.setMarks()`, which rejects anything outside 0 to 100 |
| **Inheritance** | `Person` → `Student` → `UndergraduateStudent` / `PostgraduateStudent`; 7 exceptions extend `UmsException` |
| **Abstraction and interfaces** | `Person` and `Student` are abstract; `Reportable` is implemented by `Student` and `Course` |
| **Polymorphism** | `calculateFee()`, `getPassMark()`, `getCreditLimit()` are overridden; one `Student` variable gives the right answer for each kind |
| **Collections** | `HashMap<String, Student>`, `HashMap<String, Course>`, `ArrayList<Enrollment>`, `ArrayList<Department>` |
| **Exception handling** | `StudentNotFoundException`, `CourseNotFoundException`, `CourseFullException`, `DuplicateEnrollmentException`, `InvalidMarksException`, `CreditLimitExceededException`, `InvalidInputException` |
| **File I/O (text files)** | `FileManager` reads and writes the three `.txt` files; broken lines are skipped, not fatal |
| **Bonus: GUI, multithreading** | Swing window; saving runs on a background `ExecutorService` thread |

```
src/ums/
  Main.java          starts the window, the demo (--demo) or the text menu (--console)
  model/             Person, Student, UndergraduateStudent, PostgraduateStudent, Course, Department, Enrollment, Reportable
  exception/         UmsException and its 7 custom exceptions
  service/           UniversityManager (all rules), FileManager (text files), SampleData
  gui/               UmsApp (window, pages, guided demo), Ui (Apple-style components)
test/ums/            UmsTests (25 logic tests), gui/GuiCheck (17 button-by-button checks)
```

## Build it yourself

Needs a JDK 17 or newer.

```bash
./build.sh            # Mac / Linux: compile, run the 25 tests, make UMS.jar
java -jar UMS.jar
```

On Windows: `build.bat`, then `run.bat`. Text menu instead of the window: `java -jar UMS.jar --console`.

**Test results:** [25 logic tests](docs/output/test-results.txt) and [17 GUI checks](docs/output/gui-test-results.txt), all passing. Run the GUI checks with `java -cp out ums.gui.GuiCheck`.

**GitHub Codespaces:** open the repository in a Codespace; it builds automatically. Open the forwarded port **6080** (password `vscode`) to see a desktop, then run `java -jar UMS.jar` in the terminal to open the window there, or `java -jar UMS.jar --console` for the text menu.

## Team

| Member | ID | Part |
|---|---|---|
| Km TARIFUL ISLAM SHOCCHO | 1702500411 | Model layer: Person and Student hierarchy, Reportable, fee polymorphism, class diagram |
| MD Zahirul Islam | 1702600421 | Academic logic: Course, Department, Enrollment, UniversityManager, GPA, custom exceptions |
| Md Fardeen Islam | 1702600414 | Interface and storage: Swing GUI, guided demo, FileManager (text files, background saving), tests |

Course lecturer: Prof. Dr. Syed Akhter Hossain.
