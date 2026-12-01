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

/** Fills an empty system with a realistic small university, for the demo and first start. */
public final class SampleData {
    private SampleData() { }

    public static void load(UniversityManager m) {
        try {
            m.clearAll();
            m.addCourse("CSC1101", "Programming Fundamentals", 3, 40, "Computer Science");
            m.addCourse("CSC1224", "Object-Oriented Programming", 3, 35, "Computer Science");
            m.addCourse("CSC2214", "Data Structures and Algorithms", 3, 30, "Computer Science");
            m.addCourse("CSC6101", "Advanced Machine Learning", 3, 4, "Computer Science");
            m.addCourse("MAT1102", "Discrete Mathematics", 3, 45, "Mathematics");
            m.addCourse("BUS1201", "Principles of Management", 3, 50, "Business");
            m.addCourse("ENG1001", "Academic English", 2, 3, "Languages");

            m.registerStudent("UG", "S001", "Ayesha Rahman", "ayesha.rahman@uni.edu.bd", "BSc Computer Science", "");
            m.registerStudent("PG", "S002", "Rafi Hasan", "rafi.hasan@uni.edu.bd", "MSc Computer Science", "Deep learning for Bangla speech");
            m.registerStudent("UG", "S003", "Nusrat Jahan", "nusrat.jahan@uni.edu.bd", "BSc Computer Science", "");
            m.registerStudent("UG", "S004", "Imran Kabir", "imran.kabir@uni.edu.bd", "BBA", "");
            m.registerStudent("PG", "S005", "Tasnim Ahmed", "tasnim.ahmed@uni.edu.bd", "MSc Computer Science", "Fair scheduling in cloud systems");
            m.registerStudent("UG", "S006", "Sadia Islam", "sadia.islam@uni.edu.bd", "BSc Software Engineering", "");
            m.registerStudent("UG", "S007", "Arif Chowdhury", "arif.chowdhury@uni.edu.bd", "BSc Software Engineering", "");
            m.registerStudent("UG", "S008", "Mehjabin Karim", "mehjabin.karim@uni.edu.bd", "BBA", "");

            String[][] en = {
                {"S001", "CSC1101", "86"}, {"S001", "CSC1224", "78"}, {"S001", "MAT1102", "71"}, {"S001", "ENG1001", "82"},
                {"S002", "CSC6101", "74"}, {"S002", "CSC2214", "68"},
                {"S003", "CSC1101", "64"}, {"S003", "CSC1224", "58"}, {"S003", "MAT1102", "35"}, {"S003", "ENG1001", "70"},
                {"S004", "BUS1201", "77"}, {"S004", "MAT1102", ""},
                {"S005", "CSC6101", "47"}, {"S005", "CSC2214", "81"},
                {"S006", "CSC1101", "91"}, {"S006", "CSC1224", ""}, {"S006", "ENG1001", "66"},
                {"S007", "CSC1101", "52"}, {"S007", "MAT1102", "44"},
                {"S008", "BUS1201", "88"}, {"S008", "CSC6101", ""},
            };
            for (String[] e : en) {
                if ("S008".equals(e[0]) && "CSC6101".equals(e[1])) continue; // CSC6101 is for postgraduates
                m.enroll(e[0], e[1]);
                if (!e[2].isEmpty()) m.recordMarks(e[0], e[1], Double.parseDouble(e[2]));
            }
            m.enroll("S007", "CSC6101");
            m.enroll("S003", "CSC6101");
        } catch (Exception ex) {
            throw new IllegalStateException("Sample data is inconsistent: " + ex.getMessage(), ex);
        }
    }
}
