package com.courseenrollment.model;

import java.io.Serializable;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Course implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final AtomicInteger idCounter = new AtomicInteger(1000);
    
    private String id;
    private String name;
    private String description;
    private String major;
    private int level;
    private int credits;
    private int maxEnrollment;
    private int currentEnrollment;
    private String instructor;
    private List<Course> prerequisites;
    private CourseSchedule schedule;
    private Map<String, Double> studentGrades;

    public Course(String name, String description, String major, int level, int credits, int maxEnrollment, String instructor) {
        this.id = "C" + idCounter.getAndIncrement();
        this.name = name;
        this.description = description;
        this.major = major;
        this.level = level;
        this.credits = credits;
        this.maxEnrollment = maxEnrollment;
        this.currentEnrollment = 0;
        this.instructor = instructor;
        this.prerequisites = new ArrayList<>();
        this.schedule = new CourseSchedule();
        this.studentGrades = new HashMap<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getMajor() { return major; }
    public int getLevel() { return level; }
    public int getCredits() { return credits; }
    public int getMaxEnrollment() { return maxEnrollment; }
    public int getCurrentEnrollment() { return currentEnrollment; }
    public String getInstructor() { return instructor; }
    public List<Course> getPrerequisites() { return new ArrayList<>(prerequisites); }
    public CourseSchedule getSchedule() { return schedule; }

    public void setMaxEnrollment(int maxEnrollment) {
        this.maxEnrollment = maxEnrollment;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public void addPrerequisite(Course course) {
        prerequisites.add(course);
    }

    public void removePrerequisite(Course course) {
        prerequisites.remove(course);
    }

    public boolean canEnroll() {
        return currentEnrollment < maxEnrollment;
    }

    public void incrementEnrollment() {
        if (canEnroll()) {
            currentEnrollment++;
        }
    }

    public void decrementEnrollment() {
        if (currentEnrollment > 0) {
            currentEnrollment--;
        }
    }

    public void setSchedule(DayOfWeek day, LocalTime startTime, Duration duration, String location) {
        schedule.addSession(day, startTime, duration, location);
    }

    public boolean hasScheduleConflict(Course other) {
        return schedule.hasConflict(other.schedule);
    }

    public static class CourseSchedule implements Serializable {
        private static final long serialVersionUID = 1L;
        private Map<DayOfWeek, List<TimeSlot>> sessions;

        public CourseSchedule() {
            this.sessions = new HashMap<>();
        }

        public void addSession(DayOfWeek day, LocalTime startTime, Duration duration, String location) {
            TimeSlot newSlot = new TimeSlot(startTime, duration, location);
            sessions.computeIfAbsent(day, k -> new ArrayList<>()).add(newSlot);
        }

        public Map<DayOfWeek, List<TimeSlot>> getSessions() {
            Map<DayOfWeek, List<TimeSlot>> sessionsCopy = new HashMap<>();
            for (Map.Entry<DayOfWeek, List<TimeSlot>> entry : sessions.entrySet()) {
                sessionsCopy.put(entry.getKey(), new ArrayList<>(entry.getValue()));
            }
            return sessionsCopy;
        }

        public boolean hasConflict(CourseSchedule other) {
            for (DayOfWeek day : sessions.keySet()) {
                List<TimeSlot> thisSlots = sessions.get(day);
                List<TimeSlot> otherSlots = other.sessions.getOrDefault(day, Collections.emptyList());

                for (TimeSlot thisSlot : thisSlots) {
                    for (TimeSlot otherSlot : otherSlots) {
                        if (thisSlot.overlapsWith(otherSlot)) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }

        public static class TimeSlot implements Serializable {
            private static final long serialVersionUID = 1L;
            
            private LocalTime startTime;
            private Duration duration;
            private String location;

            public TimeSlot(LocalTime startTime, Duration duration, String location) {
                this.startTime = startTime;
                this.duration = duration;
                this.location = location;
            }

            public boolean overlapsWith(TimeSlot other) {
                LocalTime thisEnd = startTime.plus(duration);
                LocalTime otherEnd = other.startTime.plus(other.duration);
                
                return !(thisEnd.isBefore(other.startTime) || startTime.isAfter(otherEnd));
            }

            public LocalTime getStartTime() { return startTime; }
            public Duration getDuration() { return duration; }
            public String getLocation() { return location; }
            public LocalTime getEndTime() { return startTime.plus(duration); }
        }
    }
} 