package com.courseenrollment.service;

import com.courseenrollment.model.*;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

public class StudentPortalService {
    private final EnrollmentService enrollmentService;
    private final CourseManagementService courseManagementService;

    public StudentPortalService(EnrollmentService enrollmentService, CourseManagementService courseManagementService) {
        this.enrollmentService = enrollmentService;
        this.courseManagementService = courseManagementService;
    }

    // Profile Management
    public void updateStudentProfile(Student student, String email, String major) {
        if (email != null && !email.isEmpty()) {
            student.setEmail(email);
        }
        if (major != null && !major.isEmpty()) {
            student.setMajor(major);
        }
    }

    public void updateProfilePicture(Student student, byte[] profilePicture) {
        student.updateProfilePicture(profilePicture);
    }

    public void addEmergencyContact(Student student, String name, String relationship,
                                  String phone, String email, String address) {
        EmergencyContact contact = new EmergencyContact(name, relationship, phone, email, address);
        student.addEmergencyContact(contact);
    }

    public void removeEmergencyContact(Student student, EmergencyContact contact) {
        student.removeEmergencyContact(contact);
    }

    public void setEmergencyContact(Student student, EmergencyContact contact) {
        student.setEmergencyContact(contact);
    }

    // Academic Tools
    public double calculateGPA(Student student) {
        return student.getGPA();
    }

    public Map<Course, Double> getCourseProgress(Student student) {
        Map<Course, Double> progress = new HashMap<>();
        
        for (Course course : student.getEnrolledCourses()) {
            List<Assignment> assignments = student.getCourseAssignments(course);
            List<Exam> exams = student.getCourseExams(course);
            
            double totalWeight = 0.0;
            double weightedScore = 0.0;
            
            // Calculate progress from assignments
            for (Assignment assignment : assignments) {
                if (assignment.isSubmitted()) {
                    totalWeight += 1.0;
                    weightedScore += (assignment.getScore() / assignment.getMaxScore());
                }
            }
            
            // Calculate progress from exams
            for (Exam exam : exams) {
                if (exam.isCompleted()) {
                    totalWeight += 2.0; // Exams weighted more heavily
                    weightedScore += 2.0 * (exam.getScore() / exam.getMaxScore());
                }
            }
            
            double progressPercentage = totalWeight > 0 
                ? (weightedScore / totalWeight) * 100 
                : 0.0;
            
            progress.put(course, progressPercentage);
        }
        
        return progress;
    }

    public void generateStudySchedule(Student student, Course course, 
                                    LocalDateTime startTime, Duration duration) {
        StudySchedule schedule = student.getStudySchedule();
        schedule.addStudySession(course, startTime, duration);
    }

    public void setStudySchedule(Student student, StudySchedule schedule) {
        student.setStudySchedule(schedule);
    }

    public List<Map<String, Object>> getUpcomingAssignments(Student student) {
        List<Map<String, Object>> upcoming = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        for (Course course : student.getEnrolledCourses()) {
            List<Assignment> assignments = student.getCourseAssignments(course);
            
            for (Assignment assignment : assignments) {
                if (!assignment.isSubmitted() && assignment.getDueDate().isAfter(now)) {
                    Map<String, Object> details = new HashMap<>();
                    details.put("course", course);
                    details.put("assignment", assignment);
                    details.put("daysUntilDue", 
                        Duration.between(now, assignment.getDueDate()).toDays());
                    upcoming.add(details);
                }
            }
        }
        
        // Sort by due date
        upcoming.sort((a, b) -> {
            Assignment assA = (Assignment) a.get("assignment");
            Assignment assB = (Assignment) b.get("assignment");
            return assA.getDueDate().compareTo(assB.getDueDate());
        });
        
        return upcoming;
    }

    public List<Map<String, Object>> getUpcomingExams(Student student) {
        List<Map<String, Object>> upcoming = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        
        for (Course course : student.getEnrolledCourses()) {
            List<Exam> exams = student.getCourseExams(course);
            
            for (Exam exam : exams) {
                if (!exam.isCompleted() && exam.getDateTime().isAfter(now)) {
                    Map<String, Object> details = new HashMap<>();
                    details.put("course", course);
                    details.put("exam", exam);
                    details.put("daysUntil", 
                        Duration.between(now, exam.getDateTime()).toDays());
                    upcoming.add(details);
                }
            }
        }
        
        // Sort by exam date
        upcoming.sort((a, b) -> {
            Exam examA = (Exam) a.get("exam");
            Exam examB = (Exam) b.get("exam");
            return examA.getDateTime().compareTo(examB.getDateTime());
        });
        
        return upcoming;
    }

    public List<Course> getRecommendedCourses(Student student) {
        String major = student.getMajor();
        int currentLevel = calculateStudentLevel(student);
        
        return courseManagementService.getAllCourses().stream()
            .filter(course -> course.getMajor().equals(major))
            .filter(course -> course.getLevel() == currentLevel)
            .filter(course -> !student.getEnrolledCourses().contains(course))
            .filter(course -> course.getCurrentEnrollment() < course.getMaxEnrollment())
            .sorted(Comparator.comparingInt(Course::getCredits).reversed())
            .limit(5)
            .collect(Collectors.toList());
    }

    private int calculateStudentLevel(Student student) {
        int totalCredits = student.getTotalCredits();
        if (totalCredits < 30) return 1;
        if (totalCredits < 60) return 2;
        if (totalCredits < 90) return 3;
        return 4;
    }

