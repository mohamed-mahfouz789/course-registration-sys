package com.mycompany.courseregistrationsystem.gui;

import com.mycompany.courseregistrationsystem.models.*;
import com.mycompany.courseregistrationsystem.services.SystemManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminDashboard extends JFrame {
    
    private DefaultTableModel userModel, courseModel, sectionModel, reportModel;

    public AdminDashboard() {
        setTitle("Admin Dashboard - " + SystemManager.currentUser.getName());
        setSize(850, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        top.add(new JLabel("Logged in as Admin: " + SystemManager.currentUser.getName() + " (" + SystemManager.currentUser.getId() + ")"), BorderLayout.WEST);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> { SystemManager.logout(); dispose(); new LoginFrame().setVisible(true); });
        top.add(logoutBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Users Management", createUsersPanel());
        tabs.addTab("Courses Management", createCoursesPanel());
        tabs.addTab("Sections Management", createSectionsPanel());
        tabs.addTab("Reports", createReportsPanel());
        tabs.addTab("My Profile", createProfilePanel());
        add(tabs, BorderLayout.CENTER);
        refreshAllTables();
    }

    private JPanel createUsersPanel() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        userModel = new DefaultTableModel(new String[]{"Role", "ID", "Name", "Email"}, 0);
        JTable table = new JTable(userModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controls = new JPanel();
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"STUDENT", "LECTURER"});
        JTextField idF = new JTextField(6), nameF = new JTextField(10), emailF = new JTextField(12), passF = new JTextField(6), searchF = new JTextField(8);
        JButton addBtn = new JButton("Add"), updateBtn = new JButton("Update Selected"), delBtn = new JButton("Delete Selected"), searchBtn = new JButton("Search");

        controls.add(roleBox);
        controls.add(new JLabel("ID:")); controls.add(idF);
        controls.add(new JLabel("Name:")); controls.add(nameF);
        controls.add(new JLabel("Email:")); controls.add(emailF);
        controls.add(new JLabel("Pass:")); controls.add(passF);
        controls.add(addBtn); controls.add(updateBtn); controls.add(delBtn);

        JPanel searchBar = new JPanel();
        searchBar.add(new JLabel("Search Name/ID:")); searchBar.add(searchF); searchBar.add(searchBtn);
        p.add(searchBar, BorderLayout.NORTH);
        p.add(controls, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> {
            User u = roleBox.getSelectedItem().equals("STUDENT")
                    ? new Student(idF.getText().trim(), nameF.getText().trim(), emailF.getText().trim(), passF.getText().trim())
                    : new Lecturer(idF.getText().trim(), nameF.getText().trim(), emailF.getText().trim(), passF.getText().trim());
            if (SystemManager.addUser(u)) refreshAllTables();
            else JOptionPane.showMessageDialog(this, "User ID already exists!");
        });

        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                User u = SystemManager.findUserById(userModel.getValueAt(row, 1).toString());
                if (u != null) {
                    if (!nameF.getText().isBlank()) u.setName(nameF.getText().trim());
                    if (!emailF.getText().isBlank()) u.setEmail(emailF.getText().trim());
                    if (!passF.getText().isBlank()) u.setPassword(passF.getText().trim());
                    SystemManager.save(); refreshAllTables();
                }
            }
        });

        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                SystemManager.deleteUser(userModel.getValueAt(row, 1).toString());
                refreshAllTables();
            }
        });

        searchBtn.addActionListener(e -> {
            String q = searchF.getText().trim().toLowerCase();
            userModel.setRowCount(0);
            for (User u : SystemManager.users) {
                if (u.getId().toLowerCase().contains(q) || u.getName().toLowerCase().contains(q)) {
                    userModel.addRow(new Object[]{u.getRole(), u.getId(), u.getName(), u.getEmail()});
                }
            }
        });
        return p;
    }

    private JPanel createCoursesPanel() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        courseModel = new DefaultTableModel(new String[]{"Course Code", "Title", "Credit Hours"}, 0);
        JTable table = new JTable(courseModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controls = new JPanel();
        JTextField codeF = new JTextField(7), titleF = new JTextField(14), creditsF = new JTextField(4), searchF = new JTextField(8);
        JButton addBtn = new JButton("Add Course"), updateBtn = new JButton("Update Selected"), delBtn = new JButton("Delete"), searchBtn = new JButton("Search");
        controls.add(new JLabel("Code:")); controls.add(codeF);
        controls.add(new JLabel("Title:")); controls.add(titleF);
        controls.add(new JLabel("Credits:")); controls.add(creditsF);
        controls.add(addBtn); controls.add(updateBtn); controls.add(delBtn);

        JPanel top = new JPanel();
        top.add(new JLabel("Search Code/Title:")); top.add(searchF); top.add(searchBtn);
        p.add(top, BorderLayout.NORTH);
        p.add(controls, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> {
            try {
                Course c = new Course(codeF.getText().trim(), titleF.getText().trim(), Integer.parseInt(creditsF.getText().trim()));
                if (SystemManager.addCourse(c)) refreshAllTables();
                else JOptionPane.showMessageDialog(this, "Course Code already exists!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid input!"); }
        });

        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                Course c = SystemManager.findCourseByCode(courseModel.getValueAt(row, 0).toString());
                if (c != null) {
                    if (!titleF.getText().isBlank()) c.setTitle(titleF.getText().trim());
                    if (!creditsF.getText().isBlank()) c.setCreditHours(Integer.parseInt(creditsF.getText().trim()));
                    SystemManager.save(); refreshAllTables();
                }
            }
        });

        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) { SystemManager.deleteCourse(courseModel.getValueAt(row, 0).toString()); refreshAllTables(); }
        });

        searchBtn.addActionListener(e -> {
            String q = searchF.getText().trim().toLowerCase();
            courseModel.setRowCount(0);
            for (Course c : SystemManager.courses) {
                if (c.getCourseCode().toLowerCase().contains(q) || c.getTitle().toLowerCase().contains(q)) {
                    courseModel.addRow(new Object[]{c.getCourseCode(), c.getTitle(), c.getCreditHours()});
                }
            }
        });
        return p;
    }

    private JPanel createSectionsPanel() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        sectionModel = new DefaultTableModel(new String[]{"Section ID", "Course", "Lecturer ID", "Schedule", "Capacity", "Enrolled"}, 0);
        JTable table = new JTable(sectionModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controls = new JPanel();
        JTextField secIdF = new JTextField(6), cCodeF = new JTextField(6), lecIdF = new JTextField(5), startF = new JTextField(3), endF = new JTextField(3), capF = new JTextField(3);
        JComboBox<String> dayBox = new JComboBox<>(new String[]{"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday"});
        JButton addBtn = new JButton("Create Section"), delBtn = new JButton("Delete");

        controls.add(new JLabel("SecID:")); controls.add(secIdF);
        controls.add(new JLabel("Course:")); controls.add(cCodeF);
        controls.add(new JLabel("LecID:")); controls.add(lecIdF);
        controls.add(dayBox);
        controls.add(new JLabel("Start:")); controls.add(startF);
        controls.add(new JLabel("End:")); controls.add(endF);
        controls.add(new JLabel("Max:")); controls.add(capF);
        controls.add(addBtn); controls.add(delBtn);
        p.add(controls, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> {
            try {
                Section s = new Section(secIdF.getText().trim(), cCodeF.getText().trim(), lecIdF.getText().trim(),
                        dayBox.getSelectedItem().toString(), Integer.parseInt(startF.getText().trim()),
                        Integer.parseInt(endF.getText().trim()), Integer.parseInt(capF.getText().trim()));
                if (SystemManager.addSection(s)) refreshAllTables();
                else JOptionPane.showMessageDialog(this, "Check Section ID, Course Code, or Lecturer ID!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid section fields!"); }
        });

        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) { SystemManager.deleteSection(sectionModel.getValueAt(row, 0).toString()); refreshAllTables(); }
        });
        return p;
    }

    private JPanel createReportsPanel() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        reportModel = new DefaultTableModel(new String[]{"Section ID", "Course", "Lecturer", "Registered Students", "Max Capacity", "Available Seats", "Student IDs"}, 0);
        JTable table = new JTable(reportModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton refreshBtn = new JButton("Generate / Refresh Reports");
        refreshBtn.addActionListener(e -> refreshAllTables());
        p.add(refreshBtn, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createProfilePanel() {
        JPanel p = new JPanel(new GridLayout(5, 2, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(30, 150, 150, 150));
        User u = SystemManager.currentUser;
        JTextField idF = new JTextField(u.getId()); idF.setEditable(false);
        JTextField nameF = new JTextField(u.getName());
        JTextField emailF = new JTextField(u.getEmail());
        JTextField passF = new JTextField(u.getPassword());
        JButton saveBtn = new JButton("Update Personal Info");

        p.add(new JLabel("ID (Cannot be changed):")); p.add(idF);
        p.add(new JLabel("Name:")); p.add(nameF);
        p.add(new JLabel("Email:")); p.add(emailF);
        p.add(new JLabel("Password:")); p.add(passF);
        p.add(new JLabel("")); p.add(saveBtn);

        saveBtn.addActionListener(e -> {
            SystemManager.updatePersonalInfo(u, nameF.getText().trim(), emailF.getText().trim(), passF.getText().trim());
            JOptionPane.showMessageDialog(this, "Profile updated!");
        });
        return p;
    }

    private void refreshAllTables() {
        userModel.setRowCount(0);
        for (User u : SystemManager.users) userModel.addRow(new Object[]{u.getRole(), u.getId(), u.getName(), u.getEmail()});

        courseModel.setRowCount(0);
        for (Course c : SystemManager.courses) courseModel.addRow(new Object[]{c.getCourseCode(), c.getTitle(), c.getCreditHours()});

        sectionModel.setRowCount(0);
        reportModel.setRowCount(0);
        for (Section s : SystemManager.sections) {
            sectionModel.addRow(new Object[]{s.getSectionId(), s.getCourseCode(), s.getLecturerId(), s.getScheduleText(), s.getMaxCapacity(), s.getEnrolledStudentIds().size()});
            User lec = SystemManager.findUserById(s.getLecturerId());
            String lecName = lec != null ? lec.getName() : s.getLecturerId();
            reportModel.addRow(new Object[]{s.getSectionId(), s.getCourseCode(), lecName, s.getEnrolledStudentIds().size(), s.getMaxCapacity(), s.getAvailableSeats(), String.join(", ", s.getEnrolledStudentIds())});
        }
    }
}
