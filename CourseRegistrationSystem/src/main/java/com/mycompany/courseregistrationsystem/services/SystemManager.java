package com.mycompany.courseregistrationsystem.services;

import com.mycompany.courseregistrationsystem.models.*;
import com.mycompany.courseregistrationsystem.storage.FileManager;
import java.util.ArrayList;

public class SystemManager {
    public static ArrayList<User> users = new ArrayList<>();
    public static ArrayList<Course> courses = new ArrayList<>();
    public static ArrayList<Section> sections = new ArrayList<>();
    public static User currentUser = null;

    // Load data when program starts
    public static void init() {
        FileManager.loadAll(users, courses, sections);
    }

    public static void save() {
        FileManager.saveAll(users, courses, sections);
    }

    // Login & Logout
    public static User login(String id, String password) {
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.getId().equalsIgnoreCase(id.trim()) && u.getPassword().equals(password)) {
                currentUser = u;
                return u;
            }
        }
        return null;
    }

    public static void logout() {
        currentUser = null;
    }

    public static void updatePersonalInfo(User u, String name, String email, String password) {
        u.setName(name);
        u.setEmail(email);
        u.setPassword(password);
        save();
    }

    // Search helper methods using basic for-loops
    public static User findUserById(String id) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equalsIgnoreCase(id)) {
                return users.get(i);
            }
        }
        return null;
    }

    public static Course findCourseByCode(String code) {
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getCourseCode().equalsIgnoreCase(code)) {
                return courses.get(i);
            }
        }
        return null;
    }

    public static Section findSectionById(String id) {
        for (int i = 0; i < sections.size(); i++) {
            if (sections.get(i).getSectionId().equalsIgnoreCase(id)) {
                return sections.get(i);
            }
        }
        return null;
    }

    // --- Admin Operations ---
    public static boolean addUser(User newUser) {
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) return false;
        if (findUserById(newUser.getId()) != null) return false;
        users.add(newUser);
        save();
        return true;
    }

    public static boolean deleteUser(String id) {
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) return false;
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equalsIgnoreCase(id)) {
                users.remove(i);
                // Remove student from any enrolled sections
                for (int j = 0; j < sections.size(); j++) {
                    sections.get(j).getEnrolledStudentIds().remove(id);
                }
                save();
                return true;
            }
        }
        return false;
    }

    public static boolean addCourse(Course c) {
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) return false;
        if (findCourseByCode(c.getCourseCode()) != null) return false;
        courses.add(c);
        save();
        return true;
    }

    public static boolean deleteCourse(String code) {
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) return false;
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).getCourseCode().equalsIgnoreCase(code)) {
                courses.remove(i);
                // Remove sections belonging to this course
                for (int j = sections.size() - 1; j >= 0; j--) {
                    if (sections.get(j).getCourseCode().equalsIgnoreCase(code)) {
                        sections.remove(j);
                    }
                }
                save();
                return true;
            }
        }
        return false;
    }

    public static boolean addSection(Section s) {
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) return false;
        if (findSectionById(s.getSectionId()) != null) return false;
        if (findCourseByCode(s.getCourseCode()) == null) return false;

        User lec = findUserById(s.getLecturerId());
        if (lec == null || !lec.getRole().equals("LECTURER")) return false;

        sections.add(s);
        save();
        return true;
    }

    public static boolean deleteSection(String secId) {
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) return false;
        for (int i = 0; i < sections.size(); i++) {
            if (sections.get(i).getSectionId().equalsIgnoreCase(secId)) {
                sections.remove(i);
                save();
                return true;
            }
        }
        return false;
    }

    // --- Student Registration with Validations ---
    public static String registerStudentInSection(String studentId, String sectionId) {
        if (currentUser == null || !currentUser.getRole().equals("STUDENT")) {
            return "Unauthorized action.";
        }
        Section target = findSectionById(sectionId);
        if (target == null) {
            return "Section not found.";
        }

        // 1. Check Duplicate Registration
        if (target.getEnrolledStudentIds().contains(studentId)) {
            return "Duplicate Error: You are already registered in this section.";
        }
        for (int i = 0; i < sections.size(); i++) {
            Section s = sections.get(i);
            if (s.getEnrolledStudentIds().contains(studentId) && s.getCourseCode().equalsIgnoreCase(target.getCourseCode())) {
                return "Duplicate Error: You already registered in another section of " + target.getCourseCode();
            }
        }

        // 2. Check Max Capacity
        if (target.getEnrolledStudentIds().size() >= target.getMaxCapacity()) {
            return "Capacity Error: Section " + sectionId + " is full.";
        }

        // 3. Check Schedule Conflict
        for (int i = 0; i < sections.size(); i++) {
            Section s = sections.get(i);
            if (s.getEnrolledStudentIds().contains(studentId)) {
                if (s.getDay().equalsIgnoreCase(target.getDay())) {
                    if (target.getStartHour() < s.getEndHour() && target.getEndHour() > s.getStartHour()) {
                        return "Schedule Conflict: Overlaps with " + s.getCourseCode() + " (" + s.getScheduleText() + ")";
                    }
                }
            }
        }

        target.getEnrolledStudentIds().add(studentId);
        save();
        return "SUCCESS";
    }

    public static boolean withdrawStudentFromSection(String studentId, String sectionId) {
        if (currentUser == null || !currentUser.getRole().equals("STUDENT")) return false;
        Section target = findSectionById(sectionId);
        if (target != null && target.getEnrolledStudentIds().remove(studentId)) {
            save();
            return true;
        }
        return false;
    }
}