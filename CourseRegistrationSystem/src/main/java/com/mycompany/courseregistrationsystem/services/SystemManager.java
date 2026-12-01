package com.mycompany.courseregistrationsystem.services;

import com.mycompany.courseregistrationsystem.models.*;
import com.mycompany.courseregistrationsystem.storage.FileManager;
import java.util.*;

public class SystemManager {
    private static SystemManager instance;
    private final List<User> users = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();
    private final List<Section> sections = new ArrayList<>();
    private final FileManager fileManager = new FileManager();
    private User currentUser;

    private SystemManager() {
        fileManager.loadAll(users, courses, sections);
    }

    public static SystemManager getInstance() {
        if (instance == null) instance = new SystemManager();
        return instance;
    }

    public User login(String id, String password) {
        for (User u : users) {
            if (u.getId().equalsIgnoreCase(id.trim()) && u.getPassword().equals(password)) {
                currentUser = u;
                return u;
            }
        }
        return null;
    }

    public void logout() { currentUser = null; }
    public User getCurrentUser() { return currentUser; }

    public void updatePersonalInfo(User u, String name, String email, String password) {
        u.setName(name);
        u.setEmail(email);
        u.setPassword(password);
        save();
    }

    public void save() { fileManager.saveAll(users, courses, sections); }
    public List<User> getUsers() { return users; }
    public List<Course> getCourses() { return courses; }
    public List<Section> getSections() { return sections; }

    public User findUserById(String id) {
        return users.stream().filter(u -> u.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public Course findCourseByCode(String code) {
        return courses.stream().filter(c -> c.getCourseCode().equalsIgnoreCase(code)).findFirst().orElse(null);
    }

    public Section findSectionById(String id) {
        return sections.stream().filter(s -> s.getSectionId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    // Admin Operations
    public boolean addUser(User newUser) {
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) return false;
        if (findUserById(newUser.getId()) != null) return false;
        users.add(newUser);
        save();
        return true;
    }

    public boolean deleteUser(String id) {
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) return false;
        boolean removed = users.removeIf(u -> u.getId().equalsIgnoreCase(id));
        if (removed) {
            for (Section s : sections) s.getEnrolledStudentIds().remove(id);
            save();
        }
        return removed;
    }

    public boolean addCourse(Course c) {
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) return false;
        if (findCourseByCode(c.getCourseCode()) != null) return false;
        courses.add(c);
        save();
        return true;
    }

    public boolean deleteCourse(String code) {
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) return false;
        boolean removed = courses.removeIf(c -> c.getCourseCode().equalsIgnoreCase(code));
        if (removed) {
            sections.removeIf(s -> s.getCourseCode().equalsIgnoreCase(code));
            save();
        }
        return removed;
    }

    public boolean addSection(Section s) {
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) return false;
        if (findSectionById(s.getSectionId()) != null) return false;
        if (findCourseByCode(s.getCourseCode()) == null) return false;
        User lec = findUserById(s.getLecturerId());
        if (lec == null || !lec.getRole().equals("LECTURER")) return false;
        sections.add(s);
        save();
        return true;
    }

    public boolean deleteSection(String secId) {
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) return false;
        boolean removed = sections.removeIf(s -> s.getSectionId().equalsIgnoreCase(secId));
        if (removed) save();
        return removed;
    }

    // Student Registration with Validations
    public String registerStudentInSection(String studentId, String sectionId) {
        if (currentUser == null || !currentUser.getRole().equals("STUDENT")) return "Unauthorized action.";
        Section target = findSectionById(sectionId);
        if (target == null) return "Section not found.";

        // 1. Duplicate check (same section or same course)
        if (target.getEnrolledStudentIds().contains(studentId)) {
            return "Duplicate Error: You are already registered in this section.";
        }
        for (Section s : sections) {
            if (s.getEnrolledStudentIds().contains(studentId) && s.getCourseCode().equalsIgnoreCase(target.getCourseCode())) {
                return "Duplicate Error: You are already registered in another section of " + target.getCourseCode() + ".";
            }
        }

        // 2. Capacity check
        if (target.getEnrolledStudentIds().size() >= target.getMaxCapacity()) {
            return "Capacity Error: Section " + sectionId + " is full (" + target.getMaxCapacity() + "/" + target.getMaxCapacity() + ").";
        }

        // 3. Schedule Conflict check
        for (Section s : sections) {
            if (s.getEnrolledStudentIds().contains(studentId)) {
                if (s.getDay().equalsIgnoreCase(target.getDay())) {
                    boolean overlap = target.getStartHour() < s.getEndHour() && target.getEndHour() > s.getStartHour();
                    if (overlap) {
                        return "Schedule Conflict: Overlaps with " + s.getCourseCode() + " (" + s.getScheduleText() + ").";
                    }
                }
            }
        }

        target.getEnrolledStudentIds().add(studentId);
        save();
        return "SUCCESS";
    }

    public boolean withdrawStudentFromSection(String studentId, String sectionId) {
        if (currentUser == null || !currentUser.getRole().equals("STUDENT")) return false;
        Section target = findSectionById(sectionId);
        if (target != null && target.getEnrolledStudentIds().remove(studentId)) {
            save();
            return true;
        }
        return false;
    }
}
