package com.courseenrollment.service;

import com.courseenrollment.model.*;
import java.util.*;

public class EnrollmentService {
    private static final int MAX_COURSES_PER_STUDENT = 6;
    private static final int MIN_CREDITS = 3;
    private static final int MAX_CREDITS = 21;
    private final CourseManagementService courseService;
    private Map<String, List<Course>> studentEnrollments;

    public EnrollmentService(CourseManagementService courseService) {
        this.courseService = courseService;
        this.studentEnrollments = new HashMap<>();
    }
    
    public boolean enrollStudent(Student student, String courseId) {
        Course course = courseService.getCourse(courseId);
        if (course == null) {
            return false;
        }
        return enrollStudent(student, course);
    }

    public boolean enrollStudent(Student student, Course course) {
        if (course.getCurrentEnrollment() >= course.getMaxEnrollment()) {
            return false;
        }

        List<Course> courses = studentEnrollments.computeIfAbsent(student.getStudentId(), k -> new ArrayList<>());
        if (!courses.contains(course)) {
            courses.add(course);
            course.incrementEnrollment();
            return true;
        }
        return false;
    }

    public boolean dropCourse(Student student, Course course) {
        List<Course> courses = studentEnrollments.get(student.getStudentId());
        if (courses != null && courses.remove(course)) {
            course.decrementEnrollment();
            return true;
        }
        return false;
    }

    public boolean dropCourse(Student student, String courseId) {
        Course course = courseService.getCourse(courseId);
        if (course == null) {
            return false;
        }
        return dropCourse(student, course);
    }

    public List<Course> getAvailableCourses() {
        return courseService.getAllCourses().stream()
            .filter(Course::canEnroll)
            .toList();
    }

    public List<Course> getEnrolledCourses(Student student) {
        return studentEnrollments.getOrDefault(student.getStudentId(), new ArrayList<>());
    }

    public List<Course> getStudentEnrollments(Student student) {
        return new ArrayList<>(studentEnrollments.getOrDefault(student.getId(), new ArrayList<>()));
    }

    private boolean hasPrerequisites(Student student, Course course) {
        List<Course> prerequisites = course.getPrerequisites();
        if (prerequisites.isEmpty()) {
            return true;
    }

        List<Course> completedCourses = getStudentEnrollments(student);
        return completedCourses.containsAll(prerequisites);
    }

    public boolean hasScheduleConflict(Student student, Course newCourse) {
        List<Course> currentEnrollments = studentEnrollments.getOrDefault(student.getId(), new ArrayList<>());
        for (Course enrolledCourse : currentEnrollments) {
            if (newCourse.hasScheduleConflict(enrolledCourse)) {
                return true;
            }
        }
        return false;
    }

    public List<String> getScheduleConflicts(Student student, Course newCourse) {
        List<String> conflicts = new ArrayList<>();
        List<Course> currentEnrollments = studentEnrollments.getOrDefault(student.getId(), new ArrayList<>());
        
        for (Course enrolledCourse : currentEnrollments) {
            if (newCourse.hasScheduleConflict(enrolledCourse)) {
                conflicts.add(String.format("Schedule conflict between %s and %s", 
                    newCourse.getName(), enrolledCourse.getName()));
            }
        }
        return conflicts;
    }

    public void setGrade(Student student, Course course, double grade) {
        if (getStudentEnrollments(student).contains(course)) {
            student.setGrade(course, grade);
        }
    }

    public List<Course> getConflictingCourses(Course newCourse, List<Course> enrolledCourses) {
        List<Course> conflicts = new ArrayList<>();
        for (Course enrolled : enrolledCourses) {
            if (newCourse.hasScheduleConflict(enrolled)) {
                conflicts.add(enrolled);
            }
        }
        return conflicts;
    }

    public void clearEnrollments() {
        studentEnrollments.clear();
    }
} 