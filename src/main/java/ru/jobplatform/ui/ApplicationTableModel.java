package ru.jobplatform.ui;

import ru.jobplatform.domain.ApplicationRecord;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class ApplicationTableModel extends AbstractTableModel {
    private final String[] columns = {"ID", "Вакансия", "Кандидат", "Email", "Статус", "Дата"};
    private List<ApplicationRecord> rows = new ArrayList<ApplicationRecord>();

    public void setRows(List<ApplicationRecord> applications) {
        rows = new ArrayList<ApplicationRecord>(applications);
        fireTableDataChanged();
    }

    public ApplicationRecord getApplication(int row) { return rows.get(row); }
    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int column) { return columns[column]; }
    @Override public Object getValueAt(int row, int column) {
        ApplicationRecord application = rows.get(row);
        switch (column) {
            case 0: return application.getId();
            case 1: return application.getVacancy();
            case 2: return application.getCandidate();
            case 3: return application.getEmail();
            case 4: return statusLabel(application.getStatus());
            default: return application.getDate();
        }
    }

    private String statusLabel(String status) {
        switch (status) {
            case "submitted": return "Новый";
            case "reviewing": return "На рассмотрении";
            case "interview": return "Собеседование";
            case "offer": return "Предложение";
            case "rejected": return "Отказ";
            case "withdrawn": return "Отозван";
            case "hired": return "Нанят";
            default: return status;
        }
    }
}
