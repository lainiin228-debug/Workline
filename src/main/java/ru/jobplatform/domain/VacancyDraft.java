package ru.jobplatform.domain;

import java.math.BigDecimal;

/** Validated input for creating or updating a vacancy. */
public class VacancyDraft {
    public final long companyId;
    public final String title;
    public final String description;
    public final String employmentType;
    public final String workFormat;
    public final String city;
    public final BigDecimal salaryMin;
    public final BigDecimal salaryMax;
    public final String currency;
    public final String status;

    public VacancyDraft(long companyId, String title, String description,
                        String employmentType, String workFormat, String city,
                        BigDecimal salaryMin, BigDecimal salaryMax, String currency, String status) {
        if (companyId <= 0) throw new IllegalArgumentException("Выберите компанию.");
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Укажите название вакансии.");
        if (description == null || description.trim().isEmpty()) throw new IllegalArgumentException("Добавьте описание вакансии.");
        if ((salaryMin != null && salaryMin.signum() < 0) || (salaryMax != null && salaryMax.signum() < 0)) {
            throw new IllegalArgumentException("Зарплата не может быть отрицательной.");
        }
        if (salaryMin != null && salaryMax != null && salaryMin.compareTo(salaryMax) > 0) {
            throw new IllegalArgumentException("Минимальная зарплата выше максимальной.");
        }
        this.companyId = companyId;
        this.title = title.trim();
        this.description = description.trim();
        this.employmentType = employmentType;
        this.workFormat = workFormat;
        this.city = blankToNull(city);
        this.salaryMin = salaryMin;
        this.salaryMax = salaryMax;
        this.currency = blankToNull(currency);
        this.status = status;
    }

    private static String blankToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
