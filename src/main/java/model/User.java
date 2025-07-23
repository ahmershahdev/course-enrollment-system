package main.java.model;

import java.util.Date;

public abstract class User {
    private final String userId;
    private String username;
    private String password;
    private String email;
    private String firstName;
    private String lastName;
    private final Date createdAt;
    private Date lastLogin;

    public User(String userId, String username, String password, String email, String firstName, String lastName) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.createdAt = new Date();
    }

    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public Date getCreatedAt() { return createdAt; }
    public Date getLastLogin() { return lastLogin; }

    public void setUsername(String username) {
        validateNotEmpty(username, "Username");
        this.username = username;
    }

    public void setEmail(String email) {
        validateEmail(email);
        this.email = email;
    }

    public void setFirstName(String firstName) {
        validateNotEmpty(firstName, "First name");
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        validateNotEmpty(lastName, "Last name");
        this.lastName = lastName;
    }

    public void setLastLogin(Date lastLogin) {
        this.lastLogin = lastLogin;
    }

    public boolean verifyPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    public void setPassword(String password) {
        validateNotEmpty(password, "Password");
        if (password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long");
        }
        this.password = password;
    }

    private void validateNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
    }

    private void validateEmail(String email) {
        validateNotEmpty(email, "Email");
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }

    public abstract String getRole();
}
