package ru.jobplatform.application;

import ru.jobplatform.domain.ApplicationRecord;
import java.util.List;

public interface ApplicationRepository {
    List<ApplicationRecord> findAll() throws Exception;
    void changeStatus(long id, String status) throws Exception;
    void submit(long vacancyId, long candidateId, String coverLetter) throws Exception;
}
