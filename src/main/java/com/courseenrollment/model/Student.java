package com.courseenrollment.model;

import java.util.*;
import java.time.LocalDateTime;
import java.io.Serializable;

public class Student extends User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String studentId;
    private String major;
    private int yearLevel;
    private List<Course> enrolledCourses;
    private Map<Course, Double> grades;
    private double gpa;
    private int totalCredits;
    private EmergencyContact emergencyContact;
    private StudySchedule studySchedule;
    private Map<String, Double> courseGrades; // CourseId -> Grade
    private byte[] profilePicture;
    private List<EmergencyContact> emergencyContacts;
    private Map<String, List<Assignment>> courseAssignments; // CourseId -> Assignments
    private Map<String, List<Exam>> courseExams; // CourseId -> Exams
    private List<Course> completedCourses;

    public Student(String username, String password, String email, String firstName, String lastName,
                  String studentId, String major, int yearLevel) {
        super(username, password, email, firstName, lastName, Role.STUDENT);
        this.studentId = studentId;
        this.major = major;
        this.yearLevel = yearLevel;
        this.enrolledCourses = new ArrayList<>();
        this.grades = new HashMap<>();
        this.courseGrades = new HashMap<>();
        this.emergencyContacts = new ArrayList<>();
        this.courseAssignments = new HashMap<>();
        this.courseExams = new HashMap<>();
        this.gpa = 0.0;
        this.totalCredits = 0;
        this.completedCourses = new ArrayList<>();
    }

    // Profile Management Methods
    public void updateProfilePicture(byte[] profilePicture) {
        this.profilePicture = profilePicture;
    }

    public void addEmergencyContact(EmergencyContact contact) {
        this.emergencyContacts.add(contact);
    }

    public void removeEmergencyContact(EmergencyContact contact) {
        this.emergencyContacts.remove(contact);
    }

    public List<EmergencyContact> getEmergencyContacts() {
        return new ArrayList<>(emergencyContacts);
    }

    // Academic Methods
    public void addCourseGrade(Course course, double grade) {
        courseGrades.put(course.getId(), grade);
        updateGPA();
    }

    public double getGPA() {
        return gpa;
    }

    private void updateGPA() {
        if (courseGrades.isEmpty()) {
            this.gpa = 0.0;
            return;
        }

        double totalPoints = 0.0;
        int totalCredits = 0;

        for (Map.Entry<String, Double> entry : courseGrades.entrySet()) {
            Course course = enrolledCourses.stream()
                .filter(c -> c.getId().equals(entry.getKey()))
                .findFirst()
                .orElse(null);

            if (course != null) {
                totalPoints += entry.getValue() * course.getCredits();
                totalCredits += course.getCredits();
            }
        }

        this.gpa = totalCredits > 0 ? totalPoints / totalCredits : 0.0;
        this.totalCredits = totalCredits;
    }

    public void addAssignment(Course course, Assignment assignment) {
        courseAssignments.computeIfAbsent(course.getId(), k -> new ArrayList<>()).add(assignment);
    }

    public void addExam(Course course, Exam exam) {
        courseExams.computeIfAbsent(course.getId(), k -> new ArrayList<>()).add(exam);
    }

    public List<Assignment> getCourseAssignments(Course course) {
        return new ArrayList<>(courseAssignments.getOrDefault(course.getId(), new ArrayList<>()));
    }

    public List<Exam> getCourseExams(Course course) {
        return new ArrayList<>(courseExams.getOrDefault(course.getId(), new ArrayList<>()));
    }

    public StudySchedule getStudySchedule() {
        return studySchedule;
    }

    // Existing methods
    public String getStudentId() {
        return studentId;
    }

    public String getMajor() {
        return major;
    }

    public int getYearLevel() {
        return yearLevel;
    }

    public String getName() {
        return getFirstName() + " " + getLastName();
    }

    public List<Course> getEnrolledCourses() {
        return new ArrayList<>(enrolledCourses);
    }

    public void enrollInCourse(Course course) {
        if (!enrolledCourses.contains(course)) {
        enrolledCourses.add(course);
        }
        totalCredits += course.getCredits();
    }

    public void dropCourse(Course course) {
        if (enrolledCourses.remove(course)) {
            totalCredits -= course.getCredits();
            grades.remove(course);
            recalculateGPA();
        }
    }

    public void setGrade(Course course, double grade) {
        if (enrolledCourses.contains(course)) {
            grades.put(course, grade);
        }
    }

    public Double getGrade(Course course) {
        return grades.get(course);
    }

    public int getTotalCredits() {
        return totalCredits;
    }

    private void recalculateGPA() {
        if (grades.isEmpty()) {
            gpa = 0.0;
            return;
        }

        double totalPoints = 0.0;
        int totalCredits = 0;

        for (Map.Entry<Course, Double> entry : grades.entrySet()) {
            Course course = entry.getKey();
            Double grade = entry.getValue();
            totalPoints += grade * course.getCredits();
            totalCredits += course.getCredits();
        }

        gpa = totalPoints / totalCredits;
    }

    public void setEmergencyContact(EmergencyContact contact) {
        this.emergencyContact = contact;
    }

    public EmergencyContact getEmergencyContact() {
        return emergencyContact;
    }

    public void setStudySchedule(StudySchedule schedule) {
        this.studySchedule = schedule;
    }

    public double getGpa() {
        return gpa;
    }

    public Map<Course, Double> getGrades() {
        return new HashMap<>(grades);
    }

    public void addCompletedCourse(Course course) {
        completedCourses.add(course);
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public double getCourseGrade(Course course) {
        return courseGrades.getOrDefault(course.getId(), 0.0);
    }

    @Override
    public String toString() {
        return String.format("Student{id=%s, name=%s %s, major=%s}",
                           studentId, getFirstName(), getLastName(), major);
    }
} 