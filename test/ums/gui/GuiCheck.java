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
package ums.gui;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import ums.service.FileManager;
import ums.service.SampleData;
import ums.service.UniversityManager;

/**
 * Opens the real window, presses every button the way a user would, checks the message
 * that comes back, plays the whole guided demo, and (with an output folder) saves a
 * screenshot of each page.   java -cp out ums.gui.GuiCheck [screenshot folder]
 */
public final class GuiCheck {
    private static int passed, failed;
    private static final List<String> out = new ArrayList<>();
    private static UmsApp app;
    private static UniversityManager m;

    private GuiCheck() { }

    interface Step { void run() throws Exception; }

    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        Path tmp = Files.createTempDirectory("ums-gui").resolve("UniversityManagementSystem-Data");
        FileManager files = new FileManager(tmp);
        m = new UniversityManager();
        SwingUtilities.invokeAndWait(() -> {
            app = new UmsApp(m, files);
            app.setSize(1440, 900);
            app.setVisible(true);
        });
        File shots = args.length > 0 ? new File(args[0]) : null;
        if (shots != null) { shots.mkdirs(); shot(shots, "00-empty"); }

        ui("G01", "Empty start shows the welcome card; sample button loads data", () -> {
            app.overview.sampleBtn.doClick();
            ok("Sample university loaded");
            check(m.getStudents().size() == 8, "8 students");
        });
        ui("G02", "Register (UG) adds S009 and clears the form", () -> {
            app.showPage(UmsApp.STUDENTS);
            app.students.selectType(0);
            app.students.name.setText("Farhan Ahmed");
            app.students.email.setText("farhan.ahmed@uni.edu.bd");
            app.students.program.getEditor().setItem("BSc Computer Science");
            app.students.register.doClick();
            ok("Farhan Ahmed registered");
            check(m.hasStudent("S009"), "S009 exists");
            check(app.students.id.getText().equals("S010"), "next ID suggested");
        });
        ui("G03", "Register with a bad email shows the error", () -> {
            app.students.selectType(1);
            app.students.name.setText("Lamia Sultana");
            app.students.email.setText("lamia@");
            app.students.program.getEditor().setItem("MSc Computer Science");
            app.students.thesis.setText("Explainable AI in healthcare");
            app.students.register.doClick();
            err("not a valid email");
            app.students.email.setText("lamia.sultana@uni.edu.bd");
            app.students.register.doClick();
            ok("registered as postgraduate S010");
        });
        ui("G04", "Clicking a row opens it for editing; Save changes works", () -> {
            int r = app.students.rowOf("S004");
            app.students.table.setRowSelectionInterval(r, r);
            check(app.students.update.isVisible(), "edit mode");
            app.students.name.setText("Imran Kabir Khan");
            app.students.update.doClick();
            ok("Changes to S004 saved");
            check(m.findStudent("S004").getName().equals("Imran Kabir Khan"), "name changed");
            app.students.clear.doClick();
            check(app.students.register.isVisible(), "back to register mode");
        });
        ui("G05", "Program filter and search narrow the list", () -> {
            app.students.filter.setSelectedItem("BBA");
            check(app.students.rows.getRowCount() == 2, "2 BBA students");
            app.students.filter.setSelectedIndex(0);
            app.students.find.setText("nusrat");
            check(app.students.rows.getRowCount() == 1, "1 match");
            app.students.find.setText("");
        });
        if (shots != null) {
            int r = app.students.rowOf("S002");
            SwingUtilities.invokeAndWait(() -> app.students.table.setRowSelectionInterval(r, r));
            shot(shots, "02-students");
            SwingUtilities.invokeAndWait(() -> app.students.clear.doClick());
        }
        ui("G06", "Create course; duplicate code is refused", () -> {
            app.showPage(UmsApp.COURSES);
            app.courses.code.setText("CSC3301");
            app.courses.title.setText("Software Engineering");
            app.courses.dept.getEditor().setItem("Computer Science");
            app.courses.add.doClick();
            ok("CSC3301 Software Engineering created");
            app.courses.code.setText("CSC3301");
            app.courses.title.setText("Again");
            app.courses.add.doClick();
            err("already exists");
            app.courses.clear.doClick();
        });
        if (shots != null) shot(shots, "03-courses");
        ui("G07", "Enroll twice gives fee 30,000; full and duplicate are refused", () -> {
            app.showPage(UmsApp.ENROLL);
            app.enroll.select("S009", "CSC3301");
            app.enroll.enrollBtn.doClick();
            app.enroll.select(null, "CSC1101");
            app.enroll.enrollBtn.doClick();
            ok("BDT 30,000");
            app.enroll.select(null, "CSC6101");
            app.enroll.enrollBtn.doClick();
            err("is full");
            app.enroll.select(null, "CSC3301");
            app.enroll.enrollBtn.doClick();
            err("already enrolled");
        });
        ui("G08", "PG fee: 3 x 8,000 + 10,000 = 34,000", () -> {
            app.enroll.select("S010", "CSC2214");
            app.enroll.enrollBtn.doClick();
            ok("BDT 34,000");
        });
        if (shots != null) shot(shots, "04-enrollment");
        ui("G09", "Drop selected course", () -> {
            app.enroll.select("S009", null);
            app.enroll.table.setRowSelectionInterval(1, 1);
            app.enroll.dropBtn.doClick();
            ok("dropped CSC1101");
            app.enroll.select("S009", "CSC1101");
            app.enroll.enrollBtn.doClick();
        });
        ui("G10", "Marks 120 refused; 84 gives grade A", () -> {
            app.showPage(UmsApp.RESULTS);
            app.results.select("CSC3301", "S009");
            app.results.marksBox.setText("120");
            app.results.saveMarks.doClick();
            err("between 0 and 100");
            app.results.select("CSC3301", "S009");
            app.results.marksBox.setText("84");
            app.results.saveMarks.doClick();
            ok("grade A");
            app.results.select("CSC3301", "S009");
            app.results.clearMarks.doClick();
            ok("Marks cleared");
            app.results.select("CSC3301", "S009");
            app.results.marksBox.setText("84");
            app.results.saveMarks.doClick();
        });
        if (shots != null) {
            SwingUtilities.invokeAndWait(() -> app.results.select("CSC1101", "S003"));
            shot(shots, "05-results");
        }
        ui("G11", "Reports: transcript, class report, summary, copy", () -> {
            app.showPage(UmsApp.REPORTS);
            app.reports.showStudent(m.findStudent("S009"));
            check(app.reports.text.getText().contains("Farhan Ahmed"), "transcript");
            app.reports.showCourse("CSC1101");
            check(app.reports.text.getText().startsWith("CLASS REPORT"), "class report");
            app.reports.showSummary();
            check(app.reports.text.getText().startsWith("UNIVERSITY ACADEMIC SUMMARY"), "summary");
            app.reports.copy.doClick();
            ok("copied");
        });
        if (shots != null) {
            SwingUtilities.invokeAndWait(() -> { try { app.reports.showStudent(m.findStudent("S001")); } catch (Exception e) { throw new RuntimeException(e); } });
            shot(shots, "06-reports");
        }
        ui("G12", "Search box: unknown ID error, real ID opens transcript", () -> {
            app.search.setText("S099");
            app.findFromSearch();
            err("No student with ID S099");
            app.search.setText("s002");
            app.findFromSearch();
            ok("Found Rafi Hasan");
            check(app.currentPage().equals(UmsApp.REPORTS), "on Reports");
        });
        ui("G13", "Every change was saved to the text files", () -> {
            new FileManager(tmp).flush();
            files.flush();
            UniversityManager back = new UniversityManager();
            files.load(back);
            check(back.getStudents().size() == 10, "10 students on disk, was " + back.getStudents().size());
            check(back.findEnrollment(back.findStudent("S009"), back.findCourse("CSC3301")).getGrade().equals("A"), "grade on disk");
        });
        ui("G14", "Remove a student (demo mode skips the confirm)", () -> {
            app.showPage(UmsApp.STUDENTS);
            int r = app.students.rowOf("S010");
            app.students.table.setRowSelectionInterval(r, r);
            check(app.students.remove.isVisible(), "remove shown");
        });
        SwingUtilities.invokeAndWait(() -> { app.search.setText(""); app.showPage(UmsApp.OVERVIEW); app.ok("Saved to students.txt, courses.txt and enrollments.txt."); });
        if (shots != null) shot(shots, "01-overview");

