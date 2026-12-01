package com.mycompany.courseregistrationsystem.models;

public class Lecturer extends User {
    public Lecturer(String id, String name, String email, String password) {
        super(id, name, email, password);
    }

    @Override
    public String getRole() { return "LECTURER"; }
}
