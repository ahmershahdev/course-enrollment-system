package com.courseenrollment.service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import com.courseenrollment.model.Admin;
import com.courseenrollment.model.Course;
import com.courseenrollment.model.Student;
import com.courseenrollment.model.User;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.courseenrollment.model.Admin;
import com.courseenrollment.model.Course;
import com.courseenrollment.model.Student;
import com.courseenrollment.model.User;

public class DataPersistenceService {
    private static final Logger logger = LoggerFactory.getLogger(DataPersistenceService.class);
    private static final String BACKUP_DIR = "backups";
    private static final String USERS_FILE = "users.dat";
    private static final String COURSES_FILE = "courses.dat";
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final String DATA_DIR = "data";
    private static final String ENROLLMENTS_FILE = DATA_DIR + "/enrollments.csv";

    private final AuthenticationService authService;
    private final CourseManagementService courseService;
    private final String backupDirectory;

    public DataPersistenceService(String backupDirectory, 
                                CourseManagementService courseService,
                                AuthenticationService authService) {
        this.backupDirectory = backupDirectory;
        this.courseService = courseService;
        this.authService = authService;
        initializeDirectories();
    }

    private void initializeDirectories() {
        try {
            Files.createDirectories(Paths.get(BACKUP_DIR));
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            logger.error("Failed to create directories", e);
        }
    }

    public String createBackup() {
        String timestamp = LocalDateTime.now().format(dateFormatter);
        String backupDir = BACKUP_DIR + File.separator + "backup_" + timestamp;

        try {
            Files.createDirectories(Paths.get(backupDir));

            // Backup users
            List<User> users = new ArrayList<>();
            users.addAll(authService.getAllStudents());
            users.addAll(authService.getAllAdmins());
            saveUsers(users, backupDir + File.separator + USERS_FILE);

            // Backup courses
            List<Course> courses = courseService.getAllCourses();
            saveCourses(courses, backupDir + File.separator + COURSES_FILE);

            return "Backup created successfully at: " + backupDir;
        } catch (IOException e) {
            return "Failed to create backup: " + e.getMessage();
        }
    }

    public String restoreBackup(String backupDir) {
        try {
            // Restore users
            List<User> users = loadUsers(backupDir + File.separator + USERS_FILE);
            authService.clearAllUsers();
            for (User user : users) {
                if (user instanceof Student) {
                    authService.registerUser((Student) user);
                } else if (user instanceof Admin) {
                    authService.registerUser((Admin) user);
                }
            }

            // Restore courses
            List<Course> courses = loadCourses(backupDir + File.separator + COURSES_FILE);
            courseService.clearAllCourses();
            for (Course course : courses) {
                courseService.addCourse(course);
            }

            return "Backup restored successfully from: " + backupDir;
        } catch (IOException | ClassNotFoundException e) {
            return "Failed to restore backup: " + e.getMessage();
        }
    }

    public List<String> listBackups() {
        try {
            return Files.list(Paths.get(BACKUP_DIR))
                .filter(Files::isDirectory)
                .map(Path::getFileName)
                .map(Path::toString)
                .sorted()
                .collect(Collectors.toList());
        } catch (IOException e) {
            logger.error("Failed to list backups", e);
            return new ArrayList<>();
        }
    }

