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

import ums.exception.InvalidMarksException;

/**
 * Links one student to one course and holds the marks.
 * Marks are private and can only be changed through setMarks, which checks the range.
 */
public class Enrollment {
    public static final double NO_MARKS = -1;

    private final Student student;
    private final Course course;
    private double marks = NO_MARKS;
    private String grade = "-";

    public Enrollment(Student student, Course course) {
        this.student = student;
        this.course = course;
    }

    /** Joins both sides: the student and the course each keep this enrollment. */
    public void attach() {
        student.addEnrollment(this);
        course.addEnrollment(this);
    }

    public void detach() {
        student.removeEnrollment(this);
        course.removeEnrollment(this);
    }

    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public double getMarks() { return marks; }
    public String getGrade() { return grade; }
    public boolean hasMarks() { return marks >= 0; }

    public void setMarks(double marks) throws InvalidMarksException {
        if (Double.isNaN(marks) || marks < 0 || marks > 100) {
            throw new InvalidMarksException("Marks must be between 0 and 100 (you entered " + fmt(marks) + ").");
        }
        this.marks = marks;
        this.grade = computeGrade();
    }

    public void clearMarks() {
        marks = NO_MARKS;
        grade = "-";
    }

    /** Letter grade. Below the student's own pass mark is always F (40 for UG, 50 for PG). */
    public String computeGrade() {
        if (!hasMarks()) return "-";
        if (marks < student.getPassMark()) return "F";
        if (marks >= 80) return "A";
        if (marks >= 75) return "A-";
        if (marks >= 70) return "B+";
        if (marks >= 65) return "B";
        if (marks >= 60) return "B-";
        if (marks >= 55) return "C+";
        if (marks >= 50) return "C";
        if (marks >= 45) return "C-";
        return "D";
    }

    public double getGradePoint() {
        switch (grade) {
            case "A": return 4.00;
            case "A-": return 3.67;
            case "B+": return 3.33;
            case "B": return 3.00;
            case "B-": return 2.67;
            case "C+": return 2.33;
            case "C": return 2.00;
            case "C-": return 1.67;
            case "D": return 1.00;
            default: return 0.00;
        }
    }

    public boolean isPassed() { return hasMarks() && !"F".equals(grade); }

    private static String fmt(double d) {
        return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
    }
}