    public Map<String, Object> getStudentDashboard(Student student) {
        Map<String, Object> dashboard = new HashMap<>();
        
        // Basic Info
        dashboard.put("student", student);
        dashboard.put("gpa", calculateGPA(student));
        dashboard.put("totalCredits", student.getTotalCredits());
        
        // Course Progress
        dashboard.put("courseProgress", getCourseProgress(student));
        
        // Upcoming Events
        dashboard.put("upcomingAssignments", getUpcomingAssignments(student));
        dashboard.put("upcomingExams", getUpcomingExams(student));
        
        // Study Schedule
        StudySchedule schedule = student.getStudySchedule();
        dashboard.put("weeklyStudyHours", 
            schedule.getWeeklyStudyHours(student.getEnrolledCourses()));
        dashboard.put("recommendedStudyHours", 
            schedule.getRecommendedWeeklyStudyHours(student.getEnrolledCourses()));
        
        // Course Recommendations
        dashboard.put("recommendedCourses", getRecommendedCourses(student));
        
        return dashboard;
    }

    public List<Course> getAvailableCourses() {
        return courseManagementService.getAllCourses().stream()
            .filter(Course::canEnroll)
            .toList();
    }

    public List<Course> getEnrolledCourses(Student student) {
        return enrollmentService.getStudentEnrollments(student);
    }

    private boolean hasScheduleConflict(Course course1, Course course2) {
        return course1.hasScheduleConflict(course2);
    }

    public EnrollmentResult enrollInCourse(Student student, String courseId) {
        // Check if course exists
        Course course = courseManagementService.getCourse(courseId);
        if (course == null) {
            return new EnrollmentResult(false, "Course not found.");
        }

        // Check if student is already enrolled
        List<Course> enrolledCourses = enrollmentService.getEnrolledCourses(student);
        if (enrolledCourses.contains(course)) {
            return new EnrollmentResult(false, "Already enrolled in this course.");
        }

        // Check for schedule conflicts
        for (Course enrolledCourse : enrolledCourses) {
            if (hasScheduleConflict(course, enrolledCourse)) {
                return new EnrollmentResult(false, "Schedule conflict with " + enrolledCourse.getName());
            }
        }

        // Try to enroll
        if (enrollmentService.enrollStudent(student, course)) {
            return new EnrollmentResult(true, "Successfully enrolled in " + course.getName());
        } else {
            return new EnrollmentResult(false, "Failed to enroll in course.");
        }
    }

    public boolean dropCourse(Student student, String courseId) {
        Course course = courseManagementService.getCourse(courseId);
        if (course == null) {
            return false;
        }
        return enrollmentService.dropCourse(student, course);
    }

    public List<Course> searchCourses(String query) {
        return courseManagementService.searchCourses(query).stream()
            .filter(Course::canEnroll)
            .toList();
    }

    public String getStudentSchedule(Student student) {
        List<Course> enrolledCourses = getEnrolledCourses(student);
        if (enrolledCourses.isEmpty()) {
            return "No courses enrolled";
        }

        StringBuilder schedule = new StringBuilder();
        schedule.append("Course Schedule for ").append(student.getName()).append(":\n\n");

        // Group courses by day
        Map<DayOfWeek, List<CourseScheduleInfo>> scheduleByDay = new TreeMap<>();
        
        for (Course course : enrolledCourses) {
            Course.CourseSchedule courseSchedule = course.getSchedule();
            Map<DayOfWeek, List<Course.CourseSchedule.TimeSlot>> sessions = courseSchedule.getSessions();
            
            for (Map.Entry<DayOfWeek, List<Course.CourseSchedule.TimeSlot>> entry : sessions.entrySet()) {
                DayOfWeek day = entry.getKey();
                for (var timeSlot : entry.getValue()) {
                    CourseScheduleInfo info = new CourseScheduleInfo(
                        course.getName(),
                        timeSlot.getStartTime(),
                        timeSlot.getEndTime(),
                        timeSlot.getLocation()
                    );
                    scheduleByDay.computeIfAbsent(day, k -> new ArrayList<>()).add(info);
                }
            }
        }

        // Print schedule by day
        for (Map.Entry<DayOfWeek, List<CourseScheduleInfo>> entry : scheduleByDay.entrySet()) {
            schedule.append(entry.getKey()).append(":\n");
            List<CourseScheduleInfo> daySchedule = entry.getValue();
            daySchedule.sort((a, b) -> a.startTime.compareTo(b.startTime));
            
            for (CourseScheduleInfo info : daySchedule) {
                schedule.append(String.format("  %s - %s: %s (at %s)\n",
                    info.startTime.toString(),
                    info.endTime.toString(),
                    info.courseName,
                    info.location));
            }
            schedule.append("\n");
        }

        return schedule.toString();
    }

    private static class CourseScheduleInfo {
        String courseName;
        LocalTime startTime;
        LocalTime endTime;
        String location;

        CourseScheduleInfo(String courseName, LocalTime startTime, LocalTime endTime, String location) {
            this.courseName = courseName;
            this.startTime = startTime;
            this.endTime = endTime;
            this.location = location;
        }
    }

    public static class EnrollmentResult {
        private final boolean success;
        private final String message;

        public EnrollmentResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }
} 