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
package ums.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import ums.model.Course;
import ums.model.Enrollment;
import ums.model.PostgraduateStudent;
import ums.model.Student;
import ums.model.UndergraduateStudent;

/**
 * Saves and loads everything as plain text files, one record per line, fields split by "|":
 *   students.txt     UG|S001|Ayesha Rahman|ayesha@uni.edu|BSc Computer Science|
 *   courses.txt      CSC1101|Programming Fundamentals|3|40|Computer Science
 *   enrollments.txt  S001|CSC1101|78.5          (-1 = no marks yet)
 * Each file is written to a .tmp file first and then moved into place, so a crash
 * half-way through a save never leaves a broken file behind.
 * Saving can also run on a background thread (multithreading) so the window never freezes.
 */
public class FileManager {
    public static final String STUDENTS = "students.txt";
    public static final String COURSES = "courses.txt";
    public static final String ENROLLMENTS = "enrollments.txt";

    private final Path folder;
    private final ExecutorService saver = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ums-autosave");
        t.setDaemon(true);
        return t;
    });

    public FileManager(Path folder) { this.folder = folder; }

    /** Default data folder: ~/UniversityManagementSystem-Data (or -Dums.data=...). */
    public static Path defaultFolder() {
        String p = System.getProperty("ums.data");
        if (p != null && !p.isEmpty()) return Paths.get(p);
        return Paths.get(System.getProperty("user.home"), "UniversityManagementSystem-Data");
    }

    public Path getFolder() { return folder; }

    public boolean hasData() { return Files.exists(folder.resolve(STUDENTS)) || Files.exists(folder.resolve(COURSES)); }

    // ---------------------------------------------------------------- save
    public synchronized void save(UniversityManager m) throws IOException {
        Files.createDirectories(folder);
        List<String> st = new ArrayList<>();
        for (Student s : m.getStudents()) {
            String thesis = s instanceof PostgraduateStudent ? ((PostgraduateStudent) s).getThesisTitle() : "";
            st.add(String.join("|", s.getTypeCode(), s.getId(), s.getName(), s.getEmail(), s.getProgram(), thesis));
        }
        List<String> co = new ArrayList<>();
        for (Course c : m.getCourses())
            co.add(String.join("|", c.getCode(), c.getTitle(), String.valueOf(c.getCreditHours()), String.valueOf(c.getCapacity()), c.getDepartment()));
        List<String> en = new ArrayList<>();
        for (Enrollment e : m.getEnrollments())
            en.add(String.join("|", e.getStudent().getId(), e.getCourse().getCode(),
                    e.hasMarks() ? String.format(Locale.US, "%.2f", e.getMarks()) : "-1"));
        write(STUDENTS, "# type|id|name|email|program|thesis title (PG only)", st);
        write(COURSES, "# code|title|credit hours|capacity|department", co);
        write(ENROLLMENTS, "# student id|course code|marks (-1 = not marked yet)", en);
    }

    /** Saves a snapshot on the background thread; calls back with null on success or the error. */
    public void saveInBackground(UniversityManager m, Consumer<Exception> done) {
        saver.submit(() -> {
            try {
                save(m);
                if (done != null) done.accept(null);
            } catch (Exception ex) {
                if (done != null) done.accept(ex);
            }
        });
    }

    /** Waits for any background save to finish (used when the window closes). */
    public void flush() {
        try {
            saver.submit(() -> { }).get(5, TimeUnit.SECONDS);
        } catch (Exception ignored) {
            // nothing else we can do on shutdown
        }
    }

    private void write(String name, String header, List<String> lines) throws IOException {
        Path tmp = folder.resolve(name + ".tmp");
        try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            w.write(header);
            w.newLine();
            for (String l : lines) {
                w.write(l);
                w.newLine();
            }
        }
        Files.move(tmp, folder.resolve(name), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    // ---------------------------------------------------------------- load
    /**
     * Replaces everything in the manager with what is on disk.
     * Bad lines are skipped and counted rather than stopping the whole load.
     * @return number of lines that could not be read
     */
    public int load(UniversityManager m) throws IOException {
        m.clearAll();
        int bad = 0;
        for (String[] f : read(STUDENTS)) {
            try {
                Student s = "PG".equals(f[0]) ? new PostgraduateStudent(f[1], f[2], f[3], f[4], f.length > 5 ? f[5] : "")
                                              : new UndergraduateStudent(f[1], f[2], f[3], f[4]);
                m.putLoadedStudent(s);
            } catch (RuntimeException ex) { bad++; }
        }
        for (String[] f : read(COURSES)) {
            try {
                m.putLoadedCourse(new Course(f[0], f[1], Integer.parseInt(f[2]), Integer.parseInt(f[3]), f[4]));
            } catch (RuntimeException ex) { bad++; }
        }
        for (String[] f : read(ENROLLMENTS)) {
            try {
                Student s = m.findStudent(f[0]);
                Course c = m.findCourse(f[1]);
                if (m.findEnrollment(s, c) != null) { bad++; continue; }
                Enrollment e = new Enrollment(s, c);
                double marks = Double.parseDouble(f[2]);
                if (marks >= 0) e.setMarks(marks);
                m.putLoadedEnrollment(e);
            } catch (Exception ex) { bad++; }
        }
        m.notifyLoaded();
        return bad;
    }

    private List<String[]> read(String name) throws IOException {
        List<String[]> rows = new ArrayList<>();
        Path p = folder.resolve(name);
        if (!Files.exists(p)) return rows;
        try (BufferedReader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                rows.add(line.split("\\|", -1));
            }
        }
        return rows;
    }

    /** Writes a report to a text file the user picked. */
    public static void exportText(Path file, String text) throws IOException {
        Files.writeString(file, text, StandardCharsets.UTF_8);
    }
}
