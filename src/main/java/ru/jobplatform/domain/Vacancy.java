package ru.jobplatform.domain;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class Vacancy {
    private final long id;
    private final long companyId;
    private final String companyName;
    private final String title;
    private final String employmentType;
    private final String workFormat;
    private final String city;
    private final BigDecimal salaryMin;
    private final BigDecimal salaryMax;
    private final String currency;
    private final String status;
    private final OffsetDateTime publishedAt;

    public Vacancy(long id, long companyId, String companyName, String title,
                   String employmentType, String workFormat, String city,
                   BigDecimal salaryMin, BigDecimal salaryMax, String currency,
                   String status, OffsetDateTime publishedAt) {
        this.id = id;
        this.companyId = companyId;
        this.companyName = companyName;
        this.title = title;
        this.employmentType = employmentType;
        this.workFormat = workFormat;
        this.city = city;
        this.salaryMin = salaryMin;
        this.salaryMax = salaryMax;
        this.currency = currency;
        this.status = status;
        this.publishedAt = publishedAt;
    }

    public long getId() { return id; }
    public long getCompanyId() { return companyId; }
    public String getCompanyName() { return companyName; }
    public String getTitle() { return title; }
    public String getEmploymentType() { return employmentType; }
    public String getWorkFormat() { return workFormat; }
    public String getCity() { return city; }
    public BigDecimal getSalaryMin() { return salaryMin; }
    public BigDecimal getSalaryMax() { return salaryMax; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public OffsetDateTime getPublishedAt() { return publishedAt; }

    public String getSalaryLabel() {
        if (salaryMin == null && salaryMax == null) return "Не указана";
        String unit = currency == null ? "" : " " + currency.trim();
        if (salaryMin == null) return "до " + format(salaryMax) + unit;
        if (salaryMax == null) return "от " + format(salaryMin) + unit;
        return format(salaryMin) + " – " + format(salaryMax) + unit;
    }

    private String format(BigDecimal amount) {
        return amount.stripTrailingZeros().toPlainString();
    }
}
