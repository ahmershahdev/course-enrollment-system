package com.courseenrollment.model;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.*;

public class StudySchedule {
    private Map<String, List<StudySession>> courseSchedules; // CourseId -> Study Sessions
    private static final int RECOMMENDED_HOURS_PER_CREDIT = 2;

    public StudySchedule() {
        this.courseSchedules = new HashMap<>();
    }

    public void addStudySession(Course course, LocalDateTime startTime, Duration duration) {
        StudySession session = new StudySession(startTime, duration);
        courseSchedules.computeIfAbsent(course.getId(), k -> new ArrayList<>()).add(session);
    }

    public List<StudySession> getCourseStudySessions(Course course) {
        return new ArrayList<>(courseSchedules.getOrDefault(course.getId(), new ArrayList<>()));
    }

    public void removeStudySession(Course course, StudySession session) {
        List<StudySession> sessions = courseSchedules.get(course.getId());
        if (sessions != null) {
            sessions.remove(session);
        }
    }

    public Map<Course, Duration> getWeeklyStudyHours(List<Course> courses) {
        Map<Course, Duration> weeklyHours = new HashMap<>();
        LocalDateTime weekStart = LocalDateTime.now().withHour(0).withMinute(0);
        LocalDateTime weekEnd = weekStart.plusDays(7);

        for (Course course : courses) {
            Duration totalDuration = Duration.ZERO;
            List<StudySession> sessions = courseSchedules.get(course.getId());
            
            if (sessions != null) {
                for (StudySession session : sessions) {
                    if (isWithinWeek(session.getStartTime(), weekStart, weekEnd)) {
                        totalDuration = totalDuration.plus(session.getDuration());
                    }
                }
            }
            
            weeklyHours.put(course, totalDuration);
        }

        return weeklyHours;
    }

    public Map<Course, Duration> getRecommendedWeeklyStudyHours(List<Course> courses) {
        Map<Course, Duration> recommended = new HashMap<>();
        
        for (Course course : courses) {
            // Calculate recommended hours based on credits
            int weeklyHours = course.getCredits() * RECOMMENDED_HOURS_PER_CREDIT;
            recommended.put(course, Duration.ofHours(weeklyHours));
        }

        return recommended;
    }

    private boolean isWithinWeek(LocalDateTime time, LocalDateTime weekStart, LocalDateTime weekEnd) {
        return !time.isBefore(weekStart) && !time.isAfter(weekEnd);
    }

    public static class StudySession {
        private LocalDateTime startTime;
        private Duration duration;
        private String notes;

        public StudySession(LocalDateTime startTime, Duration duration) {
            this.startTime = startTime;
            this.duration = duration;
            this.notes = "";
        }

        public LocalDateTime getStartTime() {
            return startTime;
        }

        public void setStartTime(LocalDateTime startTime) {
            this.startTime = startTime;
        }

        public Duration getDuration() {
            return duration;
        }

        public void setDuration(Duration duration) {
            this.duration = duration;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }

        public LocalDateTime getEndTime() {
            return startTime.plus(duration);
        }

        public boolean hasConflict(StudySession other) {
            return !(this.getEndTime().isBefore(other.startTime) || 
                    this.startTime.isAfter(other.getEndTime()));
        }

        @Override
        public String toString() {
            return String.format("Study Session: %s - %s (%s hours)",
                startTime.toString(),
                getEndTime().toString(),
                duration.toHours()
            );
        }
    }
} 