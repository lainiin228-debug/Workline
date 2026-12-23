package ru.jobplatform.application;

import ru.jobplatform.domain.ApplicationRecord;
import java.util.Arrays;
import java.util.List;

public class ApplicationService {
    private static final List<String> ALLOWED_STATUSES = Arrays.asList(
            "submitted", "reviewing", "interview", "offer", "rejected", "withdrawn", "hired");
    private final ApplicationRepository repository;

    public ApplicationService(ApplicationRepository repository) { this.repository = repository; }
    public List<ApplicationRecord> findAll() throws Exception { return repository.findAll(); }

    public void changeStatus(long id, String status) throws Exception {
        if (!ALLOWED_STATUSES.contains(status)) throw new IllegalArgumentException("Недопустимый статус отклика.");
        repository.changeStatus(id, status);
    }

    public void submit(long vacancyId, long candidateId, String coverLetter) throws Exception {
        if (vacancyId <= 0 || candidateId <= 0) throw new IllegalArgumentException("Не удалось определить вакансию или кандидата.");
        repository.submit(vacancyId, candidateId, coverLetter == null ? null : coverLetter.trim());
    }
}
