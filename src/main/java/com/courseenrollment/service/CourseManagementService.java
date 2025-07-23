package com.courseenrollment.service;

import com.courseenrollment.model.Course;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

public class CourseManagementService {
    private final Map<String, Course> courses;

    public CourseManagementService() {
        this.courses = new HashMap<>();
    }

    public Course createCourse(String name, String description, String major, int level, int credits, 
                             int maxEnrollment, String instructor) {
        Course course = new Course(name, description, major, level, credits, maxEnrollment, instructor);
        courses.put(course.getId(), course);
        return course;
    }

    public Course getCourse(String courseId) {
        return courses.get(courseId);
    }

    public List<Course> getAllCourses() {
        return new ArrayList<>(courses.values());
    }

    public boolean deleteCourse(String courseId) {
        return courses.remove(courseId) != null;
    }

    public List<Course> searchCourses(String query) {
        String lowerQuery = query.toLowerCase();
        return courses.values().stream()
            .filter(course -> 
                course.getName().toLowerCase().contains(lowerQuery) ||
                course.getDescription().toLowerCase().contains(lowerQuery) ||
                course.getMajor().toLowerCase().contains(lowerQuery) ||
                course.getInstructor().toLowerCase().contains(lowerQuery))
            .collect(Collectors.toList());
    }

    public List<Course> getCoursesByMajor(String major) {
        return courses.values().stream()
            .filter(course -> course.getMajor().equals(major))
            .collect(Collectors.toList());
    }

    public List<Course> getCoursesByLevel(int level) {
        return courses.values().stream()
            .filter(course -> course.getLevel() == level)
            .toList();
    }

    public List<Course> getAvailableCourses() {
        return courses.values().stream()
            .filter(Course::canEnroll)
            .toList();
    }

    public boolean isCourseAvailable(Course course) {
        return course != null && course.canEnroll();
    }

    public int getAvailableSeats(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null");
        }
        return course.getMaxEnrollment() - course.getCurrentEnrollment();
    }

    public void clearAllCourses() {
        courses.clear();
    }

    // Search and Filter Methods
    public List<Course> filterCoursesByCredits(int credits) {
        return courses.values().stream()
            .filter(course -> course.getCredits() == credits)
            .collect(Collectors.toList());
    }

    public List<Course> filterCoursesByAvailability(boolean availableOnly) {
        return courses.values().stream()
            .filter(course -> !availableOnly || course.canEnroll())
            .collect(Collectors.toList());
    }

    public List<Course> filterCoursesByInstructor(String instructor) {
        return courses.values().stream()
            .filter(course -> course.getInstructor().toLowerCase().contains(instructor.toLowerCase()))
            .collect(Collectors.toList());
    }

    public List<Course> getCoursesWithAdvancedFilters(Map<String, Object> filters) {
        return courses.values().stream()
            .filter(course -> {
                boolean matches = true;
                
                if (filters.containsKey("major")) {
                    matches &= course.getMajor().equalsIgnoreCase((String) filters.get("major"));
                }
                
                if (filters.containsKey("level")) {
                    matches &= course.getLevel() == (int) filters.get("level");
                }
                
                if (filters.containsKey("credits")) {
                    matches &= course.getCredits() == (int) filters.get("credits");
                }
                
                if (filters.containsKey("instructor")) {
                    matches &= course.getInstructor().toLowerCase()
                        .contains(((String) filters.get("instructor")).toLowerCase());
                }
                
                if (filters.containsKey("availableOnly")) {
                    matches &= !((boolean) filters.get("availableOnly")) || course.canEnroll();
                }
                
                if (filters.containsKey("searchQuery")) {
                    String query = ((String) filters.get("searchQuery")).toLowerCase();
                    matches &= course.getName().toLowerCase().contains(query) ||
                              course.getDescription().toLowerCase().contains(query) ||
                              course.getInstructor().toLowerCase().contains(query) ||
                              course.getId().toLowerCase().contains(query);
                }
                
                return matches;
            })
            .collect(Collectors.toList());
    }

    // Sorting Methods
    public List<Course> sortCourses(String sortBy, boolean ascending) {
        Comparator<Course> comparator = switch (sortBy.toLowerCase()) {
            case "name" -> Comparator.comparing(Course::getName);
            case "level" -> Comparator.comparing(Course::getLevel);
            case "credits" -> Comparator.comparing(Course::getCredits);
            case "enrollment" -> Comparator.comparing(Course::getCurrentEnrollment);
            case "instructor" -> Comparator.comparing(Course::getInstructor);
            default -> Comparator.comparing(Course::getId);
        };

        if (!ascending) {
            comparator = comparator.reversed();
        }

        return courses.values().stream()
            .sorted(comparator)
            .collect(Collectors.toList());
    }

    public List<Course> filterCoursesByMajor(String major) {
        return getCoursesByMajor(major);
    }

    public boolean addCourse(Course course) {
        if (courses.containsKey(course.getId())) {
            return false;
        }
        courses.put(course.getId(), course);
        return true;
    }
} 