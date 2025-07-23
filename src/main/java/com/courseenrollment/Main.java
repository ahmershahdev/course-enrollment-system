/*
 * ╔════════════════════════════════════════════════════════════════════════════╗
 * ║                    Online Course Enrollment System                         ║
 * ║                                                                            ║
 * ║                Copyright  2025 - All Rights Reserved                       ║
 * ║                                                                            ║
 * ║                     Created by: Syed Ahmer Shah                            ║
 * ║                                                                            ║
 * ║        A comprehensive system for managing course enrollments,             ║
 * ║        student registrations, and academic scheduling.                     ║
 * ║                                                                            ║
 * ╚════════════════════════════════════════════════════════════════════════════╝
 */

package com.courseenrollment;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.HashMap;

import com.courseenrollment.model.Admin;
import com.courseenrollment.model.Course;
import com.courseenrollment.model.Student;
import com.courseenrollment.model.User;
import com.courseenrollment.service.AuthenticationService;
import com.courseenrollment.service.CourseManagementService;
import com.courseenrollment.service.EnrollmentService;
import com.courseenrollment.service.StudentPortalService;
import com.courseenrollment.service.DataPersistenceService;

public class Main {
    private static AuthenticationService authService;
    private static CourseManagementService courseService;
    private static EnrollmentService enrollmentService;
    private static StudentPortalService studentPortal;
    private static DataPersistenceService dataPersistenceService;
    private static Scanner scanner;
    private static final int SESSION_TIMEOUT_MINUTES = 30;
    private static Map<String, Long> userLastActivity = new HashMap<>();
    private static final String DATA_DIR = "data";

    private static void cleanup() {
        if (scanner != null) {
            scanner.close();
        }
        // Save all data before exiting
        saveAllData();
        System.out.println("\nThank you for using the Online Course Enrollment System!");
    }

    private static boolean isValidEmail(String email) {
        // More comprehensive email validation
        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email != null && !email.trim().isEmpty() && email.matches(emailRegex);
    }

    private static boolean isValidPassword(String password) {
        // Check length
        if (password.length() < 8) return false;
        
        // Check for at least one uppercase letter
        if (!password.matches(".*[A-Z].*")) return false;
        
        // Check for at least one lowercase letter
        if (!password.matches(".*[a-z].*")) return false;
        
        // Check for at least one number
        if (!password.matches(".*\\d.*")) return false;
        
        // Check for at least one special character
        if (!password.matches(".*[!@#$%^&*()\\-_=+\\[\\]{};:'\",.<>/?].*")) return false;
        
        return true;
    }

    private static boolean isValidStudentId(String studentId) {
        return studentId != null && studentId.matches("^S\\d{6}$");
    }

    private static String generateStudentId() {
        String studentId;
        do {
            studentId = "S" + String.format("%06d", (int)(Math.random() * 1000000));
        } while (!isValidStudentId(studentId) || authService.isStudentIdRegistered(studentId));
        return studentId;
    }

    private static void displayCopyrightNotice() {
        String[] lines = {
            "╔═════════════════════════════════════════════════════════════════════════╗",
            "║                   Online Course Enrollment System                       ║",
            "║                                                                         ║",
            "║                Copyright 2025 - All Rights Reserved                     ║",
            "║                                                                         ║",
            "║                    Created by: Syed Ahmer Shah                          ║",
            "║                                                                         ║",
            "║        A comprehensive system for managing course enrollments,          ║",
            "║        student registrations, and academic scheduling.                  ║",
            "║                                                                         ║",
            "╚═════════════════════════════════════════════════════════════════════════╝"
        };
        
        for (String line : lines) {
            System.out.println(line);
        }
        System.out.println();
    }

