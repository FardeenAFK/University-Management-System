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

/** Thrown when enrolling in a course that has no seats left. */
public class CourseFullException extends UmsException {
    private static final long serialVersionUID = 1L;

    public CourseFullException(String message) {
        super(message);
    }
}
