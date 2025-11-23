import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class CCRM {
    private static final Scanner sc = new Scanner(System.in);
    private static final Map<String, Student> students = new HashMap<>();
    private static final Map<String, Course> courses = new HashMap<>();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n--- Campus Course & Records Manager ---");
            System.out.println("1. Add Student");
            System.out.println("2. List Students");
            System.out.println("3. Add Course");
            System.out.println("4. List Courses");
            System.out.println("5. Enroll Student");
            System.out.println("6. Record Grade");
            System.out.println("7. Print Transcript");
            System.out.println("8. Backup Data");
            System.out.println("9. Exit");
            System.out.print("Choose option: ");
            int ch = Integer.parseInt(sc.nextLine());
            switch (ch) {
                case 1 -> addStudent();
                case 2 -> listStudents();
                case 3 -> addCourse();
                case 4 -> listCourses();
                case 5 -> enrollStudent();
                case 6 -> recordGrade();
                case 7 -> printTranscript();
                case 8 -> backupData();
                case 9 -> { System.out.println("Goodbye!"); return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void addStudent() {
        System.out.print("Reg No: "); String reg = sc.nextLine();
        System.out.print("Full Name: "); String name = sc.nextLine();
        System.out.print("Email: "); String email = sc.nextLine();
        Student s = new Student(UUID.randomUUID().toString(), reg, name, email, LocalDate.now());
        students.put(reg, s);
        System.out.println("Student added.");
    }

    private static void listStudents() {
        students.values().forEach(System.out::println);
    }

    private static void addCourse() {
        System.out.print("Code: "); String code = sc.nextLine();
        System.out.print("Title: "); String title = sc.nextLine();
        System.out.print("Credits: "); int credits = Integer.parseInt(sc.nextLine());
        System.out.print("Instructor: "); String inst = sc.nextLine();
        Course c = new Course(code, title, credits, inst, Semester.SPRING, "CSE");
        courses.put(code, c);
        System.out.println("Course added.");
    }

    private static void listCourses() {
        courses.values().forEach(System.out::println);
    }

    private static void enrollStudent() {
        System.out.print("Reg No: "); String reg = sc.nextLine();
        System.out.print("Course Code: "); String code = sc.nextLine();
        Student s = students.get(reg);
        Course c = courses.get(code);
        if (s != null && c != null) {
            s.enroll(c);
            System.out.println("Enrolled.");
        } else {
            System.out.println("Student or Course not found.");
        }
    }

    private static void recordGrade() {
        System.out.print("Reg No: "); String reg = sc.nextLine();
        System.out.print("Course Code: "); String code = sc.nextLine();
        System.out.print("Grade (S/A/B/C/D/F): "); String grade = sc.nextLine();
        Student s = students.get(reg);
        if (s != null) {
            s.recordGrade(code, Grade.valueOf(grade));
            System.out.println("Grade recorded.");
        }
    }

    private static void printTranscript() {
        System.out.print("Reg No: "); String reg = sc.nextLine();
        Student s = students.get(reg);
        if (s != null) {
            System.out.println(s.transcript());
        }
    }

    private static void backupData() {
        Path backupDir = Paths.get("backup_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE));
        try {
            if (!Files.exists(backupDir)) Files.createDirectory(backupDir);
            Files.writeString(backupDir.resolve("students.txt"),
                    students.values().stream().map(Student::toString).collect(Collectors.joining("\n")));
            Files.writeString(backupDir.resolve("courses.txt"),
                    courses.values().stream().map(Course::toString).collect(Collectors.joining("\n")));
            System.out.println("Backup done at " + backupDir.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Backup failed: " + e.getMessage());
        }
    }
}

abstract class Person {
    protected String id, fullName, email;
    protected LocalDate createdAt;
    public Person(String id, String fullName, String email, LocalDate createdAt) {
        this.id = id; this.fullName = fullName; this.email = email; this.createdAt = createdAt;
    }
}

class Student extends Person {
    private String regNo;
    private boolean active = true;
    private Map<String, Grade> grades = new HashMap<>();
    private List<Course> enrolled = new ArrayList<>();

    public Student(String id, String regNo, String fullName, String email, LocalDate createdAt) {
        super(id, fullName, email, createdAt);
        this.regNo = regNo;
    }

    public void enroll(Course c) { enrolled.add(c); }
    public void recordGrade(String code, Grade g) { grades.put(code, g); }

    public String transcript() {
        StringBuilder sb = new StringBuilder("Transcript for " + fullName + " (" + regNo + ")\n");
        double totalPoints = 0; int totalCredits = 0;
        for (Course c : enrolled) {
            Grade g = grades.getOrDefault(c.code, Grade.F);
            sb.append(c.code).append(" - ").append(c.title).append(": ").append(g).append("\n");
            totalPoints += g.points * c.credits;
            totalCredits += c.credits;
        }
        sb.append("GPA: ").append(totalCredits > 0 ? totalPoints / totalCredits : 0);
        return sb.toString();
    }

    public String toString() { return regNo + " | " + fullName + " | " + email; }
}

class Course {
    String code, title, instructor, department;
    int credits; Semester sem;
    public Course(String code, String title, int credits, String instructor, Semester sem, String dept) {
        this.code = code; this.title = title; this.credits = credits; this.instructor = instructor; this.sem = sem; this.department = dept;
    }
    public String toString() { return code + " | " + title + " | " + instructor + " | " + credits + "cr"; }
}

enum Semester { SPRING, SUMMER, FALL }
enum Grade {
    S(10), A(9), B(8), C(7), D(6), F(0);
    int points; Grade(int p){ points=p; }
}