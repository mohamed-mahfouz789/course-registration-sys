package com.mycompany.courseregistrationsystem.models;

public class Student extends User {
    public Student(String id, String name, String email, String password) {
        super(id, name, email, password);
    }

    @Override
    public String getRole() { return "STUDENT"; }
}
