package ru.jobplatform.application;

import ru.jobplatform.domain.Company;
import java.util.List;

public interface CompanyRepository {
    List<Company> findAll() throws Exception;
    void create(String name, String city, String industry) throws Exception;
    void update(long id, String name, String city, String industry) throws Exception;
    void delete(long id) throws Exception;
}
