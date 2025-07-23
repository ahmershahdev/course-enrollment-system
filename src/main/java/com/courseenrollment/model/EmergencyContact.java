package com.courseenrollment.model;

import java.io.Serializable;

public class EmergencyContact implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String name;
    private String relationship;
    private String phone;
    private String email;
    private String address;

    public EmergencyContact(String name, String relationship, String phone, String email, String address) {
        this.name = name;
        this.relationship = relationship;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public String getName() { return name; }
    public String getRelationship() { return relationship; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }

    @Override
    public String toString() {
        return String.format("%s (%s) - Phone: %s, Address: %s", name, relationship, phone, address);
    }
} 