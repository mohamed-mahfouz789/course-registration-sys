package com.mycompany.courseregistrationsystem.models;

import java.util.ArrayList;
import java.util.List;

public class Section {
    private final String sectionId;
    private String courseCode;
    private String lecturerId;
    private String day;
    private int startHour;
    private int endHour;
    private int maxCapacity;
    private final List<String> enrolledStudentIds = new ArrayList<>();

    public Section(String sectionId, String courseCode, String lecturerId, String day, int startHour, int endHour, int maxCapacity) {
        this.sectionId = sectionId;
        this.courseCode = courseCode;
        this.lecturerId = lecturerId;
        this.day = day;
        this.startHour = startHour;
        this.endHour = endHour;
        this.maxCapacity = maxCapacity;
    }

    public String getSectionId() { return sectionId; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getLecturerId() { return lecturerId; }
    public void setLecturerId(String lecturerId) { this.lecturerId = lecturerId; }
    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }
    public int getStartHour() { return startHour; }
    public void setStartHour(int startHour) { this.startHour = startHour; }
    public int getEndHour() { return endHour; }
    public void setEndHour(int endHour) { this.endHour = endHour; }
    public int getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }
    public List<String> getEnrolledStudentIds() { return enrolledStudentIds; }

    public int getAvailableSeats() {
        return maxCapacity - enrolledStudentIds.size();
    }

    public String getScheduleText() {
        return day + " " + startHour + ":00 - " + endHour + ":00";
    }

    public String toFileString() {
        return sectionId + "|" + courseCode + "|" + lecturerId + "|" + day + "|" + startHour + "|" + endHour + "|" + maxCapacity;
    }
}