    private void saveUsers(List<User> users, String filePath) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                Files.newOutputStream(Paths.get(filePath)))) {
            oos.writeObject(users);
        }
    }

    @SuppressWarnings("unchecked")
    private List<User> loadUsers(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(
                Files.newInputStream(Paths.get(filePath)))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?> list) {
                // Verify that all elements are User objects
                if (list.stream().allMatch(item -> item instanceof User)) {
                    return (List<User>) list;
                }
            }
            throw new ClassNotFoundException("Invalid user data format");
        }
    }

    private void saveCourses(List<Course> courses, String filePath) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                Files.newOutputStream(Paths.get(filePath)))) {
            oos.writeObject(courses);
        }
    }

    @SuppressWarnings("unchecked")
    private List<Course> loadCourses(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(
                Files.newInputStream(Paths.get(filePath)))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?> list) {
                // Verify that all elements are Course objects
                if (list.stream().allMatch(item -> item instanceof Course)) {
                    return (List<Course>) list;
                }
            }
            throw new ClassNotFoundException("Invalid course data format");
        }
    }

    public void saveUsers(Collection<User> users) {
        try {
            saveUsers(new ArrayList<>(users), DATA_DIR + File.separator + USERS_FILE);
        } catch (IOException e) {
            logger.error("Failed to save users", e);
        }
    }

    public List<User> loadUsers() {
        try {
            return loadUsers(DATA_DIR + File.separator + USERS_FILE);
        } catch (IOException | ClassNotFoundException e) {
            logger.error("Failed to load users", e);
            return new ArrayList<>();
        }
    }

    public void saveCourses(Collection<Course> courses) {
        try {
            saveCourses(new ArrayList<>(courses), DATA_DIR + File.separator + COURSES_FILE);
        } catch (IOException e) {
            logger.error("Failed to save courses", e);
        }
    }

    public List<Course> loadCourses() {
        try {
            return loadCourses(DATA_DIR + File.separator + COURSES_FILE);
        } catch (IOException | ClassNotFoundException e) {
            logger.error("Failed to load courses", e);
            return new ArrayList<>();
        }
    }

    public void saveEnrollments(Map<String, List<String>> studentEnrollments) {
        try (CSVPrinter printer = new CSVPrinter(
                Files.newBufferedWriter(Paths.get(ENROLLMENTS_FILE)), 
                CSVFormat.DEFAULT.withHeader("StudentId", "CourseIds"))) {
            for (Map.Entry<String, List<String>> entry : studentEnrollments.entrySet()) {
                printer.printRecord(entry.getKey(), String.join(",", entry.getValue()));
            }
        } catch (IOException e) {
            logger.error("Failed to save enrollments", e);
        }
    }

    public Map<String, List<String>> loadEnrollments() {
        Map<String, List<String>> enrollments = new HashMap<>();
        Path enrollmentsPath = Paths.get(ENROLLMENTS_FILE);
        
        if (!Files.exists(enrollmentsPath)) {
            return enrollments;
        }

        try (CSVParser parser = new CSVParser(
                Files.newBufferedReader(enrollmentsPath),
                CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            for (CSVRecord record : parser) {
                String studentId = record.get("StudentId");
                String[] courseIds = record.get("CourseIds").split(",");
                enrollments.put(studentId, Arrays.asList(courseIds));
            }
        } catch (IOException e) {
            logger.error("Failed to load enrollments", e);
        }
        return enrollments;
    }

    public void exportDataToCSV(String directory) {
        try {
            Files.createDirectories(Paths.get(directory));
            exportUsersToCSV(directory + File.separator + "users.csv");
            exportCoursesToCSV(directory + File.separator + "courses.csv");
            exportEnrollmentsToCSV(directory + File.separator + "enrollments.csv");
        } catch (IOException e) {
            logger.error("Failed to export data", e);
        }
    }

    private void exportUsersToCSV(String filePath) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(filePath));
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT
                .withHeader("Type", "ID", "Username", "FirstName", "LastName", "Email", "Major"))) {
            
            for (Student student : authService.getAllStudents()) {
                printer.printRecord("Student",
                    student.getStudentId(),
                    student.getUsername(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getEmail(),
                    student.getMajor());
            }
            
            for (Admin admin : authService.getAllAdmins()) {
                printer.printRecord("Admin",
                    admin.getAdminId(),
                    admin.getUsername(),
                    admin.getFirstName(),
                    admin.getLastName(),
                    admin.getEmail(),
                    admin.getDepartment());
            }
        }
    }

    private void exportCoursesToCSV(String filePath) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(filePath));
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT
                .withHeader("ID", "Name", "Description", "Major", "Level", "Credits", 
                          "Enrollment", "MaxEnrollment", "Instructor"))) {
            
            for (Course course : courseService.getAllCourses()) {
                printer.printRecord(
                    course.getId(),
                    course.getName(),
                    course.getDescription(),
                    course.getMajor(),
                    course.getLevel(),
                    course.getCredits(),
                    course.getCurrentEnrollment(),
                    course.getMaxEnrollment(),
                    course.getInstructor()
                );
            }
        }
    }

    private void exportEnrollmentsToCSV(String filePath) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(filePath));
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT
                .withHeader("StudentID", "CourseID", "Grade"))) {
            
            for (Student student : authService.getAllStudents()) {
                for (Course course : student.getEnrolledCourses()) {
                    printer.printRecord(
                        student.getStudentId(),
                        course.getId(),
                        String.format("%.2f", student.getCourseGrade(course))
                    );
                }
            }
        }
    }
}