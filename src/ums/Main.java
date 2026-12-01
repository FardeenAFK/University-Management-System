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
 * Written by: Md Fardeen Islam (1702600414) - interface and storage
 */
package ums;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import ums.exception.UmsException;
import ums.gui.UmsApp;
import ums.model.Course;
import ums.model.Student;
import ums.service.FileManager;
import ums.service.SampleData;
import ums.service.UniversityManager;

/**
 * Starts the program.
 *   java -jar UMS.jar             the window (Swing)
 *   java -jar UMS.jar --demo      the window, playing the guided demo
 *   java -jar UMS.jar --console   the text menu (also used when there is no screen)
 */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        boolean console = false, demo = false;
        for (String a : args) {
            if (a.equalsIgnoreCase("--console")) console = true;
            if (a.equalsIgnoreCase("--demo")) demo = true;
        }
        FileManager files = new FileManager(FileManager.defaultFolder());
        UniversityManager m = new UniversityManager();
        try {
            if (files.hasData()) {
                int bad = files.load(m);
                if (bad > 0) System.err.println(bad + " line(s) in the data files could not be read and were skipped.");
            }
        } catch (IOException ex) {
            System.err.println("Could not read the data files: " + ex.getMessage());
        }

        if (console || GraphicsEnvironment.isHeadless()) {
            new ConsoleMenu(m, files).run();
            return;
        }
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("apple.awt.application.name", "University Management System");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // the default look is fine too
        }
        final boolean playDemo = demo;
        SwingUtilities.invokeLater(() -> {
            UmsApp app = new UmsApp(m, files);
            app.setVisible(true);
            if (playDemo) SwingUtilities.invokeLater(app::startDemo);
        });
    }

    /** The same features as the window, as a numbered text menu. */
    static final class ConsoleMenu {
        private final UniversityManager m;
        private final FileManager files;
        private final Scanner in = new Scanner(System.in);

        ConsoleMenu(UniversityManager m, FileManager files) {
            this.m = m;
            this.files = files;
            m.addChangeListener(() -> {
                try { files.save(m); } catch (IOException ex) { System.out.println("  ! Could not save: " + ex.getMessage()); }
            });
        }

        void run() {
            System.out.println("UNIVERSITY MANAGEMENT SYSTEM  (data: " + files.getFolder() + ")");
            while (true) {
                System.out.println();
                System.out.println(" 1 Register student      2 Update student       3 Create course");
                System.out.println(" 4 Enroll in course      5 Search by student ID  6 Students by program");
                System.out.println(" 7 Record marks          8 Show GPA              9 Save / reload files");
                System.out.println("10 Academic report      11 List students & courses");
                System.out.println("12 Load sample data      0 Exit");
                String c = ask("Choose");
                if (c == null || c.equals("0")) { System.out.println("Bye."); return; }
                try {
                    switch (c) {
                        case "1": register(); break;
                        case "2": update(); break;
                        case "3": course(); break;
                        case "4": say(enroll()); break;
                        case "5": System.out.println(m.findStudent(ask("Student ID")).generateReport()); break;
                        case "6": byProgram(); break;
                        case "7": marks(); break;
                        case "8": { Student s = m.findStudent(ask("Student ID"));
                                    say(String.format(Locale.US, "%s: GPA %.2f (%s)", s.getName(), s.calculateGPA(), s.getStanding())); break; }
                        case "9": saveOrLoad(); break;
                        case "10": System.out.println(m.generateAcademicReport()); break;
                        case "11": list(); break;
                        case "12": SampleData.load(m); say("Sample data loaded."); break;
                        default: say("Pick a number from the menu.");
                    }
                } catch (UmsException ex) {
                    System.out.println("  ! " + ex.getMessage());
                } catch (NumberFormatException ex) {
                    System.out.println("  ! Please type a whole number.");
                }
            }
        }

        private void register() throws UmsException {
            String type = ask("Type (UG/PG)").toUpperCase(Locale.ROOT);
            String id = ask("Student ID [" + m.suggestStudentId() + "]");
            if (id.isEmpty()) id = m.suggestStudentId();
            Student s = m.registerStudent(type, id, ask("Full name"), ask("Email"), ask("Program"),
                    type.equals("PG") ? ask("Thesis title") : "");
            say("Registered " + s.getName() + " (" + s.getId() + ").");
        }

        private void update() throws UmsException {
            Student s = m.findStudent(ask("Student ID"));
            String n = askDefault("Full name", s.getName());
            String e = askDefault("Email", s.getEmail());
            String p = askDefault("Program", s.getProgram());
            m.updateStudent(s.getId(), n, e, p, s instanceof ums.model.PostgraduateStudent
                    ? askDefault("Thesis title", ((ums.model.PostgraduateStudent) s).getThesisTitle()) : "");
            say("Updated.");
        }

        private void course() throws UmsException {
            Course c = m.addCourse(ask("Course code"), ask("Title"), Integer.parseInt(ask("Credit hours (1-6)")),
                    Integer.parseInt(ask("Seats")), ask("Department"));
            say("Created " + c.getCode() + ".");
        }

        private String enroll() throws UmsException {
            String sid = ask("Student ID"), cc = ask("Course code");
            m.enroll(sid, cc);
            Student s = m.findStudent(sid);
            return String.format(Locale.US, "Enrolled. %s now has %d credits; fee BDT %,.0f.", s.getName(), s.getEnrolledCredits(), s.calculateFee());
        }

        private void marks() throws UmsException {
            String sid = ask("Student ID"), cc = ask("Course code");
            m.recordMarks(sid, cc, UniversityManager.parseMarks(ask("Marks (0-100)")));
            Student s = m.findStudent(sid);
            say(String.format(Locale.US, "Saved. Grade %s; GPA %.2f.", m.findEnrollment(s, m.findCourse(cc)).getGrade(), s.calculateGPA()));
        }

        private void byProgram() {
            List<String> progs = m.getPrograms();
            for (String p : progs) {
                System.out.println(p);
                for (Student s : m.getStudentsByProgram(p)) System.out.println("   " + s.getId() + "  " + s.getName() + "  (" + s.getTypeCode() + ")");
            }
            if (progs.isEmpty()) say("No students yet.");
        }

        private void list() {
            for (Student s : m.getStudents())
                System.out.printf(Locale.US, "  %-6s %-24s %s  %-26s credits %2d  GPA %.2f%n", s.getId(), s.getName(), s.getTypeCode(),
                        s.getProgram(), s.getEnrolledCredits(), s.calculateGPA());
            for (Course c : m.getCourses())
                System.out.printf("  %-8s %-32s %d cr  %d/%d seats%n", c.getCode(), c.getTitle(), c.getCreditHours(), c.getEnrolledCount(), c.getCapacity());
        }

        private void saveOrLoad() {
            String c = ask("S = save now, L = reload from files").toUpperCase(Locale.ROOT);
            try {
                if (c.equals("L")) say("Reloaded; " + files.load(m) + " bad line(s) skipped.");
                else { files.save(m); say("Saved to " + files.getFolder()); }
            } catch (IOException ex) {
                say("Error: " + ex.getMessage());
            }
        }

        private String ask(String q) {
            System.out.print(q + ": ");
            return in.hasNextLine() ? in.nextLine().trim() : null;
        }

        private String askDefault(String q, String def) {
            String a = ask(q + " [" + def + "]");
            return a == null || a.isEmpty() ? def : a;
        }

        private static void say(String s) { System.out.println("  " + s); }
    }
}