    public static void main(String[] args) {
        initializeServices();
        scanner = new Scanner(System.in);
        
        // Add shutdown hook for cleanup and data saving
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            cleanup();
            saveAllData(); // Save data on unexpected shutdown too
        }));
        
        while (true) {
            displayCopyrightNotice();
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
        
            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
                
                switch (choice) {
                    case 1:
                        handleLogin();
                        break;
                    case 2:
                        handleRegistration();
                        saveAllData(); // Save data after registration
                        break;
                    case 3:
                        System.out.println("Goodbye!");
                        cleanup();
                        return;
                    default:
                        System.out.println("Invalid option. Please enter 1, 2, or 3.");
                }
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine(); // Clear the invalid input
            } catch (Exception e) {
                System.out.println("An error occurred: " + e.getMessage());
                scanner.nextLine(); // Clear any bad input
            }
        }
    }

    private static void initializeServices() {
        courseService = new CourseManagementService();
        authService = new AuthenticationService();
        enrollmentService = new EnrollmentService(courseService);
        studentPortal = new StudentPortalService(enrollmentService, courseService);
        dataPersistenceService = new DataPersistenceService(DATA_DIR, courseService, authService);
        
        // Load saved data first
        loadSavedData();
        
        // Start session cleanup thread
        startSessionCleanupThread();
        
        // Add some sample courses if none exist
        if (courseService.getAllCourses().isEmpty()) {
            createSampleCourses();
        }
    }

    private static void loadSavedData() {
        // Load users
        List<User> users = dataPersistenceService.loadUsers();
        for (User user : users) {
            try {
                authService.registerUser(user);
            } catch (IllegalArgumentException e) {
                System.err.println("Error loading user: " + e.getMessage());
            }
        }

        // Load courses
        List<Course> courses = dataPersistenceService.loadCourses();
        for (Course course : courses) {
            courseService.addCourse(course);
        }

        // Load enrollments
        Map<String, List<String>> enrollments = dataPersistenceService.loadEnrollments();
        for (Map.Entry<String, List<String>> entry : enrollments.entrySet()) {
            String studentId = entry.getKey();
            List<String> courseIds = entry.getValue();
            for (String courseId : courseIds) {
                Student student = findStudentById(studentId);
                if (student != null) {
                    enrollmentService.enrollStudent(student, courseId);
                }
            }
        }
    }

    private static Student findStudentById(String studentId) {
        return authService.getAllStudents().stream()
                .filter(s -> s.getStudentId().equals(studentId))
                .findFirst()
                .orElse(null);
    }

    private static void saveAllData() {
        dataPersistenceService.saveUsers(authService.getAllUsers());
        dataPersistenceService.saveCourses(courseService.getAllCourses());
        
        // Save enrollments
        Map<String, List<String>> enrollments = new HashMap<>();
        for (Student student : authService.getAllStudents()) {
            List<Course> courses = enrollmentService.getEnrolledCourses(student);
            if (!courses.isEmpty()) {
                enrollments.put(student.getStudentId(), 
                    courses.stream().map(Course::getId).collect(Collectors.toList()));
            }
        }
        dataPersistenceService.saveEnrollments(enrollments);
    }

    private static void startSessionCleanupThread() {
        Thread cleanupThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(60000); // Check every minute
                    cleanupInactiveSessions();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        cleanupThread.setDaemon(true);
        cleanupThread.start();
    }

    private static void cleanupInactiveSessions() {
        long currentTime = System.currentTimeMillis();
        userLastActivity.entrySet().removeIf(entry ->
            (currentTime - entry.getValue()) > (SESSION_TIMEOUT_MINUTES * 60 * 1000));
    }

    private static void updateUserActivity(String username) {
        userLastActivity.put(username, System.currentTimeMillis());
    }

    private static boolean isSessionValid(String username) {
        Long lastActivity = userLastActivity.get(username);
        if (lastActivity == null) {
            return false;
        }
        long currentTime = System.currentTimeMillis();
        return (currentTime - lastActivity) <= (SESSION_TIMEOUT_MINUTES * 60 * 1000);
    }

    private static void handleLogin() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = authService.login(username, password);
        if (user != null) {
            updateUserActivity(username);
            if (user instanceof Student) {
                handleStudentMenu((Student) user);
            } else if (user instanceof Admin) {
                handleAdminMenu((Admin) user);
            }
        } else {
            System.out.println("Invalid credentials. Please try again.");
        }
    }

    private static void handleRegistration() {
            // Get first name
            System.out.print("First Name: ");
            String firstName = scanner.nextLine().trim();
            if (firstName.isEmpty()) {
                System.out.println("First name cannot be empty.");
                return;
            }

            // Get last name
            System.out.print("Last Name: ");
            String lastName = scanner.nextLine().trim();
            if (lastName.isEmpty()) {
                System.out.println("Last name cannot be empty.");
                return;
            }

            // Get and validate username
            System.out.print("Username (minimum 3 characters): ");
            String username = scanner.nextLine().trim();
            if (username.length() < 3) {
                System.out.println("Username must be at least 3 characters long.");
                return;
            }
            if (authService.isUsernameRegistered(username)) {
                System.out.println("Username is already taken. Please try a different username.");
                return;
            }

            // Get and validate email
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            if (!isValidEmail(email)) {
                System.out.println("Please enter a valid email address.");
                return;
            }
            if (authService.isEmailRegistered(email)) {
                System.out.println("Email is already registered. Please use a different email.");
                return;
            }

            // Get and validate password
            System.out.print("Password (minimum 8 characters, must include uppercase, lowercase, number, and special character): ");
            String password = scanner.nextLine();
            if (!isValidPassword(password)) {
                System.out.println("Password must be at least 8 characters long and contain:");
                System.out.println("- At least one uppercase letter");
                System.out.println("- At least one lowercase letter");
                System.out.println("- At least one number");
                System.out.println("- At least one special character (!@#$%^&*()-_=+[]{};:'\",.<>/?)");
                return;
            }

            // Generate a unique student ID
            String studentId = generateStudentId();
            
            // Default values for major and year level
            String major = "Undeclared";
            int yearLevel = 1;
        
            Student student = new Student(username, password, email, firstName, lastName, studentId, major, yearLevel);
            try {
                authService.registerUser(student);
                System.out.println("\nRegistration successful!");
                System.out.println("Your Student ID is: " + studentId);
                System.out.println("Please login with your username and password.");
            } catch (IllegalArgumentException e) {
                System.out.println("Registration failed: " + e.getMessage());
            }
    }

    private static void handleStudentMenu(Student student) {
        while (true) {
            if (!isSessionValid(student.getUsername())) {
                System.out.println("\nSession expired. Please login again.");
                return;
            }
            updateUserActivity(student.getUsername());

            System.out.println("\nStudent Menu");
            System.out.println("1. View Available Courses");
            System.out.println("2. View My Courses");
            System.out.println("3. Enroll in Course");
            System.out.println("4. Drop Course");
            System.out.println("5. View Schedule");
            System.out.println("6. Logout");
            System.out.print("Choose an option: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline

                switch (choice) {
                    case 1:
                        displayAvailableCourses();
                        break;
                    case 2:
                        displayEnrolledCourses(student);
                        break;
                    case 3:
                        handleCourseEnrollment(student);
                        saveAllData(); // Save after enrollment
                        break;
                    case 4:
                        handleCourseDrop(student);
                        saveAllData(); // Save after dropping
                        break;
                    case 5:
                        displaySchedule(student);
                        break;
                    case 6:
                        saveAllData(); // Save before logout
                        return;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine(); // Clear the invalid input
            }
        }
    }

    private static void handleAdminMenu(Admin admin) {
        while (true) {
            if (!isSessionValid(admin.getUsername())) {
                System.out.println("\nSession expired. Please login again.");
                return;
            }
            updateUserActivity(admin.getUsername());

            System.out.println("\nAdmin Menu");
            System.out.println("1. Add Course");
            System.out.println("2. Remove Course");
            System.out.println("3. View All Courses");
            System.out.println("4. Logout");
            System.out.print("Choose an option: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline

                switch (choice) {
                    case 1:
                        handleAddCourse();
                        saveAllData(); // Save after adding course
                        break;
                    case 2:
                        handleRemoveCourse();
                        saveAllData(); // Save after removing course
                        break;
                    case 3:
                        displayAllCourses();
                        break;
                    case 4:
                        saveAllData(); // Save before logout
                        return;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine(); // Clear the invalid input
            }
        }
    }

    private static void displayAvailableCourses() {
        List<Course> courses = studentPortal.getAvailableCourses();
        System.out.println("\nAvailable Courses:");
        for (Course course : courses) {
            System.out.printf("%s: %s (%d credits, %d/%d enrolled)\n",
                course.getId(),
                course.getName(),
                course.getCredits(),
                course.getCurrentEnrollment(),
                course.getMaxEnrollment());
        }
    }

    private static void displayEnrolledCourses(Student student) {
        List<Course> courses = studentPortal.getEnrolledCourses(student);
        if (courses.isEmpty()) {
            System.out.println("You are not enrolled in any courses.");
            return;
        }

        System.out.println("\nYour Courses:");
        for (Course course : courses) {
            System.out.printf("%s: %s (%d credits)\n",
                course.getId(),
                course.getName(),
                course.getCredits());
        }
    }

    private static void handleCourseEnrollment(Student student) {
        displayAvailableCourses();
        System.out.print("\nEnter course ID to enroll: ");
        String courseId = scanner.nextLine();
            
        if (enrollmentService.enrollStudent(student, courseId)) {
            System.out.println("Successfully enrolled in course.");
        } else {
            System.out.println("Failed to enroll in course. Please check the course ID and try again.");
        }
    }

    private static void handleCourseDrop(Student student) {
        displayEnrolledCourses(student);
        if (studentPortal.getEnrolledCourses(student).isEmpty()) {
            return;
        }

        System.out.print("\nEnter course ID to drop: ");
        String courseId = scanner.nextLine();
            
        if (enrollmentService.dropCourse(student, courseId)) {
            System.out.println("Course dropped successfully.");
        } else {
            System.out.println("Failed to drop course. Please check the course ID.");
        }
    }

    private static void displaySchedule(Student student) {
        System.out.println("\nYour Schedule:");
        System.out.println(studentPortal.getStudentSchedule(student));
    }

    private static void handleAddCourse() {
        System.out.print("Course Name: ");
        String name = scanner.nextLine();
        System.out.print("Description: ");
        String description = scanner.nextLine();
        System.out.print("Major: ");
        String major = scanner.nextLine();
        System.out.print("Level (e.g., 101): ");
        int level = scanner.nextInt();
        System.out.print("Credits: ");
        int credits = scanner.nextInt();
        System.out.print("Maximum Enrollment: ");
        int maxEnrollment = scanner.nextInt();
        scanner.nextLine(); // consume newline
        System.out.print("Instructor: ");
        String instructor = scanner.nextLine();
        
        Course course = courseService.createCourse(name, description, major, level, credits, maxEnrollment, instructor);
        if (course != null) {
            System.out.println("Course added successfully with ID: " + course.getId());
            
            // Add schedule
            while (true) {
                System.out.print("Add class time? (y/n): ");
                String answer = scanner.nextLine().toLowerCase();
                if (!answer.equals("y")) break;
                
                System.out.print("Day (1-7, where 1 is Monday): ");
                int day = scanner.nextInt();
                System.out.print("Start hour (0-23): ");
                int hour = scanner.nextInt();
                System.out.print("Start minute (0-59): ");
                int minute = scanner.nextInt();
                scanner.nextLine(); // consume newline
                System.out.print("Location: ");
                String location = scanner.nextLine();
                
                course.setSchedule(
                    DayOfWeek.of(day),
                    LocalTime.of(hour, minute),
                    Duration.ofHours(1),
                    location
                );
                System.out.println("Class time added.");
            }
        } else {
            System.out.println("Failed to add course.");
        }
    }

    private static void handleRemoveCourse() {
        displayAllCourses();
        System.out.print("\nEnter course ID to remove: ");
        String courseId = scanner.nextLine();
        
        if (courseService.deleteCourse(courseId)) {
            System.out.println("Course removed successfully.");
        } else {
            System.out.println("Failed to remove course. Please check the course ID.");
        }
    }

    private static void displayAllCourses() {
        List<Course> courses = courseService.getAllCourses();
        System.out.println("\nAll Courses:");
        for (Course course : courses) {
            System.out.printf("%s: %s (%d credits, %d/%d enrolled)\n",
                course.getId(),
                course.getName(),
                course.getCredits(),
                course.getCurrentEnrollment(),
                course.getMaxEnrollment());
        }
    }

    private static void createSampleCourses() {
        // Create sample courses
        Course math101 = courseService.createCourse(
            "Math 101", 
            "Introduction to Calculus", 
            "MATH", 
            101, 
            3, 
            30, 
            "Dr. Smith"
        );
        math101.setSchedule(DayOfWeek.MONDAY, LocalTime.of(9, 0), Duration.ofHours(1), "Room 101");
        math101.setSchedule(DayOfWeek.WEDNESDAY, LocalTime.of(9, 0), Duration.ofHours(1), "Room 101");

        Course cs101 = courseService.createCourse(
            "CS 101", 
            "Introduction to Programming", 
            "COMP", 
            101, 
            4, 
            25, 
            "Dr. Johnson"
        );
        cs101.setSchedule(DayOfWeek.TUESDAY, LocalTime.of(10, 30), Duration.ofHours(1), "Lab 201");
        cs101.setSchedule(DayOfWeek.THURSDAY, LocalTime.of(10, 30), Duration.ofHours(1), "Lab 201");

        Course eng101 = courseService.createCourse(
            "ENG 101", 
            "English Composition", 
            "ENGL", 
            101, 
            3, 
            35, 
            "Prof. Williams"
        );
        eng101.setSchedule(DayOfWeek.MONDAY, LocalTime.of(13, 0), Duration.ofHours(1), "Room 305");
        eng101.setSchedule(DayOfWeek.WEDNESDAY, LocalTime.of(13, 0), Duration.ofHours(1), "Room 305");
    }
} 