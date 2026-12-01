package com.mycompany.courseregistrationsystem.models;

public class Admin extends User {
    public Admin(String id, String name, String email, String password) {
        super(id, name, email, password);
    }

    @Override
    public String getRole() { return "ADMIN"; }
}
