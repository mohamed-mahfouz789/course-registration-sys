package com.mycompany.courseregistrationsystem.gui;

import com.mycompany.courseregistrationsystem.models.*;
import com.mycompany.courseregistrationsystem.services.SystemManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class StudentDashboard extends JFrame {
    
    private DefaultTableModel availModel, myModel;

    public StudentDashboard() {
        setTitle("Student Dashboard - " + SystemManager.currentUser.getName());
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        top.add(new JLabel("Welcome Student: " + SystemManager.currentUser.getName() + " (" + SystemManager.currentUser.getId() + ")"), BorderLayout.WEST);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> { SystemManager.logout(); dispose(); new LoginFrame().setVisible(true); });
        top.add(logoutBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Available Sections (Register)", createRegisterPanel());
        tabs.addTab("My Weekly Schedule (Withdraw)", createSchedulePanel());
        tabs.addTab("My Profile", createProfilePanel());
        add(tabs, BorderLayout.CENTER);
        refreshTables();
    }

    private JPanel createRegisterPanel() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        availModel = new DefaultTableModel(new String[]{"Section ID", "Course Code", "Course Title", "Credits", "Lecturer", "Schedule", "Available Seats"}, 0);
        JTable table = new JTable(availModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton regBtn = new JButton("Register Selected Section");
        regBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a section first!"); return; }
            String secId = availModel.getValueAt(row, 0).toString();
            String result = SystemManager.registerStudentInSection(SystemManager.currentUser.getId(), secId);
            if (result.equals("SUCCESS")) {
                JOptionPane.showMessageDialog(this, "Registered successfully in " + secId + "!");
                refreshTables();
            } else {
                JOptionPane.showMessageDialog(this, result, "Registration Rejected", JOptionPane.WARNING_MESSAGE);
            }
        });
        p.add(regBtn, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createSchedulePanel() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        myModel = new DefaultTableModel(new String[]{"Section ID", "Course Code", "Course Title", "Day", "Time", "Credits"}, 0);
        JTable table = new JTable(myModel);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton withdrawBtn = new JButton("Withdraw from Selected Course");
        withdrawBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            String secId = myModel.getValueAt(row, 0).toString();
            if (SystemManager.withdrawStudentFromSection(SystemManager.currentUser.getId(), secId)) {
                JOptionPane.showMessageDialog(this, "Withdrawn from " + secId);
                refreshTables();
            }
        });
        p.add(withdrawBtn, BorderLayout.SOUTH);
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

        p.add(new JLabel("Student ID (Fixed):")); p.add(idF);
        p.add(new JLabel("Name:")); p.add(nameF);
        p.add(new JLabel("Email:")); p.add(emailF);
        p.add(new JLabel("Password:")); p.add(passF);
        p.add(new JLabel("")); p.add(saveBtn);

        saveBtn.addActionListener(e -> {
            SystemManager.updatePersonalInfo(u, nameF.getText().trim(), emailF.getText().trim(), passF.getText().trim());
            JOptionPane.showMessageDialog(this, "Personal info updated!");
        });
        return p;
    }

    private void refreshTables() {
        availModel.setRowCount(0);
        myModel.setRowCount(0);
        String sid = SystemManager.currentUser.getId();
        for (Section s : SystemManager.sections) {
            Course c = SystemManager.findCourseByCode(s.getCourseCode());
            User lec = SystemManager.findUserById(s.getLecturerId());
            String title = c != null ? c.getTitle() : "";
            int credits = c != null ? c.getCreditHours() : 0;
            String lecName = lec != null ? lec.getName() : s.getLecturerId();

            availModel.addRow(new Object[]{s.getSectionId(), s.getCourseCode(), title, credits, lecName, s.getScheduleText(), s.getAvailableSeats() + "/" + s.getMaxCapacity()});
            if (s.getEnrolledStudentIds().contains(sid)) {
                myModel.addRow(new Object[]{s.getSectionId(), s.getCourseCode(), title, s.getDay(), s.getStartHour() + ":00 - " + s.getEndHour() + ":00", credits});
            }
        }
    }
}
