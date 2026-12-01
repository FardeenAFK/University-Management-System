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

/**
 * Base class for every person the university keeps a record of.
 * Abstract: nobody is "just a person" in the system.
 */
public abstract class Person {
    private final String id;
    private String name;
    private String email;

    protected Person(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }

    /** "Undergraduate", "Postgraduate", ... decided by each subclass. */
    public abstract String getRole();

    @Override
    public String toString() { return id + "  " + name; }
}
