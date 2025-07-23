package com.courseenrollment.service;

import com.courseenrollment.model.*;
import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

public class ReportService {
    private final CourseManagementService courseService;
    private final AuthenticationService authService;
    private final EnrollmentService enrollmentService;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ReportService(CourseManagementService courseService, AuthenticationService authService, EnrollmentService enrollmentService) {
        this.courseService = courseService;
        this.authService = authService;
        this.enrollmentService = enrollmentService;
    }

    public String generateEnrollmentReport() {
        StringBuilder report = new StringBuilder();
        report.append("Enrollment Report - ").append(LocalDateTime.now()).append("\n\n");

        List<Course> allCourses = courseService.getAllCourses();
        report.append(String.format("Total Courses: %d\n\n", allCourses.size()));

        for (Course course : allCourses) {
            report.append(String.format("Course: %s (%s)\n", course.getName(), course.getId()));
            report.append(String.format("Enrollment: %d/%d\n", 
                course.getCurrentEnrollment(), course.getMaxEnrollment()));
            report.append(String.format("Availability: %s\n\n", 
                course.canEnroll() ? "Available" : "Full"));
        }

        return report.toString();
    }

    public String generateCourseReport(Course course) {
        StringBuilder report = new StringBuilder();
        report.append("Course Report - ").append(course.getName()).append("\n\n");

        report.append("Course Details:\n");
        report.append(String.format("ID: %s\n", course.getId()));
        report.append(String.format("Description: %s\n", course.getDescription()));
        report.append(String.format("Major: %s\n", course.getMajor()));
        report.append(String.format("Level: %d\n", course.getLevel()));
        report.append(String.format("Credits: %d\n", course.getCredits()));
        report.append(String.format("Instructor: %s\n", course.getInstructor()));
        report.append(String.format("Enrollment: %d/%d\n", 
            course.getCurrentEnrollment(), course.getMaxEnrollment()));

        report.append("\nSchedule:\n");
        Course.CourseSchedule schedule = course.getSchedule();
        Map<DayOfWeek, List<Course.CourseSchedule.TimeSlot>> sessions = schedule.getSessions();
        for (Map.Entry<DayOfWeek, List<Course.CourseSchedule.TimeSlot>> entry : sessions.entrySet()) {
            report.append(entry.getKey()).append(":\n");
            for (var timeSlot : entry.getValue()) {
                report.append(String.format("  %s - %s at %s\n",
                    timeSlot.getStartTime(),
                    timeSlot.getEndTime(),
                    timeSlot.getLocation()));
            }
        }

        return report.toString();
    }

    public String generateMajorReport(String major) {
        StringBuilder report = new StringBuilder();
        report.append("Major Report - ").append(major).append("\n\n");

        List<Course> majorCourses = courseService.getCoursesByMajor(major);
        report.append(String.format("Total Courses in %s: %d\n\n", major, majorCourses.size()));

        Map<Integer, List<Course>> coursesByLevel = new TreeMap<>();
        for (Course course : majorCourses) {
            coursesByLevel.computeIfAbsent(course.getLevel(), k -> new ArrayList<>()).add(course);
        }

        for (Map.Entry<Integer, List<Course>> entry : coursesByLevel.entrySet()) {
            report.append(String.format("Level %d Courses:\n", entry.getKey()));
            for (Course course : entry.getValue()) {
                report.append(String.format("  %s (%s) - %d credits\n",
                    course.getName(), course.getId(), course.getCredits()));
            }
            report.append("\n");
        }

        return report.toString();
    }

    public String generateStudentReport(Student student) {
        StringBuilder report = new StringBuilder();
        report.append("Student Report - ").append(student.getName()).append("\n\n");

        report.append("Student Details:\n");
        report.append(String.format("ID: %s\n", student.getStudentId()));
        report.append(String.format("Major: %s\n", student.getMajor()));
        report.append(String.format("Year Level: %d\n\n", student.getYearLevel()));

        List<Course> enrolledCourses = enrollmentService.getStudentEnrollments(student);
        report.append("Current Enrollments:\n");
        for (Course course : enrolledCourses) {
            Double grade = student.getGrade(course);
            report.append(String.format("  %s (%s) - %d credits%s\n",
                course.getName(), course.getId(), course.getCredits(),
                grade != null ? String.format(" - Grade: %.1f", grade) : ""));
        }

        return report.toString();
    }

