package com.mycompany.courseregistrationsystem;

import com.mycompany.courseregistrationsystem.gui.LoginFrame;
import javax.swing.SwingUtilities;

public class CourseRegistrationSystem {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
