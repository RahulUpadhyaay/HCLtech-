import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// 1. Abstract Class: Person
abstract class Person {
    private String name;
    private int age;

    protected Person(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public abstract String getDetails();
}

// 2. Subclass: Student
class Student extends Person {
    private int studentId;
    private List<String> enrolledCourses;
    private static int studentCount = 0;

    public Student(String name, int age, int studentId) {
        super(name, age);
        this.studentId = studentId;
        this.enrolledCourses = new ArrayList<>();
        studentCount++;
    }

    public int getStudentId() {
        return studentId;
    }

    public void enrollCourse(String courseName) {
        if (!enrolledCourses.contains(courseName)) {
            enrolledCourses.add(courseName);
        }
    }

    public List<String> getEnrolledCourses() {
        return enrolledCourses;
    }

    public static int getStudentCount() {
        return studentCount;
    }

    @Override
    public String getDetails() {
        return "Student ID: " + studentId
                + ", Name: " + getName()
                + ", Age: " + getAge()
                + ", Courses: " + enrolledCourses.toString();
    }
}

// 4. Custom Exceptions
class InvalidAgeException extends Exception {
    public InvalidAgeException(String message) {
        super(message);
    }
}

class CourseFullException extends Exception {
    public CourseFullException(String message) {
        super(message);
    }
}

public class UniversityEnrollmentSystem {

    // 3. Nested Class: Course
    public static class Course {
        private String courseName;
        private int capacity;

        public Course(String courseName, int capacity) {
            this.courseName = courseName;
            this.capacity = capacity;
        }

        public String getCourseName() {
            return courseName;
        }

        public int getCapacity() {
            return capacity;
        }
    }

    // Update these to match your DB (PostgreSQL / MySQL) and driver
    private static final String DB_URL = "jdbc:mysql://localhost:3306/university_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // ADD <name> <age> <studentId>
    public void addStudent(String name, int age, int studentId) throws InvalidAgeException, SQLException {
        if (age < 18) {
            throw new InvalidAgeException("Invalid age");
        }

        Student student = new Student(name, age, studentId);
        String sql = "INSERT INTO students (student_id, name, age) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, student.getStudentId());
            stmt.setString(2, student.getName());
            stmt.setInt(3, student.getAge());
            stmt.executeUpdate();
            System.out.println("Student added successfully");
        }
    }

    // ENROLL <studentId> <courseName>
    public void enrollStudent(int studentId, String courseName) throws CourseFullException, SQLException {
        String getCapacitySql = "SELECT course_name, capacity FROM courses WHERE course_name = ?";
        String countEnrolledSql = "SELECT COUNT(*) AS enrolled_count FROM enrollments WHERE course_name = ?";
        String insertEnrollmentSql = "INSERT INTO enrollments (student_id, course_name) VALUES (?, ?)";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                Course course = null;
                try (PreparedStatement capStmt = conn.prepareStatement(getCapacitySql)) {
                    capStmt.setString(1, courseName);
                    try (ResultSet rs = capStmt.executeQuery()) {
                        if (rs.next()) {
                            course = new Course(rs.getString("course_name"), rs.getInt("capacity"));
                        }
                    }
                }

                if (course == null) {
                    conn.rollback();
                    System.out.println("Course not found");
                    return;
                }

                int currentCount = 0;
                try (PreparedStatement cntStmt = conn.prepareStatement(countEnrolledSql)) {
                    cntStmt.setString(1, courseName);
                    try (ResultSet rs = cntStmt.executeQuery()) {
                        if (rs.next()) {
                            currentCount = rs.getInt("enrolled_count");
                        }
                    }
                }

                if (currentCount >= course.getCapacity()) {
                    conn.rollback();
                    throw new CourseFullException("Course is full");
                }

                try (PreparedStatement insStmt = conn.prepareStatement(insertEnrollmentSql)) {
                    insStmt.setInt(1, studentId);
                    insStmt.setString(2, course.getCourseName());
                    insStmt.executeUpdate();
                }

                conn.commit();
                System.out.println("Enrolled successfully");
            } catch (SQLException | CourseFullException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // VIEW_ALL
    public void viewAllStudents() throws SQLException {
        String sql = """
                SELECT s.student_id, s.name, s.age, c.course_name
                FROM students s
                LEFT JOIN enrollments e ON s.student_id = e.student_id
                LEFT JOIN courses c ON e.course_name = c.course_name
                ORDER BY s.student_id, c.course_name
                """;

        Map<Integer, Student> studentMap = new LinkedHashMap<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("student_id");
                Student student = studentMap.get(id);
                if (student == null) {
                    student = new Student(rs.getString("name"), rs.getInt("age"), id);
                    studentMap.put(id, student);
                }
                String courseName = rs.getString("course_name");
                if (courseName != null) {
                    student.enrollCourse(courseName);
                }
            }
        }

        for (Student s : studentMap.values()) {
            System.out.println(s.getDetails());
        }
    }

    // DELETE <studentId>
    public void deleteStudent(int studentId) throws SQLException {
        String deleteEnrollmentsSql = "DELETE FROM enrollments WHERE student_id = ?";
        String deleteStudentSql = "DELETE FROM students WHERE student_id = ?";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement delEnrollStmt = conn.prepareStatement(deleteEnrollmentsSql)) {
                    delEnrollStmt.setInt(1, studentId);
                    delEnrollStmt.executeUpdate();
                }

                int rowsAffected;
                try (PreparedStatement delStudentStmt = conn.prepareStatement(deleteStudentSql)) {
                    delStudentStmt.setInt(1, studentId);
                    rowsAffected = delStudentStmt.executeUpdate();
                }

                conn.commit();

                if (rowsAffected > 0) {
                    System.out.println("Student deleted successfully");
                } else {
                    System.out.println("Student not found");
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static void main(String[] args) {
        UniversityEnrollmentSystem system = new UniversityEnrollmentSystem();
        Scanner scanner = new Scanner(System.in);

        if (!scanner.hasNextInt()) {
            scanner.close();
            return;
        }

        int n = scanner.nextInt();
        scanner.nextLine(); // consume newline

        for (int i = 0; i < n; i++) {
            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                i--;
                continue;
            }

            String[] parts = line.split("\\s+");
            String command = parts[0];

            try {
                switch (command) {
                    case "ADD" -> {
                        String name = parts[1];
                        int age = Integer.parseInt(parts[2]);
                        int studentId = Integer.parseInt(parts[3]);
                        system.addStudent(name, age, studentId);
                    }
                    case "ENROLL" -> {
                        int studentId = Integer.parseInt(parts[1]);
                        String courseName = parts[2];
                        system.enrollStudent(studentId, courseName);
                    }
                    case "VIEW_ALL" -> system.viewAllStudents();
                    case "DELETE" -> {
                        int studentId = Integer.parseInt(parts[1]);
                        system.deleteStudent(studentId);
                    }
                    default -> System.out.println("Invalid operation");
                }
            } catch (InvalidAgeException e) {
                System.out.println("Invalid age");
            } catch (CourseFullException e) {
                System.out.println("Course is full");
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }

        scanner.close();
    }
}