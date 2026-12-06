package com.mycompany.courseregistrationsystem.gui;

import com.mycompany.courseregistrationsystem.models.*;
import com.mycompany.courseregistrationsystem.services.SystemManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class LecturerDashboard extends JFrame {
    

    public LecturerDashboard() {
        setTitle("Lecturer Dashboard - " + SystemManager.currentUser.getName());
        setSize(750, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        top.add(new JLabel("Welcome Lecturer: " + SystemManager.currentUser.getName() + " (" + SystemManager.currentUser.getId() + ")"), BorderLayout.WEST);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> { SystemManager.logout(); dispose(); new LoginFrame().setVisible(true); });
        top.add(logoutBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("My Assigned Sections & Students", createAssignedPanel());
        tabs.addTab("My Profile", createProfilePanel());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createAssignedPanel() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        DefaultTableModel secModel = new DefaultTableModel(new String[]{"Section ID", "Course Code", "Course Title", "Schedule", "Enrolled Count", "Max Capacity"}, 0);
        JTable secTable = new JTable(secModel);

        DefaultTableModel stuModel = new DefaultTableModel(new String[]{"Student ID", "Student Name", "Email"}, 0);
        JTable stuTable = new JTable(stuModel);

        for (Section s : SystemManager.sections) {
            if (s.getLecturerId().equalsIgnoreCase(SystemManager.currentUser.getId())) {
                Course c = SystemManager.findCourseByCode(s.getCourseCode());
                secModel.addRow(new Object[]{s.getSectionId(), s.getCourseCode(), c != null ? c.getTitle() : "", s.getScheduleText(), s.getEnrolledStudentIds().size(), s.getMaxCapacity()});
            }
        }

        secTable.getSelectionModel().addListSelectionListener(e -> {
            int row = secTable.getSelectedRow();
            if (row >= 0) {
                stuModel.setRowCount(0);
                Section s = SystemManager.findSectionById(secModel.getValueAt(row, 0).toString());
                if (s != null) {
                    for (String sid : s.getEnrolledStudentIds()) {
                        User st = SystemManager.findUserById(sid);
                        if (st != null) stuModel.addRow(new Object[]{st.getId(), st.getName(), st.getEmail()});
                    }
                }
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(secTable), new JScrollPane(stuTable));
        split.setDividerLocation(200);
        p.add(split, BorderLayout.CENTER);
        p.add(new JLabel("Click on a section above to view its registered students below."), BorderLayout.SOUTH);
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

        p.add(new JLabel("Lecturer ID (Fixed):")); p.add(idF);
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
}
