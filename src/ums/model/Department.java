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

/** A department and the courses it offers (aggregation: courses exist on their own). */
public class Department {
    private final String name;
    private final List<Course> courses = new ArrayList<>();

    public Department(String name) { this.name = name; }

    public String getName() { return name; }
    public List<Course> getCourses() { return java.util.Collections.unmodifiableList(courses); }

    public void addCourse(Course c) { if (!courses.contains(c)) courses.add(c); }
    public void removeCourse(Course c) { courses.remove(c); }

    @Override
    public String toString() { return name; }
}
