package com.smartdrone.model;

public class Customer extends User {
    private static final long serialVersionUID = 1L;

    public Customer(long id, String username, String phone) {
        super(id, username, phone);
    }

    public String getRole() { return "Customer"; }
    public Customer copy() { return new Customer(getId(), getUsername(), getPhone()); }
}
