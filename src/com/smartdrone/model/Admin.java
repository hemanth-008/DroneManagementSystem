package com.smartdrone.model;

public class Admin extends User {
    private static final long serialVersionUID = 1L;

    public Admin(long id, String username, String phone) {
        super(id, username, phone);
    }

    public String getRole() { return "Admin"; }
    public Admin copy() { return new Admin(getId(), getUsername(), getPhone()); }
}
