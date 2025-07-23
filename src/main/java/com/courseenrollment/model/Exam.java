package com.courseenrollment.model;

import java.time.LocalDateTime;
import java.time.Duration;

public class Exam {
    private String id;
    private String title;
    private String description;
    private LocalDateTime dateTime;
    private Duration duration;
    private String location;
    private double maxScore;
    private double score;
    private boolean completed;

    public Exam(String title, String description, LocalDateTime dateTime, 
                Duration duration, String location, double maxScore) {
        this.id = generateId();
        this.title = title;
        this.description = description;
        this.dateTime = dateTime;
        this.duration = duration;
        this.location = location;
        this.maxScore = maxScore;
        this.score = 0.0;
        this.completed = false;
    }

    private String generateId() {
        return "E" + System.currentTimeMillis() % 100000;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public Duration getDuration() {
        return duration;
    }

    public String getLocation() {
        return location;
    }

    public double getMaxScore() {
        return maxScore;
    }

    public double getScore() {
        return score;
    }

    public boolean isCompleted() {
        return completed;
    }

    // Setters
    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public void setDuration(Duration duration) {
        this.duration = duration;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setMaxScore(double maxScore) {
        this.maxScore = maxScore;
    }

    public void setScore(double score) {
        if (score > maxScore) {
            throw new IllegalArgumentException("Score cannot exceed maximum score");
        }
        this.score = score;
        this.completed = true;
    }

    public LocalDateTime getEndTime() {
        return dateTime.plus(duration);
    }

    public boolean hasConflict(Exam other) {
        return !(this.getEndTime().isBefore(other.dateTime) || 
                this.dateTime.isAfter(other.getEndTime()));
    }

    @Override
    public String toString() {
        return String.format("%s (%s, %s) - %s", 
            title,
            dateTime.toString(),
            location,
            completed ? String.format("Score: %.2f", score) : "Not Completed"
        );
    }
} 