package com.mycompany.courseregistrationsystem.storage;

import com.mycompany.courseregistrationsystem.models.*;
import java.io.*;
import java.util.*;

public class FileManager {
    private static final String USERS_FILE = "users.txt";
    private static final String COURSES_FILE = "courses.txt";
    private static final String SECTIONS_FILE = "sections.txt";
    private static final String ENROLLMENTS_FILE = "enrollments.txt";

    public void initDefaultDataIfEmpty(List<User> users, List<Course> courses, List<Section> sections) {
        File f = new File(USERS_FILE);
        if (!f.exists()) {
            users.add(new Admin("A01", "System Admin", "admin@helwan.edu.eg", "1234"));
            users.add(new Lecturer("L01", "Dr. Ahmed Hassan", "ahmed@helwan.edu.eg", "1234"));
            users.add(new Lecturer("L02", "Dr. Mona Ali", "mona@helwan.edu.eg", "1234"));
            users.add(new Student("S01", "Omar Mahmoud", "omar@helwan.edu.eg", "1234"));
            users.add(new Student("S02", "Sara Khaled", "sara@helwan.edu.eg", "1234"));

            courses.add(new Course("CS213", "Programming 2 (OOP)", 3));
            courses.add(new Course("CS214", "Data Structures", 3));
            courses.add(new Course("IS240", "Database Systems", 3));

            Section sec1 = new Section("SEC101", "CS213", "L01", "Sunday", 10, 12, 2);
            Section sec2 = new Section("SEC102", "CS214", "L02", "Sunday", 11, 13, 30);
            Section sec3 = new Section("SEC103", "IS240", "L01", "Tuesday", 12, 14, 25);
            sec1.getEnrolledStudentIds().add("S01");

            sections.add(sec1);
            sections.add(sec2);
            sections.add(sec3);

            saveAll(users, courses, sections);
        }
    }

    public void saveAll(List<User> users, List<Course> courses, List<Section> sections) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User u : users) pw.println(u.toFileString());
        } catch (IOException e) { e.printStackTrace(); }

        try (PrintWriter pw = new PrintWriter(new FileWriter(COURSES_FILE))) {
            for (Course c : courses) pw.println(c.toFileString());
        } catch (IOException e) { e.printStackTrace(); }

        try (PrintWriter pw = new PrintWriter(new FileWriter(SECTIONS_FILE))) {
            for (Section s : sections) pw.println(s.toFileString());
        } catch (IOException e) { e.printStackTrace(); }

        try (PrintWriter pw = new PrintWriter(new FileWriter(ENROLLMENTS_FILE))) {
            for (Section s : sections) {
                for (String sid : s.getEnrolledStudentIds()) {
                    pw.println(sid + "|" + s.getSectionId());
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void loadAll(List<User> users, List<Course> courses, List<Section> sections) {
        users.clear(); courses.clear(); sections.clear();
        File uf = new File(USERS_FILE);
        if (!uf.exists()) {
            initDefaultDataIfEmpty(users, courses, sections);
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length == 5) {
                    switch (p[0]) {
                        case "ADMIN" -> users.add(new Admin(p[1], p[2], p[3], p[4]));
                        case "STUDENT" -> users.add(new Student(p[1], p[2], p[3], p[4]));
                        case "LECTURER" -> users.add(new Lecturer(p[1], p[2], p[3], p[4]));
                    }
                }
            }
        } catch (IOException e) { e.printStackTrace(); }

        try (BufferedReader br = new BufferedReader(new FileReader(COURSES_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length == 3) courses.add(new Course(p[0], p[1], Integer.parseInt(p[2])));
            }
        } catch (IOException e) { e.printStackTrace(); }

        Map<String, Section> secMap = new LinkedHashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(SECTIONS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length == 7) {
                    Section s = new Section(p[0], p[1], p[2], p[3], Integer.parseInt(p[4]), Integer.parseInt(p[5]), Integer.parseInt(p[6]));
                    sections.add(s);
                    secMap.put(s.getSectionId(), s);
                }
            }
        } catch (IOException e) { e.printStackTrace(); }

        File ef = new File(ENROLLMENTS_FILE);
        if (ef.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(ef))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] p = line.split("\\|");
                    if (p.length == 2 && secMap.containsKey(p[1])) {
                        secMap.get(p[1]).getEnrolledStudentIds().add(p[0]);
                    }
                }
            } catch (IOException e) { e.printStackTrace(); }
        }
    }
}
