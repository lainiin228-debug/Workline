package ru.jobplatform.domain;

public class UserSession {
    private final long userId;
    private final String fullName;
    private final String email;
    private final boolean candidate;
    private final boolean recruiter;
    private final boolean admin;

    public UserSession(long userId, String fullName, String email,
                       boolean candidate, boolean recruiter, boolean admin) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.candidate = candidate;
        this.recruiter = recruiter;
        this.admin = admin;
    }

    public long getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public boolean isCandidate() { return candidate; }
    public boolean isRecruiter() { return recruiter || admin; }
    public boolean isAdmin() { return admin; }
}