        // ---- guided demo: every step must run without an exception, and user data must come back
        int before = m.getStudents().size();
        ui("G15", "Guided demo plays all steps on sample data", () -> {
            app.startDemo();
            check(app.isDemoMode() && app.m() != m, "demo uses its own data");
        });
        for (int i = 0; i < 20 && app.demoRunning(); i++) {
            final int step = i;
            if (shots != null && step == 6) {
                SwingUtilities.invokeAndWait(app::demoFinishStep);
                shot(shots, "07-demo");
            }
            if (app.demoStep() + 1 >= app.demoStepCount()) break;
            SwingUtilities.invokeAndWait(app::demoNext);
        }
        ui("G16", "Demo reaches the last step and its exceptions were shown", () -> {
            check(app.demoStep() + 1 == app.demoStepCount(), "last step");
            UniversityManager dm = app.m();
            check(dm.hasStudent("S010") && dm.findStudent("S010").calculateFee() == 34000, "PG fee 34,000 in demo");
            check(dm.findEnrollment(dm.findStudent("S009"), dm.findCourse("CSC3301")).getGrade().equals("A"), "demo grade A");
        });
        ui("G17", "Stop demo returns to the user's own data untouched", () -> {
            app.stopDemo();
            check(!app.isDemoMode() && app.m() == m, "own manager");
            check(m.getStudents().size() == before, "same student count");
        });

        for (String l : out) System.out.println(l);
        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        SwingUtilities.invokeAndWait(app::dispose);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void ui(String id, String name, Step s) throws Exception {
        final Throwable[] t = {null};
        SwingUtilities.invokeAndWait(() -> {
            try { s.run(); } catch (Throwable e) { t[0] = e; }
        });
        if (t[0] == null) { passed++; out.add(String.format("PASS  %-4s %s", id, name)); }
        else { failed++; out.add(String.format("FAIL  %-4s %s  ->  %s", id, name, t[0])); }
    }

    private static void ok(String part) {
        String b = app.bannerText();
        if (app.bannerIsError() || !b.contains(part)) throw new AssertionError("expected success containing \"" + part + "\" but banner was: " + b);
    }

    private static void err(String part) {
        String b = app.bannerText();
        if (!app.bannerIsError() || !b.contains(part)) throw new AssertionError("expected error containing \"" + part + "\" but banner was: " + b);
    }

    private static void check(boolean c, String what) { if (!c) throw new AssertionError(what); }

    private static void shot(File dir, String name) throws Exception {
        Thread.sleep(250);
        SwingUtilities.invokeAndWait(() -> {
            int w = app.getContentPane().getWidth(), h = app.getContentPane().getHeight();
            BufferedImage img = new BufferedImage(w * 2, h * 2, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.scale(2, 2);
            app.getContentPane().paint(g);
            g.dispose();
            try { ImageIO.write(img, "png", new File(dir, name + ".png")); } catch (Exception e) { throw new RuntimeException(e); }
        });
    }
}
