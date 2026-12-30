package com.smartdrone.model;

import java.io.Serializable;

public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long id;
    private final String username;
    private String phone;

    protected User(long id, String username, String phone) {
        this.id = id;
        this.username = username;
        this.phone = phone;
    }

    public long getId() { return id; }
    public String getUsername() { return username; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public abstract String getRole();
    public abstract User copy();
}
