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

/**
 * Postgraduate: BDT 8,000 per credit hour plus a 10,000 thesis fee,
 * pass mark 50, up to 12 credits a semester. Also has a thesis title.
 */
public class PostgraduateStudent extends Student {
    public static final double FEE_PER_CREDIT = 8000;
    public static final double THESIS_FEE = 10000;

    private String thesisTitle;

    public PostgraduateStudent(String id, String name, String email, String program, String thesisTitle) {
        super(id, name, email, program);
        this.thesisTitle = thesisTitle == null ? "" : thesisTitle;
    }

    public String getThesisTitle() { return thesisTitle; }
    public void setThesisTitle(String thesisTitle) { this.thesisTitle = thesisTitle == null ? "" : thesisTitle; }

    @Override public String getRole() { return "Postgraduate"; }
    @Override public String getTypeCode() { return "PG"; }
    @Override public double getPassMark() { return 50; }
    @Override public int getCreditLimit() { return 12; }

    @Override
    public double calculateFee() {
        return getEnrolledCredits() * FEE_PER_CREDIT + THESIS_FEE;
    }

    @Override
    public String feeRule() {
        return String.format(Locale.US, "%d credits x 8,000 + 10,000 thesis fee", getEnrolledCredits());
    }

    @Override
    protected String extraReportLines() {
        return String.format("Thesis    : %s%n", thesisTitle.isEmpty() ? "(not set)" : thesisTitle);
    }
}
