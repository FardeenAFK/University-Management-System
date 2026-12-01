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
 * Written by: Km TARIFUL ISLAM SHOCCHO (1702500411) - model layer
 */
package ums.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A student. Abstract: every student is either an undergraduate or a postgraduate,
 * and each kind decides its own fee, pass mark and credit limit (polymorphism).
 */
public abstract class Student extends Person implements Reportable {
    private String program;
    private final List<Enrollment> enrollments = new ArrayList<>();

    protected Student(String id, String name, String email, String program) {
        super(id, name, email);
        this.program = program;
    }

    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }

    /** Read-only view: enrollments are added and removed only through UniversityManager. */
    public List<Enrollment> getEnrollments() { return java.util.Collections.unmodifiableList(enrollments); }
    void addEnrollment(Enrollment e) { enrollments.add(e); }
    void removeEnrollment(Enrollment e) { enrollments.remove(e); }

    // ---------- overridden by each kind of student ----------
    /** Semester fee in BDT for the credits this student is taking. */
    public abstract double calculateFee();
    /** Lowest mark that still passes a course. */
    public abstract double getPassMark();
    /** Most credit hours allowed in one semester. */
    public abstract int getCreditLimit();
    /** Short tag for tables: "UG" or "PG". */
    public abstract String getTypeCode();

    // ---------- shared behaviour ----------
    public int getEnrolledCredits() {
        int sum = 0;
        for (Enrollment e : enrollments) sum += e.getCourse().getCreditHours();
        return sum;
    }

    /** Credit-weighted grade point average over the courses that have marks. 0 if none yet. */
    public double calculateGPA() {
        double points = 0;
        int credits = 0;
        for (Enrollment e : enrollments) {
            if (!e.hasMarks()) continue;
            points += e.getGradePoint() * e.getCourse().getCreditHours();
            credits += e.getCourse().getCreditHours();
        }
        return credits == 0 ? 0 : points / credits;
    }

    public int getGradedCount() {
        int n = 0;
        for (Enrollment e : enrollments) if (e.hasMarks()) n++;
        return n;
    }

    public String getStanding() {
        if (getGradedCount() == 0) return "No results yet";
        return calculateGPA() >= 2.0 ? "Good standing" : "Academic probation";
    }

    @Override
    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("ACADEMIC REPORT\n");
        sb.append("==============================================================\n");
        sb.append(String.format("Student   : %s (%s)%n", getName(), getId()));
        sb.append(String.format("Type      : %s%n", getRole()));
        sb.append(String.format("Program   : %s%n", program));
        sb.append(String.format("Email     : %s%n", getEmail()));
        sb.append(extraReportLines());
        sb.append("--------------------------------------------------------------\n");
        sb.append(String.format("%-9s %-30s %4s %6s %5s%n", "Code", "Course", "Cr", "Marks", "Grade"));
        for (Enrollment e : enrollments) {
            Course c = e.getCourse();
            sb.append(String.format("%-9s %-30s %4d %6s %5s%n", c.getCode(), cut(c.getTitle(), 30), c.getCreditHours(),
                    e.hasMarks() ? String.format(Locale.US, "%.1f", e.getMarks()) : "-", e.hasMarks() ? e.getGrade() : "-"));
        }
        if (enrollments.isEmpty()) sb.append("(not enrolled in any course yet)\n");
        sb.append("--------------------------------------------------------------\n");
        sb.append(String.format(Locale.US, "Credits   : %d of %d allowed%n", getEnrolledCredits(), getCreditLimit()));
        sb.append(String.format(Locale.US, "GPA       : %.2f  (%s)%n", calculateGPA(), getStanding()));
        sb.append(String.format(Locale.US, "Pass mark : %.0f%n", getPassMark()));
        sb.append(String.format(Locale.US, "Fee       : BDT %,.0f  (%s)%n", calculateFee(), feeRule()));
        return sb.toString();
    }

    /** Extra lines a subclass may add to the report (the thesis title, for example). */
    protected String extraReportLines() { return ""; }
    /** The fee rule in words, for the report. */
    public abstract String feeRule();

    static String cut(String s, int n) { return s.length() <= n ? s : s.substring(0, n - 1) + "."; }
}
