package ru.jobplatform.domain;

public class ApplicationRecord {
    private final long id;
    private final String vacancy;
    private final String candidate;
    private final String email;
    private final String status;
    private final String date;

    public ApplicationRecord(long id, String vacancy, String candidate, String email, String status, String date) {
        this.id = id;
        this.vacancy = vacancy;
        this.candidate = candidate;
        this.email = email;
        this.status = status;
        this.date = date;
    }

    public long getId() { return id; }
    public String getVacancy() { return vacancy; }
    public String getCandidate() { return candidate; }
    public String getEmail() { return email; }
    public String getStatus() { return status; }
    public String getDate() { return date; }
}
