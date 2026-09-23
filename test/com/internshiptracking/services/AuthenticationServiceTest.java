package com.internshiptracking.services;

import com.internshiptracking.exceptions.AuthenticationException;
import com.internshiptracking.model.Role;
import com.internshiptracking.model.User;

public final class AuthenticationServiceTest {

    private AuthenticationServiceTest() {
    }

    public static void main(String[] args) throws Exception {
        AuthenticationService service = new AuthenticationService();

        User student = service.login("student1", "student123");
        assert student.getRole() == Role.STUDENT : "Expected student role";
        assert "Student Dashboard".equals(student.getDashboardTitle());

        User administrator = service.login("admin1", "admin123");
        assert administrator.getRole() == Role.ADMINISTRATOR : "Expected admin role";

        expectAuthenticationFailure(service, "student1", "wrong-password");
        expectAuthenticationFailure(service, "", "student123");

        System.out.println("AuthenticationServiceTest passed.");
    }

    private static void expectAuthenticationFailure(
            AuthenticationService service,
            String username,
            String password) throws Exception {
        try {
            service.login(username, password);
            throw new AssertionError("Expected authentication failure.");
        } catch (AuthenticationException expected) {
            // Expected test outcome.
        }
    }
}

