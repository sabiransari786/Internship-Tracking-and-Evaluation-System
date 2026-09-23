package com.internshiptracking.model;

public class IndustrySupervisor extends User {

    private String organization;

    public IndustrySupervisor(
            String userId,
            String fullName,
            String email,
            String username,
            String password,
            String organization) {
        super(userId, fullName, email, username, password);
        this.organization = organization;
    }

    @Override
    public Role getRole() {
        return Role.INDUSTRY_SUPERVISOR;
    }

    @Override
    public String getDashboardTitle() {
        return "Industry Supervisor Dashboard";
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }
}

