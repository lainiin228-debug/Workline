package ru.jobplatform.application;

import ru.jobplatform.domain.Company;
import ru.jobplatform.domain.Vacancy;
import ru.jobplatform.domain.VacancyDraft;
import java.util.List;

public class VacancyService {
    private final VacancyRepository repository;
    public VacancyService(VacancyRepository repository) { this.repository = repository; }
    public List<Vacancy> search(String query, boolean publishedOnly) throws Exception {
        return repository.search(query == null ? "" : query.trim(), publishedOnly);
    }
    public List<Company> companies() throws Exception { return repository.findCompanies(); }
    public void create(VacancyDraft draft) throws Exception { repository.create(draft); }
    public void update(long id, VacancyDraft draft) throws Exception { repository.update(id, draft); }
    public void delete(long id) throws Exception { repository.delete(id); }
}
