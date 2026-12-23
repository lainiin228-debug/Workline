package ru.jobplatform.domain;

public class Company {
    private final long id;
    private final String name;

    public Company(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    @Override public String toString() { return name; }
}
