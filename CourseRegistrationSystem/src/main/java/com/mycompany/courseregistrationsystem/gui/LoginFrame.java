package com.mycompany.courseregistrationsystem.gui;

import com.mycompany.courseregistrationsystem.models.User;
import com.mycompany.courseregistrationsystem.services.SystemManager;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField idField = new JTextField(15);
    private final JPasswordField passField = new JPasswordField(15);

    public LoginFrame() {
        setTitle("University Course Registration System - Login");
        setSize(420, 260);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel header = new JLabel("Helwan University - Course Registration", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        form.add(new JLabel("User ID:"));
        form.add(idField);
        form.add(new JLabel("Password:"));
        form.add(passField);

        JButton loginBtn = new JButton("Login");
        form.add(new JLabel(""));
        form.add(loginBtn);
        add(form, BorderLayout.CENTER);

        JLabel hint = new JLabel("Sample IDs: A01 (Admin), L01 (Lecturer), S01 (Student) | Pass: 1234", SwingConstants.CENTER);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setBorder(BorderFactory.createEmptyBorder(0, 5, 10, 5));
        add(hint, BorderLayout.SOUTH);

        loginBtn.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String id = idField.getText();
        String pass = new String(passField.getPassword());
        User user = SystemManager.login(id, pass);

        if (user == null) {
            JOptionPane.showMessageDialog(this, "Invalid ID or Password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        dispose();
        if (user.getRole().equals("ADMIN")) {
            new AdminDashboard().setVisible(true);
        } else if (user.getRole().equals("STUDENT")) {
            new StudentDashboard().setVisible(true);
        } else if (user.getRole().equals("LECTURER")) {
            new LecturerDashboard().setVisible(true);
        }
    }
}