package com.courseenrollment.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.courseenrollment.model.Admin;
import com.courseenrollment.model.Student;
import com.courseenrollment.model.User;

public class AuthenticationService {
    private final Map<String, User> users;
    private final Map<String, String> emailToUsername; // To track email-username associations
    private final Map<String, String> studentIdToUsername; // To track studentId-username associations
    private List<Student> students;
    private List<Admin> admins;

    public AuthenticationService() {
        this.users = new HashMap<>();
        this.emailToUsername = new HashMap<>();
        this.studentIdToUsername = new HashMap<>();
        this.students = new ArrayList<>();
        this.admins = new ArrayList<>();
        
        // Create default admin account
        Admin defaultAdmin = new Admin("admin", "admin123", "System", "Administrator", "admin@system.com", "IT");
        try {
            registerUser(defaultAdmin);
        } catch (IllegalArgumentException e) {
            // Ignore if admin already exists
        }
    }

    public void registerUser(User user) throws IllegalArgumentException {
        // Check for duplicate username
        if (users.containsKey(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Check for duplicate email
        if (emailToUsername.containsKey(user.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }

        // Check for duplicate student ID if it's a student
        if (user instanceof Student) {
            Student student = (Student) user;
            if (studentIdToUsername.containsKey(student.getStudentId())) {
                throw new IllegalArgumentException("Student ID already registered");
            }
            studentIdToUsername.put(student.getStudentId(), student.getUsername());
        }

        // Hash the password before storing
        String hashedPassword = hashPassword(user.getPassword());
        user.setPassword(hashedPassword);
        
        // Store user and email mapping
        users.put(user.getUsername(), user);
        emailToUsername.put(user.getEmail(), user.getUsername());

        if (user instanceof Student) {
            students.add((Student) user);
        } else if (user instanceof Admin) {
            admins.add((Admin) user);
        }
    }

    public User login(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(hashPassword(password))) {
            return user;
        }
        return null;
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public List<Admin> getAllAdmins() {
        return new ArrayList<>(admins);
    }

    public boolean changePassword(String username, String oldPassword, String newPassword) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(oldPassword)) {
            user.setPassword(newPassword);
            return true;
        }
        return false;
    }

    public User getUser(String username) {
        return users.get(username);
    }

    public boolean isAdmin(User user) {
        return user instanceof Admin;
    }

    public boolean isStudent(User user) {
        return user instanceof Student;
    }

    public boolean isEmailRegistered(String email) {
        return emailToUsername.containsKey(email);
    }

    public boolean isUsernameRegistered(String username) {
        return users.containsKey(username);
    }

    public boolean isStudentIdRegistered(String studentId) {
        return studentIdToUsername.containsKey(studentId);
    }

    public void clearAllUsersExceptAdmin() {
        // Create a temporary list of usernames to remove
        List<String> usersToRemove = users.values().stream()
            .filter(user -> user instanceof Student)
            .map(User::getUsername)
            .collect(Collectors.toList());

        // Remove all emails and student IDs associated with these users
        users.values().stream()
            .filter(user -> user instanceof Student)
            .forEach(user -> {
                emailToUsername.remove(user.getEmail());
                if (user instanceof Student) {
                    studentIdToUsername.remove(((Student) user).getStudentId());
                }
            });

        // Remove the users
        usersToRemove.forEach(username -> users.remove(username));
        students.clear();
    }

    public void clearAllUsers() {
        users.clear();
        emailToUsername.clear();
        studentIdToUsername.clear();
        students.clear();
        admins.clear();
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to hash password", e);
        }
    }

    public boolean register(User user) {
        if (users.containsKey(user.getUsername())) {
        return false;
    }
        users.put(user.getUsername(), user);
        return true;
    }

    public Collection<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }
} 