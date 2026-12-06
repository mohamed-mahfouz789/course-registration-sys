package com.mycompany.courseregistrationsystem;

import com.mycompany.courseregistrationsystem.gui.LoginFrame;
import com.mycompany.courseregistrationsystem.services.SystemManager;

public class CourseRegistrationSystem {
    public static void main(String[] args) {
        SystemManager.init();
        new LoginFrame().setVisible(true);
    }
}