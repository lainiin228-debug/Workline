package ru.jobplatform.application;

import ru.jobplatform.domain.Company;
import java.util.List;

public class CompanyService {
    private final CompanyRepository repository;

    public CompanyService(CompanyRepository repository) {
        this.repository = repository;
    }

    public List<Company> findAll() throws Exception { return repository.findAll(); }

    public void create(String name, String city, String industry) throws Exception {
        validateName(name);
        repository.create(name.trim(), emptyToNull(city), emptyToNull(industry));
    }

    public void update(long id, String name, String city, String industry) throws Exception {
        validateName(name);
        repository.update(id, name.trim(), emptyToNull(city), emptyToNull(industry));
    }

    public void delete(long id) throws Exception { repository.delete(id); }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Введите название компании.");
        }
    }

    private String emptyToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
