package com.mycompany.courseregistrationsystem.models;

public class Course {
    private final String courseCode;
    private String title;
    private int creditHours;

    public Course(String courseCode, String title, int creditHours) {
        this.courseCode = courseCode;
        this.title = title;
        this.creditHours = creditHours;
    }

    public String getCourseCode() { return courseCode; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getCreditHours() { return creditHours; }
    public void setCreditHours(int creditHours) { this.creditHours = creditHours; }

    public String toFileString() {
        return courseCode + "|" + title + "|" + creditHours;
    }
}
