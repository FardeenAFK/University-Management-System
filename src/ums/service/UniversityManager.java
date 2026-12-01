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
package ums.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

import ums.exception.CourseFullException;
import ums.exception.CourseNotFoundException;
import ums.exception.CreditLimitExceededException;
import ums.exception.DuplicateEnrollmentException;
import ums.exception.InvalidInputException;
import ums.exception.InvalidMarksException;
import ums.exception.StudentNotFoundException;
import ums.model.Course;
import ums.model.Department;
import ums.model.Enrollment;
import ums.model.PostgraduateStudent;
import ums.model.Student;
import ums.model.UndergraduateStudent;

/**
 * The one place where the university's rules live. The GUI and the console menu
 * only call these methods; they never change a Student, Course or Enrollment directly.
 */
public class UniversityManager {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s|]+@[^@\\s|]+\\.[^@\\s|]+$");
    private static final Pattern ID = Pattern.compile("^[A-Za-z0-9-]{2,12}$");

    private final HashMap<String, Student> students = new HashMap<>();   // student ID -> student
    private final HashMap<String, Course> courses = new HashMap<>();     // course code -> course
    private final ArrayList<Enrollment> enrollments = new ArrayList<>(); // in the order they were made
    private final ArrayList<Department> departments = new ArrayList<>();

    private final List<Runnable> listeners = new ArrayList<>();

    /** Called after every change (the GUI refreshes and the file is saved). */
    public void addChangeListener(Runnable r) { listeners.add(r); }
    private void changed() { for (Runnable r : listeners) r.run(); }

    // =====================================================================
    // Students
    // =====================================================================
    public Student registerStudent(String type, String id, String name, String email, String program, String thesis)
            throws InvalidInputException {
        id = clean(id).toUpperCase(Locale.ROOT);
        checkId(id, "Student ID");
        if (students.containsKey(id)) throw new InvalidInputException("Student ID " + id + " is already taken.");
        name = required(name, "Full name");
        email = checkEmail(email);
        program = required(program, "Program");
        Student s;
        if ("PG".equalsIgnoreCase(type)) s = new PostgraduateStudent(id, name, email, program, clean(thesis));
        else if ("UG".equalsIgnoreCase(type)) s = new UndergraduateStudent(id, name, email, program);
        else throw new InvalidInputException("Student type must be UG or PG.");
        students.put(id, s);
        changed();
        return s;
    }

    public void updateStudent(String id, String name, String email, String program, String thesis)
            throws StudentNotFoundException, InvalidInputException {
        Student s = findStudent(id);
        String n = required(name, "Full name");
        String e = checkEmail(email);
        String p = required(program, "Program");
        s.setName(n);
        s.setEmail(e);
        s.setProgram(p);
        if (s instanceof PostgraduateStudent) ((PostgraduateStudent) s).setThesisTitle(clean(thesis));
        changed();
    }

    /** Removes a student and all of their enrollments. */
    public void removeStudent(String id) throws StudentNotFoundException {
        Student s = findStudent(id);
        for (Enrollment e : new ArrayList<>(s.getEnrollments())) {
            e.detach();
            enrollments.remove(e);
        }
        students.remove(s.getId());
        changed();
    }

    /** O(1) on average: HashMap lookup by ID. */
    public Student findStudent(String id) throws StudentNotFoundException {
        String key = clean(id).toUpperCase(Locale.ROOT);
        Student s = students.get(key);
        if (s == null) throw new StudentNotFoundException(key.isEmpty() ? "Type a student ID first." : "No student with ID " + key + ".");
        return s;
    }

    public boolean hasStudent(String id) { return students.containsKey(clean(id).toUpperCase(Locale.ROOT)); }

    /** All students sorted by ID. */
    public List<Student> getStudents() {
        List<Student> list = new ArrayList<>(students.values());
        list.sort(Comparator.comparing(Student::getId, UniversityManager::naturalCompare));
        return list;
    }

    public List<Student> getStudentsByProgram(String program) {
        List<Student> out = new ArrayList<>();
        for (Student s : getStudents()) if (program == null || program.isEmpty() || s.getProgram().equalsIgnoreCase(program)) out.add(s);
        return out;
    }

    /** Matches ID, name, email or program (case-insensitive). */
    public List<Student> searchStudents(String text) {
        String q = clean(text).toLowerCase(Locale.ROOT);
        List<Student> out = new ArrayList<>();
        for (Student s : getStudents()) {
            if (q.isEmpty() || s.getId().toLowerCase(Locale.ROOT).contains(q) || s.getName().toLowerCase(Locale.ROOT).contains(q)
                    || s.getEmail().toLowerCase(Locale.ROOT).contains(q) || s.getProgram().toLowerCase(Locale.ROOT).contains(q)) out.add(s);
        }
        return out;
    }

    public List<String> getPrograms() {
        List<String> out = new ArrayList<>();
        for (Student s : getStudents()) if (!out.contains(s.getProgram())) out.add(s.getProgram());
        out.sort(String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    /** Next free ID like S007, so the form can suggest one. */
    public String suggestStudentId() {
        int max = 0;
        for (String id : students.keySet()) {
            if (id.matches("S\\d+")) max = Math.max(max, Integer.parseInt(id.substring(1)));
        }
        return String.format("S%03d", max + 1);
    }

    // =====================================================================
    // Courses and departments
    // =====================================================================
    public Course addCourse(String code, String title, int credits, int capacity, String department) throws InvalidInputException {
        code = clean(code).toUpperCase(Locale.ROOT).replace(" ", "");
        checkId(code, "Course code");
        if (courses.containsKey(code)) throw new InvalidInputException("Course " + code + " already exists.");
        title = required(title, "Course title");
        department = required(department, "Department");
        checkCredits(credits);
        checkCapacity(capacity, 0);
        Course c = new Course(code, title, credits, capacity, department);
        courses.put(code, c);
        departmentNamed(department).addCourse(c);
        changed();
        return c;
    }

    public void updateCourse(String code, String title, int credits, int capacity, String department)
            throws CourseNotFoundException, InvalidInputException {
        Course c = findCourse(code);
        title = required(title, "Course title");
        department = required(department, "Department");
        checkCredits(credits);
        checkCapacity(capacity, c.getEnrolledCount());
        if (credits != c.getCreditHours()) {
            for (Enrollment e : c.getEnrollments()) {
                Student s = e.getStudent();
                if (s.getEnrolledCredits() - c.getCreditHours() + credits > s.getCreditLimit())
                    throw new InvalidInputException("Can't change credits: " + s.getName() + " would go past " + s.getCreditLimit() + " credits.");
            }
        }
        c.setTitle(title);
        c.setCreditHours(credits);
        c.setCapacity(capacity);
        if (!c.getDepartment().equalsIgnoreCase(department)) {
            departmentNamed(c.getDepartment()).removeCourse(c);
            c.setDepartment(department);
            departmentNamed(department).addCourse(c);
            departments.removeIf(d -> d.getCourses().isEmpty());
        }
        changed();
    }

    public void removeCourse(String code) throws CourseNotFoundException, InvalidInputException {
        Course c = findCourse(code);
        if (c.getEnrolledCount() > 0)
            throw new InvalidInputException(c.getCode() + " still has " + c.getEnrolledCount() + " student(s). Drop them first.");
        courses.remove(c.getCode());
        departmentNamed(c.getDepartment()).removeCourse(c);
        departments.removeIf(d -> d.getCourses().isEmpty());
        changed();
    }

    public Course findCourse(String code) throws CourseNotFoundException {
        String key = clean(code).toUpperCase(Locale.ROOT).replace(" ", "");
        Course c = courses.get(key);
        if (c == null) throw new CourseNotFoundException(key.isEmpty() ? "Pick a course first." : "No course with code " + key + ".");
        return c;
    }

    public List<Course> getCourses() {
        List<Course> list = new ArrayList<>(courses.values());
        list.sort(Comparator.comparing(Course::getCode));
        return list;
    }

    public List<Department> getDepartments() {
        List<Department> list = new ArrayList<>(departments);
        list.sort(Comparator.comparing(Department::getName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    private Department departmentNamed(String name) {
        for (Department d : departments) if (d.getName().equalsIgnoreCase(name)) return d;
        Department d = new Department(name);
        departments.add(d);
        return d;
    }

    // =====================================================================
    // Enrollment and marks
    // =====================================================================
    public Enrollment enroll(String studentId, String courseCode) throws StudentNotFoundException, CourseNotFoundException,
            DuplicateEnrollmentException, CourseFullException, CreditLimitExceededException {
        Student s = findStudent(studentId);
        Course c = findCourse(courseCode);
        if (findEnrollment(s, c) != null)
            throw new DuplicateEnrollmentException(s.getName() + " is already enrolled in " + c.getCode() + ".");
        if (c.isFull())
            throw new CourseFullException(c.getCode() + " is full (" + c.getCapacity() + " of " + c.getCapacity() + " seats taken).");
        if (s.getEnrolledCredits() + c.getCreditHours() > s.getCreditLimit())
            throw new CreditLimitExceededException(s.getName() + " would have " + (s.getEnrolledCredits() + c.getCreditHours())
                    + " credits. The " + s.getRole().toLowerCase(Locale.ROOT) + " limit is " + s.getCreditLimit() + ".");
        Enrollment e = new Enrollment(s, c);
        e.attach();
        enrollments.add(e);
        changed();
        return e;
    }

    public void drop(String studentId, String courseCode) throws StudentNotFoundException, CourseNotFoundException, InvalidInputException {
        Student s = findStudent(studentId);
        Course c = findCourse(courseCode);
        Enrollment e = findEnrollment(s, c);
        if (e == null) throw new InvalidInputException(s.getName() + " is not enrolled in " + c.getCode() + ".");
        e.detach();
        enrollments.remove(e);
        changed();
    }

    public void recordMarks(String studentId, String courseCode, double marks)
            throws StudentNotFoundException, CourseNotFoundException, InvalidInputException, InvalidMarksException {
        Enrollment e = enrollmentOf(studentId, courseCode);
        e.setMarks(marks);
        changed();
    }

    public void clearMarks(String studentId, String courseCode) throws StudentNotFoundException, CourseNotFoundException, InvalidInputException {
        enrollmentOf(studentId, courseCode).clearMarks();
        changed();
    }

    /** Parses typed marks; anything that is not a number is an InvalidMarksException too. */
    public static double parseMarks(String text) throws InvalidMarksException {
        String t = clean(text);
        if (t.isEmpty()) throw new InvalidMarksException("Type the marks first (0 to 100).");
        try {
            return Double.parseDouble(t);
        } catch (NumberFormatException ex) {
            throw new InvalidMarksException("\"" + t + "\" is not a number. Marks must be 0 to 100.");
        }
    }

    public double calculateGPA(String studentId) throws StudentNotFoundException {
        return findStudent(studentId).calculateGPA();
    }

    private Enrollment enrollmentOf(String studentId, String courseCode)
            throws StudentNotFoundException, CourseNotFoundException, InvalidInputException {
        Student s = findStudent(studentId);
        Course c = findCourse(courseCode);
        Enrollment e = findEnrollment(s, c);
        if (e == null) throw new InvalidInputException(s.getName() + " is not enrolled in " + c.getCode() + ".");
        return e;
    }

    public Enrollment findEnrollment(Student s, Course c) {
        for (Enrollment e : s.getEnrollments()) if (e.getCourse() == c) return e;
        return null;
    }

    public List<Enrollment> getEnrollments() { return java.util.Collections.unmodifiableList(enrollments); }

    // =====================================================================
    // Reports
    // =====================================================================
    /** Average GPA of students who have at least one result, or 0. */
    public double getAverageGPA() {
        double sum = 0;
        int n = 0;
        for (Student s : students.values()) if (s.getGradedCount() > 0) { sum += s.calculateGPA(); n++; }
        return n == 0 ? 0 : sum / n;
    }

    public double getTotalFees() {
        double sum = 0;
        for (Student s : students.values()) sum += s.calculateFee();   // polymorphism: each kind adds its own fee
        return sum;
    }

    /** Whole-university summary: students per program, courses per department, top students. */
    public String generateAcademicReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("UNIVERSITY ACADEMIC SUMMARY\n");
        sb.append("==============================================================\n");
        sb.append(String.format(Locale.US, "Students  : %d    Courses: %d    Enrollments: %d%n", students.size(), courses.size(), enrollments.size()));
        sb.append(String.format(Locale.US, "Average GPA (students with results): %.2f%n", getAverageGPA()));
        sb.append(String.format(Locale.US, "Fees this semester: BDT %,.0f%n", getTotalFees()));
        sb.append("\nStudents by program\n--------------------------------------------------------------\n");
        Map<String, int[]> byProgram = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Student s : students.values()) {
            int[] c = byProgram.computeIfAbsent(s.getProgram(), k -> new int[2]);
            c[s instanceof PostgraduateStudent ? 1 : 0]++;
        }
        for (Map.Entry<String, int[]> e : byProgram.entrySet())
            sb.append(String.format("%-34s UG %2d   PG %2d%n", cut(e.getKey(), 34), e.getValue()[0], e.getValue()[1]));
        if (byProgram.isEmpty()) sb.append("(no students yet)\n");
        sb.append("\nCourses by department\n--------------------------------------------------------------\n");
        for (Department d : getDepartments()) {
            sb.append(d.getName()).append('\n');
            for (Course c : d.getCourses()) {
                double avg = c.getAverageMarks();
                sb.append(String.format(Locale.US, "  %-8s %-28s %2d/%-3d %s%n", c.getCode(), cut(c.getTitle(), 28),
                        c.getEnrolledCount(), c.getCapacity(), avg < 0 ? "no marks" : String.format(Locale.US, "avg %.1f", avg)));
            }
        }
        if (departments.isEmpty()) sb.append("(no courses yet)\n");
        sb.append("\nTop students by GPA\n--------------------------------------------------------------\n");
        List<Student> ranked = new ArrayList<>();
        for (Student s : students.values()) if (s.getGradedCount() > 0) ranked.add(s);
        ranked.sort((a, b) -> Double.compare(b.calculateGPA(), a.calculateGPA()));
        for (int i = 0; i < Math.min(5, ranked.size()); i++) {
            Student s = ranked.get(i);
            sb.append(String.format(Locale.US, "%d. %-8s %-26s %.2f%n", i + 1, s.getId(), cut(s.getName(), 26), s.calculateGPA()));
        }
        if (ranked.isEmpty()) sb.append("(no results yet)\n");
        return sb.toString();
    }

    private static String cut(String s, int n) { return s.length() <= n ? s : s.substring(0, n - 1) + "."; }

    // =====================================================================
    // Whole-data operations (used by FileManager and the demo)
    // =====================================================================
    public void clearAll() {
        students.clear();
        courses.clear();
        enrollments.clear();
        departments.clear();
        changed();
    }

    public Collection<Student> studentValues() { return students.values(); }

    /** Adds a student read from a file, skipping the checks a user's typing needs. */
    void putLoadedStudent(Student s) { students.put(s.getId(), s); }

    void putLoadedCourse(Course c) {
        courses.put(c.getCode(), c);
        departmentNamed(c.getDepartment()).addCourse(c);
    }

    void putLoadedEnrollment(Enrollment e) {
        e.attach();
        enrollments.add(e);
    }

    void notifyLoaded() { changed(); }

    // =====================================================================
    // validation helpers
    // =====================================================================
    static String clean(String s) { return s == null ? "" : s.trim().replace('|', '/'); }

    private static String required(String s, String what) throws InvalidInputException {
        String v = clean(s);
        if (v.isEmpty()) throw new InvalidInputException(what + " can't be empty.");
        if (v.length() > 80) throw new InvalidInputException(what + " is too long (80 characters at most).");
        return v;
    }

    private static void checkId(String id, String what) throws InvalidInputException {
        if (id.isEmpty()) throw new InvalidInputException(what + " can't be empty.");
        if (!ID.matcher(id).matches()) throw new InvalidInputException(what + " should be 2 to 12 letters or digits, like S001 or CSC1101.");
    }

    private static String checkEmail(String email) throws InvalidInputException {
        String e = clean(email).toLowerCase(Locale.ROOT);
        if (e.isEmpty()) throw new InvalidInputException("Email can't be empty.");
        if (!EMAIL.matcher(e).matches()) throw new InvalidInputException("\"" + e + "\" is not a valid email address.");
        return e;
    }

    private static void checkCredits(int credits) throws InvalidInputException {
        if (credits < 1 || credits > 6) throw new InvalidInputException("Credit hours must be 1 to 6.");
    }

    private static void checkCapacity(int capacity, int enrolled) throws InvalidInputException {
        if (capacity < 1 || capacity > 500) throw new InvalidInputException("Capacity must be 1 to 500 seats.");
        if (capacity < enrolled) throw new InvalidInputException("Capacity can't be below the " + enrolled + " students already enrolled.");
    }

    /** "S2" before "S10". */
    static int naturalCompare(String a, String b) {
        String pa = a.replaceAll("\\d+$", ""), pb = b.replaceAll("\\d+$", "");
        if (pa.equals(pb) && a.length() != b.length() && a.substring(pa.length()).matches("\\d+") && b.substring(pb.length()).matches("\\d+"))
            return Long.compare(Long.parseLong(a.substring(pa.length())), Long.parseLong(b.substring(pb.length())));
        return a.compareTo(b);
    }
}
