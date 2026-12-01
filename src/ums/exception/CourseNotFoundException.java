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
package ums.exception;

/** Thrown when a course code does not exist. */
public class CourseNotFoundException extends UmsException {
    private static final long serialVersionUID = 1L;

    public CourseNotFoundException(String message) {
        super(message);
    }
}
