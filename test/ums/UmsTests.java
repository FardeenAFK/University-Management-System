/*
 * University Management System
 * BIC1224 Object-Oriented Programming - Java Team Project
 * Course Lecturer: Prof. Dr. Syed Akhter Hossain
 *
 * Team:
 *   Md Fardeen Islam - 1702600414
 *   MD Zahirul Islam - 1702600421
 *   Km TARIFUL ISLAM SHOCCHO - 1702500411
 *
 * Written by: Md Fardeen Islam (1702600414) - test cases
 */
package ums;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ums.exception.CourseFullException;
import ums.exception.CreditLimitExceededException;
import ums.exception.DuplicateEnrollmentException;
import ums.exception.InvalidInputException;
import ums.exception.InvalidMarksException;
import ums.exception.StudentNotFoundException;
import ums.model.Enrollment;
import ums.model.PostgraduateStudent;
import ums.model.Reportable;
import ums.model.Student;
import ums.model.UndergraduateStudent;
import ums.service.FileManager;
import ums.service.SampleData;
import ums.service.UniversityManager;

/** Plain-Java test runner (no libraries needed): java -cp out ums.UmsTests */
public final class UmsTests {
    private static int passed, failed;
    private static final List<String> lines = new ArrayList<>();

    private UmsTests() { }

    interface Body { void run() throws Exception; }

    static void test(String id, String name, Body b) {
        try {
            b.run();
            passed++;
            lines.add(String.format("PASS  %-5s %s", id, name));
        } catch (Throwable t) {
            failed++;
            lines.add(String.format("FAIL  %-5s %s  ->  %s", id, name, t));
        }
    }

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    static <T extends Throwable> T expect(Class<T> type, Body b) throws Exception {
        try {
            b.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) return type.cast(t);
            throw new AssertionError("expected " + type.getSimpleName() + " but got " + t);
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }

    static UniversityManager fresh() throws Exception {
        UniversityManager m = new UniversityManager();
        m.addCourse("CSC1101", "Programming Fundamentals", 3, 40, "Computer Science");
        m.addCourse("ENG1001", "Academic English", 2, 1, "Languages");
        m.registerStudent("UG", "S001", "Ayesha Rahman", "ayesha@uni.edu.bd", "BSc Computer Science", "");
        m.registerStudent("PG", "S002", "Rafi Hasan", "rafi@uni.edu.bd", "MSc Computer Science", "Bangla speech");
        return m;
    }

