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
 * Written by: MD Zahirul Islam (1702600421) - academic logic
 */
package ums.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** A course with a fixed number of seats. Also printable as a class report. */
public class Course implements Reportable {
    private final String code;
    private String title;
    private int creditHours;
    private int capacity;
    private String department;
    private final List<Enrollment> enrollments = new ArrayList<>();

    public Course(String code, String title, int creditHours, int capacity, String department) {
        this.code = code;
        this.title = title;
        this.creditHours = creditHours;
        this.capacity = capacity;
        this.department = department;
    }

    public String getCode() { return code; }
    public String getTitle() { return title; }
    public int getCreditHours() { return creditHours; }
    public int getCapacity() { return capacity; }
    public String getDepartment() { return department; }

    public void setTitle(String title) { this.title = title; }
    public void setCreditHours(int creditHours) { this.creditHours = creditHours; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setDepartment(String department) { this.department = department; }

    public List<Enrollment> getEnrollments() { return java.util.Collections.unmodifiableList(enrollments); }
    void addEnrollment(Enrollment e) { enrollments.add(e); }
    void removeEnrollment(Enrollment e) { enrollments.remove(e); }

    public int getEnrolledCount() { return enrollments.size(); }
    public int getSeatsLeft() { return Math.max(0, capacity - enrollments.size()); }
    public boolean isFull() { return enrollments.size() >= capacity; }

    /** Average mark of the students who have marks, or -1 when nobody has been marked. */
    public double getAverageMarks() {
        double sum = 0;
        int n = 0;
        for (Enrollment e : enrollments) if (e.hasMarks()) { sum += e.getMarks(); n++; }
        return n == 0 ? -1 : sum / n;
    }

    public int getPassCount() {
        int n = 0;
        for (Enrollment e : enrollments) if (e.hasMarks() && e.isPassed()) n++;
        return n;
    }

    @Override
    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("CLASS REPORT\n");
        sb.append("==============================================================\n");
        sb.append(String.format("Course    : %s  %s%n", code, title));
        sb.append(String.format("Department: %s%n", department));
        sb.append(String.format("Credits   : %d    Seats: %d of %d taken%n", creditHours, enrollments.size(), capacity));
        sb.append("--------------------------------------------------------------\n");
        sb.append(String.format("%-8s %-28s %-4s %6s %5s%n", "ID", "Student", "Type", "Marks", "Grade"));
        for (Enrollment e : enrollments) {
            Student s = e.getStudent();
            sb.append(String.format("%-8s %-28s %-4s %6s %5s%n", s.getId(), Student.cut(s.getName(), 28), s.getTypeCode(),
                    e.hasMarks() ? String.format(Locale.US, "%.1f", e.getMarks()) : "-", e.hasMarks() ? e.getGrade() : "-"));
        }
        if (enrollments.isEmpty()) sb.append("(no students enrolled yet)\n");
        sb.append("--------------------------------------------------------------\n");
        double avg = getAverageMarks();
        sb.append(avg < 0 ? "Average   : no marks yet\n" : String.format(Locale.US, "Average   : %.1f    Passed: %d%n", avg, getPassCount()));
        return sb.toString();
    }

    @Override
    public String toString() { return code + "  " + title; }
}
