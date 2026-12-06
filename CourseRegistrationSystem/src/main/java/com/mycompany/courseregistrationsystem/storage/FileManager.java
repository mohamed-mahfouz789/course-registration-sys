package com.mycompany.courseregistrationsystem.storage;

import com.mycompany.courseregistrationsystem.models.*;
import java.io.*;
import java.util.ArrayList;

public class FileManager {
    private static final String USERS_FILE = "users.txt";
    private static final String COURSES_FILE = "courses.txt";
    private static final String SECTIONS_FILE = "sections.txt";
    private static final String ENROLLMENTS_FILE = "enrollments.txt";

    // Create sample data if files do not exist yet
    public static void initDefaultData(ArrayList<User> users, ArrayList<Course> courses, ArrayList<Section> sections) {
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

    // Save all lists to text files
    public static void saveAll(ArrayList<User> users, ArrayList<Course> courses, ArrayList<Section> sections) {
        try {
            PrintWriter pwUsers = new PrintWriter(new FileWriter(USERS_FILE));
            for (int i = 0; i < users.size(); i++) {
                pwUsers.println(users.get(i).toFileString());
            }
            pwUsers.close();

            PrintWriter pwCourses = new PrintWriter(new FileWriter(COURSES_FILE));
            for (int i = 0; i < courses.size(); i++) {
                pwCourses.println(courses.get(i).toFileString());
            }
            pwCourses.close();

            PrintWriter pwSections = new PrintWriter(new FileWriter(SECTIONS_FILE));
            PrintWriter pwEnroll = new PrintWriter(new FileWriter(ENROLLMENTS_FILE));
            for (int i = 0; i < sections.size(); i++) {
                Section s = sections.get(i);
                pwSections.println(s.toFileString());
                for (int j = 0; j < s.getEnrolledStudentIds().size(); j++) {
                    pwEnroll.println(s.getEnrolledStudentIds().get(j) + "|" + s.getSectionId());
                }
            }
            pwSections.close();
            pwEnroll.close();
        } catch (IOException e) {
            System.out.println("Error saving files: " + e.getMessage());
        }
    }

    // Load all data from text files into ArrayLists
    public static void loadAll(ArrayList<User> users, ArrayList<Course> courses, ArrayList<Section> sections) {
        users.clear();
        courses.clear();
        sections.clear();

        File uf = new File(USERS_FILE);
        if (!uf.exists()) {
            initDefaultData(users, courses, sections);
            return;
        }

        try {
            // 1. Read Users
            BufferedReader brUsers = new BufferedReader(new FileReader(USERS_FILE));
            String line;
            while ((line = brUsers.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 5) {
                    String role = parts[0];
                    if (role.equals("ADMIN")) {
                        users.add(new Admin(parts[1], parts[2], parts[3], parts[4]));
                    } else if (role.equals("STUDENT")) {
                        users.add(new Student(parts[1], parts[2], parts[3], parts[4]));
                    } else if (role.equals("LECTURER")) {
                        users.add(new Lecturer(parts[1], parts[2], parts[3], parts[4]));
                    }
                }
            }
            brUsers.close();

            // 2. Read Courses
            BufferedReader brCourses = new BufferedReader(new FileReader(COURSES_FILE));
            while ((line = brCourses.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    courses.add(new Course(parts[0], parts[1], Integer.parseInt(parts[2])));
                }
            }
            brCourses.close();

            // 3. Read Sections
            BufferedReader brSections = new BufferedReader(new FileReader(SECTIONS_FILE));
            while ((line = brSections.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 7) {
                    Section s = new Section(
                        parts[0], parts[1], parts[2], parts[3],
                        Integer.parseInt(parts[4]), Integer.parseInt(parts[5]), Integer.parseInt(parts[6])
                    );
                    sections.add(s);
                }
            }
            brSections.close();

            // 4. Read Enrollments and link them to sections
            File ef = new File(ENROLLMENTS_FILE);
            if (ef.exists()) {
                BufferedReader brEnroll = new BufferedReader(new FileReader(ef));
                while ((line = brEnroll.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length == 2) {
                        String studentId = parts[0];
                        String sectionId = parts[1];
                        for (int i = 0; i < sections.size(); i++) {
                            if (sections.get(i).getSectionId().equals(sectionId)) {
                                sections.get(i).getEnrolledStudentIds().add(studentId);
                            }
                        }
                    }
                }
                brEnroll.close();
            }
        } catch (IOException e) {
            System.out.println("Error loading files: " + e.getMessage());
        }
    }
}