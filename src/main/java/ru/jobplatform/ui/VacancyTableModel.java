package ru.jobplatform.ui;

import ru.jobplatform.domain.Vacancy;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class VacancyTableModel extends AbstractTableModel {
    private final String[] columns = {"ID", "Вакансия", "Компания", "Формат", "Город", "Зарплата", "Статус"};
    private List<Vacancy> vacancies = new ArrayList<Vacancy>();

    public void setRows(List<Vacancy> rows) {
        vacancies = new ArrayList<Vacancy>(rows);
        fireTableDataChanged();
    }

    public Vacancy get(int row) { return vacancies.get(row); }
    @Override public int getRowCount() { return vacancies.size(); }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int column) { return columns[column]; }
    @Override public Class<?> getColumnClass(int column) { return column == 0 ? Long.class : String.class; }

    @Override public Object getValueAt(int row, int column) {
        Vacancy vacancy = vacancies.get(row);
        switch (column) {
            case 0: return vacancy.getId();
            case 1: return vacancy.getTitle();
            case 2: return vacancy.getCompanyName();
            case 3: return formatLabel(vacancy.getWorkFormat());
            case 4: return vacancy.getCity() == null ? "—" : vacancy.getCity();
            case 5: return vacancy.getSalaryLabel();
            default: return statusLabel(vacancy.getStatus());
        }
    }

    private String formatLabel(String format) {
        if ("remote".equals(format)) return "Удалённо";
        if ("hybrid".equals(format)) return "Гибрид";
        if ("onsite".equals(format)) return "В офисе";
        return format == null ? "—" : format;
    }

    private String statusLabel(String status) {
        if ("published".equals(status)) return "Опубликована";
        if ("draft".equals(status)) return "Черновик";
        if ("paused".equals(status)) return "Приостановлена";
        if ("closed".equals(status)) return "Закрыта";
        return status;
    }
}