    public String generateCoursePopularityReport() {
        List<Course> courses = courseService.getAllCourses();
        
        StringBuilder report = new StringBuilder();
        report.append("\n=== Course Popularity Report ===\n");
        report.append("Generated on: ").append(LocalDateTime.now().format(dateFormatter)).append("\n\n");
        
        // Sort courses by enrollment percentage
        courses.sort((c1, c2) -> {
            double p1 = (c1.getCurrentEnrollment() * 100.0) / c1.getMaxEnrollment();
            double p2 = (c2.getCurrentEnrollment() * 100.0) / c2.getMaxEnrollment();
            return Double.compare(p2, p1); // Descending order
        });
        
        for (Course course : courses) {
            double enrollmentPercentage = (course.getCurrentEnrollment() * 100.0) / course.getMaxEnrollment();
            report.append(String.format("Course: %s (%s)\n", course.getName(), course.getId()));
            report.append(String.format("Enrollment Rate: %.1f%%\n", enrollmentPercentage));
            report.append(String.format("Current Enrollment: %d/%d\n",
                course.getCurrentEnrollment(), course.getMaxEnrollment()));
            report.append("----------------------------------------\n");
        }
        
        return report.toString();
    }

    public String generateStudentProgressReport(Student student) {
        StringBuilder report = new StringBuilder();
        report.append("\n=== Student Progress Report ===\n");
        report.append("Generated on: ").append(LocalDateTime.now().format(dateFormatter)).append("\n\n");
        
        report.append(String.format("Student: %s %s (%s)\n",
            student.getFirstName(), student.getLastName(), student.getStudentId()));
        report.append(String.format("Major: %s\n", student.getMajor()));
        report.append(String.format("GPA: %.2f\n", student.getGpa()));
        report.append(String.format("Total Credits: %d\n\n", student.getTotalCredits()));
        
        List<Course> enrolledCourses = student.getEnrolledCourses();
        report.append("Enrolled Courses:\n");
        for (Course course : enrolledCourses) {
            report.append(String.format("- %s (%s)\n", course.getName(), course.getId()));
            report.append(String.format("  Credits: %d\n", course.getCredits()));
            report.append(String.format("  Grade: %.2f\n", student.getCourseGrade(course)));
            report.append("  ----------------------------------------\n");
        }
        
        return report.toString();
    }

    public String generateDepartmentReport(String major) {
        List<Course> courses = courseService.filterCoursesByMajor(major);
        List<Student> students = authService.getAllStudents().stream()
            .filter(s -> s.getMajor().equalsIgnoreCase(major))
            .collect(Collectors.toList());
        
        StringBuilder report = new StringBuilder();
        report.append("\n=== Department Report: ").append(major).append(" ===\n");
        report.append("Generated on: ").append(LocalDateTime.now().format(dateFormatter)).append("\n\n");
        
        report.append("Course Statistics:\n");
        report.append(String.format("Total Courses: %d\n", courses.size()));
        
        Map<Integer, Long> coursesByLevel = courses.stream()
            .collect(Collectors.groupingBy(Course::getLevel, Collectors.counting()));
        
        report.append("\nCourses by Level:\n");
        coursesByLevel.forEach((level, count) ->
            report.append(String.format("Level %d: %d courses\n", level, count)));
        
        report.append("\nStudent Statistics:\n");
        report.append(String.format("Total Students: %d\n", students.size()));
        
        // Calculate average GPA
        double avgGPA = students.stream()
            .mapToDouble(Student::getGpa)
            .average()
            .orElse(0.0);
        
        report.append(String.format("Average GPA: %.2f\n", avgGPA));
        
        return report.toString();
    }

    public String generateSystemStatisticsReport() {
        StringBuilder report = new StringBuilder();
        report.append("\n=== System Statistics Report ===\n");
        report.append("Generated on: ").append(LocalDateTime.now().format(dateFormatter)).append("\n\n");
        
        List<Course> courses = courseService.getAllCourses();
        List<Student> students = authService.getAllStudents();
        
        report.append("System Overview:\n");
        report.append(String.format("Total Courses: %d\n", courses.size()));
        report.append(String.format("Total Students: %d\n", students.size()));
        report.append(String.format("Total Admins: %d\n", authService.getAllAdmins().size()));
        
        // Course Statistics
        int totalEnrollments = courses.stream()
            .mapToInt(Course::getCurrentEnrollment)
            .sum();
        
        double avgEnrollmentRate = courses.stream()
            .mapToDouble(c -> (c.getCurrentEnrollment() * 100.0) / c.getMaxEnrollment())
            .average()
            .orElse(0.0);
        
        report.append("\nEnrollment Statistics:\n");
        report.append(String.format("Total Enrollments: %d\n", totalEnrollments));
        report.append(String.format("Average Enrollment Rate: %.1f%%\n", avgEnrollmentRate));
        
        // Major Statistics
        Map<String, Long> studentsByMajor = students.stream()
            .collect(Collectors.groupingBy(Student::getMajor, Collectors.counting()));
        
        report.append("\nStudents by Major:\n");
        studentsByMajor.forEach((major, count) ->
            report.append(String.format("%s: %d students\n", major, count)));
        
        return report.toString();
    }
} 