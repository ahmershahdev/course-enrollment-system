package com.courseenrollment.model;

import java.time.LocalDateTime;

public class Assignment {
    private String id;
    private String title;
    private String description;
    private LocalDateTime dueDate;
    private double maxScore;
    private double score;
    private boolean submitted;
    private LocalDateTime submissionDate;

    public Assignment(String title, String description, LocalDateTime dueDate, double maxScore) {
        this.id = generateId();
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.maxScore = maxScore;
        this.score = 0.0;
        this.submitted = false;
    }

    private String generateId() {
        return "A" + System.currentTimeMillis() % 100000;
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

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public double getMaxScore() {
        return maxScore;
    }

    public double getScore() {
        return score;
    }

    public boolean isSubmitted() {
        return submitted;
    }

    public LocalDateTime getSubmissionDate() {
        return submissionDate;
    }

    // Setters
    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public void setMaxScore(double maxScore) {
        this.maxScore = maxScore;
    }

    public void setScore(double score) {
        if (score > maxScore) {
            throw new IllegalArgumentException("Score cannot exceed maximum score");
        }
        this.score = score;
    }

    public void submit() {
        this.submitted = true;
        this.submissionDate = LocalDateTime.now();
    }

    public boolean isLate() {
        return submitted && submissionDate.isAfter(dueDate);
    }

    @Override
    public String toString() {
        return String.format("%s (Due: %s) - %s", 
            title, 
            dueDate.toString(), 
            submitted ? "Submitted" : "Not Submitted"
        );
    }
} 