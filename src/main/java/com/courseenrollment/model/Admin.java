package com.courseenrollment.model;

import java.util.UUID;

public class Admin extends User {
    private String adminId;
    private String department;

    public Admin(String username, String password, String firstName, String lastName, String email, String department) {
        super(username, password, firstName, lastName, email, Role.ADMIN);
        this.adminId = "A" + UUID.randomUUID().toString().substring(0, 8);
        this.department = department;
    }

    public String getAdminId() {
        return adminId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
} 