    public static void main(String[] args) throws Exception {
        test("TC01", "Register a student: they appear in the list", () -> {
            UniversityManager m = fresh();
            check(m.getStudents().size() == 2, "2 students");
            check(m.findStudent("s001").getName().equals("Ayesha Rahman"), "lookup is case-insensitive");
        });
        test("TC02", "Enroll in a full course -> CourseFullException", () -> {
            UniversityManager m = fresh();
            m.enroll("S001", "ENG1001");
            expect(CourseFullException.class, () -> m.enroll("S002", "ENG1001"));
            check(m.findCourse("ENG1001").getEnrolledCount() == 1, "still 1 seat taken");
        });
        test("TC03", "Marks of 120 -> InvalidMarksException, not stored", () -> {
            UniversityManager m = fresh();
            m.enroll("S001", "CSC1101");
            expect(InvalidMarksException.class, () -> m.recordMarks("S001", "CSC1101", 120));
            expect(InvalidMarksException.class, () -> m.recordMarks("S001", "CSC1101", -5));
            check(!m.findEnrollment(m.findStudent("S001"), m.findCourse("CSC1101")).hasMarks(), "no marks stored");
        });
        test("TC04", "Same course twice -> DuplicateEnrollmentException", () -> {
            UniversityManager m = fresh();
            m.enroll("S001", "CSC1101");
            expect(DuplicateEnrollmentException.class, () -> m.enroll("S001", "CSC1101"));
            check(m.getEnrollments().size() == 1, "one enrollment");
        });
        test("TC05", "Unknown ID -> StudentNotFoundException", () -> {
            UniversityManager m = fresh();
            StudentNotFoundException e = expect(StudentNotFoundException.class, () -> m.findStudent("S999"));
            check(e.getMessage().contains("S999"), "message names the ID");
        });
        test("TC06", "Save, restart, load: every record comes back", () -> {
            Path dir = Files.createTempDirectory("ums-test");
            UniversityManager m = new UniversityManager();
            SampleData.load(m);
            new FileManager(dir).save(m);
            UniversityManager back = new UniversityManager();
            int bad = new FileManager(dir).load(back);
            check(bad == 0, "no bad lines");
            check(back.getStudents().size() == m.getStudents().size(), "students");
            check(back.getCourses().size() == m.getCourses().size(), "courses");
            check(back.getEnrollments().size() == m.getEnrollments().size(), "enrollments");
            for (Student s : m.getStudents()) {
                Student b = back.findStudent(s.getId());
                check(b.getClass() == s.getClass(), "same subclass for " + s.getId());
                check(Math.abs(b.calculateGPA() - s.calculateGPA()) < 1e-9, "same GPA for " + s.getId());
            }
            check(((PostgraduateStudent) back.findStudent("S002")).getThesisTitle().equals("Deep learning for Bangla speech"), "thesis kept");
            check(Files.readAllLines(dir.resolve("students.txt")).get(1).startsWith("UG|S001|"), "plain text format");
        });
        test("TC07", "Polymorphism: UG fee 15 credits x 5,000 = 75,000", () -> {
            UniversityManager m = new UniversityManager();
            for (int i = 1; i <= 5; i++) m.addCourse("C" + i, "Course " + i, 3, 10, "Dept");
            m.registerStudent("UG", "S1", "A", "a@b.co", "P", "");
            for (int i = 1; i <= 5; i++) m.enroll("S1", "C" + i);
            check(m.findStudent("S1").calculateFee() == 75000, "75,000");
        });
        test("TC08", "Polymorphism: PG fee 9 credits x 8,000 + 10,000 = 82,000", () -> {
            UniversityManager m = new UniversityManager();
            for (int i = 1; i <= 3; i++) m.addCourse("C" + i, "Course " + i, 3, 10, "Dept");
            m.registerStudent("PG", "S2", "B", "b@b.co", "P", "T");
            for (int i = 1; i <= 3; i++) m.enroll("S2", "C" + i);
            Student s = m.findStudent("S2");          // variable type is Student, PG version runs
            check(s.calculateFee() == 82000, "82,000 but was " + s.calculateFee());
        });
        test("TC09", "Credit limit: UG 18 -> CreditLimitExceededException", () -> {
            UniversityManager m = new UniversityManager();
            for (int i = 1; i <= 7; i++) m.addCourse("C" + i, "Course " + i, 3, 10, "Dept");
            m.registerStudent("UG", "S1", "A", "a@b.co", "P", "");
            for (int i = 1; i <= 6; i++) m.enroll("S1", "C" + i);
            expect(CreditLimitExceededException.class, () -> m.enroll("S1", "C7"));
        });
        test("TC10", "Credit limit: PG 12", () -> {
            UniversityManager m = new UniversityManager();
            for (int i = 1; i <= 5; i++) m.addCourse("C" + i, "Course " + i, 3, 10, "Dept");
            m.registerStudent("PG", "S2", "B", "b@b.co", "P", "");
            for (int i = 1; i <= 4; i++) m.enroll("S2", "C" + i);
            expect(CreditLimitExceededException.class, () -> m.enroll("S2", "C5"));
        });
        test("TC11", "Grades: 80 -> A, 64 -> B-, 39 -> F (UG)", () -> {
            UniversityManager m = fresh();
            m.enroll("S001", "CSC1101");
            double[] in = {80, 64, 45, 40, 39};
            String[] out = {"A", "B-", "C-", "D", "F"};
            for (int i = 0; i < in.length; i++) {
                m.recordMarks("S001", "CSC1101", in[i]);
                String g = m.findEnrollment(m.findStudent("S001"), m.findCourse("CSC1101")).getGrade();
                check(g.equals(out[i]), in[i] + " should be " + out[i] + " but was " + g);
            }
        });
        test("TC12", "Pass mark is polymorphic: 45 passes for UG, fails for PG", () -> {
            UniversityManager m = fresh();
            m.enroll("S001", "CSC1101");
            m.enroll("S002", "CSC1101");
            m.recordMarks("S001", "CSC1101", 45);
            m.recordMarks("S002", "CSC1101", 45);
            check(m.findEnrollment(m.findStudent("S001"), m.findCourse("CSC1101")).isPassed(), "UG passes");
            check(!m.findEnrollment(m.findStudent("S002"), m.findCourse("CSC1101")).isPassed(), "PG fails");
        });
        test("TC13", "GPA is credit-weighted", () -> {
            UniversityManager m = new UniversityManager();
            m.addCourse("A3", "Three credits", 3, 10, "D");
            m.addCourse("B1", "One credit", 1, 10, "D");
            m.registerStudent("UG", "S1", "A", "a@b.co", "P", "");
            m.enroll("S1", "A3");
            m.enroll("S1", "B1");
            m.recordMarks("S1", "A3", 85);    // A  4.00 x 3
            m.recordMarks("S1", "B1", 50);    // C  2.00 x 1
            double gpa = m.calculateGPA("S1");
            check(Math.abs(gpa - 3.5) < 1e-9, "(12 + 2) / 4 = 3.50 but was " + gpa);
        });
        test("TC14", "Validation: empty name, bad email, taken ID", () -> {
            UniversityManager m = fresh();
            expect(InvalidInputException.class, () -> m.registerStudent("UG", "S010", "  ", "x@y.co", "P", ""));
            expect(InvalidInputException.class, () -> m.registerStudent("UG", "S010", "Name", "x@", "P", ""));
            expect(InvalidInputException.class, () -> m.registerStudent("UG", "S001", "Name", "x@y.co", "P", ""));
            check(m.getStudents().size() == 2, "nothing added");
        });
        test("TC15", "Marks that aren't a number -> InvalidMarksException", () -> {
            expect(InvalidMarksException.class, () -> UniversityManager.parseMarks("eighty"));
            expect(InvalidMarksException.class, () -> UniversityManager.parseMarks(""));
            check(UniversityManager.parseMarks(" 72.5 ") == 72.5, "72.5 parses");
        });
        test("TC16", "Update student details", () -> {
            UniversityManager m = fresh();
            m.updateStudent("S002", "Rafi Hasan Khan", "rafi.k@uni.edu.bd", "MSc Data Science", "New thesis");
            PostgraduateStudent s = (PostgraduateStudent) m.findStudent("S002");
            check(s.getName().equals("Rafi Hasan Khan") && s.getProgram().equals("MSc Data Science") && s.getThesisTitle().equals("New thesis"), "all fields");
        });
        test("TC17", "View students by program", () -> {
            UniversityManager m = new UniversityManager();
            SampleData.load(m);
            check(m.getStudentsByProgram("BSc Computer Science").size() == 2, "2 in BSc CS");
            check(m.getStudentsByProgram("bba").size() == 2, "case-insensitive");
        });
        test("TC18", "Drop a course frees the seat and the credits", () -> {
            UniversityManager m = fresh();
            m.enroll("S001", "ENG1001");
            m.drop("S001", "ENG1001");
            check(!m.findCourse("ENG1001").isFull(), "seat free");
            check(m.findStudent("S001").getEnrolledCredits() == 0, "credits back to 0");
            m.enroll("S002", "ENG1001");
        });
        test("TC19", "Remove student removes their enrollments", () -> {
            UniversityManager m = fresh();
            m.enroll("S001", "CSC1101");
            m.removeStudent("S001");
            check(m.getEnrollments().isEmpty(), "no enrollments left");
            check(m.findCourse("CSC1101").getEnrolledCount() == 0, "course seat freed");
        });
        test("TC20", "Can't lower capacity below students enrolled", () -> {
            UniversityManager m = fresh();
            m.enroll("S001", "CSC1101");
            m.enroll("S002", "CSC1101");
            expect(InvalidInputException.class, () -> m.updateCourse("CSC1101", "Programming Fundamentals", 3, 1, "Computer Science"));
        });
        test("TC21", "Reportable interface: students and courses print reports", () -> {
            UniversityManager m = new UniversityManager();
            SampleData.load(m);
            List<Reportable> all = new ArrayList<>(m.getStudents());
            all.addAll(m.getCourses());
            for (Reportable r : all) check(r.generateReport().length() > 100, "report text");
            check(m.findStudent("S002").generateReport().contains("Thesis"), "PG report adds thesis line");
        });
        test("TC22", "Broken lines in a file are skipped, not fatal", () -> {
            Path dir = Files.createTempDirectory("ums-bad");
            Files.writeString(dir.resolve("students.txt"), "# header\nUG|S001|Ayesha|a@b.co|P|\nbroken line\n");
            Files.writeString(dir.resolve("enrollments.txt"), "S001|NOPE|50\n");
            UniversityManager m = new UniversityManager();
            int bad = new FileManager(dir).load(m);
            check(bad == 2 && m.getStudents().size() == 1, "1 student, 2 bad lines (was " + bad + ")");
        });
        test("TC23", "Abstract classes: Student variable holds UG and PG", () -> {
            Student a = new UndergraduateStudent("S1", "A", "a@b.co", "P");
            Student b = new PostgraduateStudent("S2", "B", "b@b.co", "P", "T");
            check(a.getRole().equals("Undergraduate") && b.getRole().equals("Postgraduate"), "roles");
            check(a.getPassMark() == 40 && b.getPassMark() == 50, "pass marks");
        });
        test("TC24", "Enrollment marks are encapsulated (setter checks range)", () -> {
            Enrollment e = new Enrollment(new UndergraduateStudent("S1", "A", "a@b.co", "P"),
                    new ums.model.Course("C1", "T", 3, 5, "D"));
            expect(InvalidMarksException.class, () -> e.setMarks(100.5));
            e.setMarks(100);
            check(e.getGrade().equals("A"), "100 is A");
        });
        test("TC25", "Background save writes the files (multithreading)", () -> {
            Path dir = Files.createTempDirectory("ums-bg");
            UniversityManager m = fresh();
            FileManager f = new FileManager(dir);
            final Exception[] err = {new Exception("not called")};
            f.saveInBackground(m, e -> err[0] = e);
            f.flush();
            check(err[0] == null, "callback reported success");
            check(Files.exists(dir.resolve("students.txt")), "students.txt exists");
        });

        for (String l : lines) System.out.println(l);
        System.out.println(String.format(Locale.US, "%n%d passed, %d failed", passed, failed));
        if (failed > 0) System.exit(1);
    }
}
