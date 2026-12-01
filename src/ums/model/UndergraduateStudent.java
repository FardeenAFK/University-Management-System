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

import java.util.Locale;

/** Undergraduate: BDT 5,000 per credit hour, pass mark 40, up to 18 credits a semester. */
public class UndergraduateStudent extends Student {
    public static final double FEE_PER_CREDIT = 5000;

    public UndergraduateStudent(String id, String name, String email, String program) {
        super(id, name, email, program);
    }

    @Override public String getRole() { return "Undergraduate"; }
    @Override public String getTypeCode() { return "UG"; }
    @Override public double getPassMark() { return 40; }
    @Override public int getCreditLimit() { return 18; }

    @Override
    public double calculateFee() {
        return getEnrolledCredits() * FEE_PER_CREDIT;
    }

    @Override
    public String feeRule() {
        return String.format(Locale.US, "%d credits x 5,000", getEnrolledCredits());
    }
}
