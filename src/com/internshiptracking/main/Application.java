package com.internshiptracking.main;

import com.internshiptracking.gui.LoginFrame;
import com.internshiptracking.services.AuthenticationService;
import com.internshiptracking.services.MongoConnection;
import com.internshiptracking.services.MongoInternshipRepository;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.util.concurrent.CountDownLatch;

public final class Application {

    private Application() {
    }

    public static void main(String[] args) {
        CountDownLatch applicationStarted = new CountDownLatch(1);
        Thread.setDefaultUncaughtExceptionHandler((thread, exception) ->
                exception.printStackTrace(System.err));
        SwingUtilities.invokeLater(() -> {
            try {
                if (GraphicsEnvironment.isHeadless()) {
                    throw new IllegalStateException(
                            "A graphical display is unavailable. Run this application from a desktop session.");
                }
                MongoConnection connection = new MongoConnection();
                new MongoInternshipRepository(connection.database()).seedDemoData();
                LoginFrame loginFrame =
                        new LoginFrame(new AuthenticationService(connection), connection);
                loginFrame.setVisible(true);
                loginFrame.toFront();
                loginFrame.requestFocus();
            } catch (RuntimeException exception) {
                exception.printStackTrace(System.err);
                if (!GraphicsEnvironment.isHeadless()) {
                    javax.swing.JOptionPane.showMessageDialog(
                            null,
                            "Application startup failed.\n\n" + exception.getMessage(),
                            "Startup failed",
                            javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            } catch (NoClassDefFoundError exception) {
                exception.printStackTrace(System.err);
                showDemoLogin();
            } finally {
                applicationStarted.countDown();
            }
        });
        try {
            applicationStarted.await();
            new CountDownLatch(1).await();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Application startup was interrupted.", exception);
        }
    }

    private static void showDemoLogin() {
        LoginFrame loginFrame = new LoginFrame(new AuthenticationService());
        loginFrame.setVisible(true);
        loginFrame.toFront();
        loginFrame.requestFocus();
    }
}
