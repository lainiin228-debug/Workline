package ru.jobplatform.application;

import ru.jobplatform.domain.Company;
import ru.jobplatform.domain.Vacancy;
import ru.jobplatform.domain.VacancyDraft;
import java.util.List;

public interface VacancyRepository {
    List<Vacancy> search(String query, boolean publishedOnly) throws Exception;
    List<Company> findCompanies() throws Exception;
    void create(VacancyDraft draft) throws Exception;
    void update(long id, VacancyDraft draft) throws Exception;
    void delete(long id) throws Exception;
}

