package com.internshiptracking.main;

import com.internshiptracking.gui.LoginFrame;
import com.internshiptracking.services.AuthenticationService;

import javax.swing.SwingUtilities;

public final class Application {

    private Application() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new LoginFrame(new AuthenticationService()).setVisible(true));
    }
}

