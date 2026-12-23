package ru.jobplatform.ui;

import ru.jobplatform.domain.Company;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class CompanyTableModel extends AbstractTableModel {
    private final String[] columns = {"ID", "Компания"};
    private List<Company> rows = new ArrayList<Company>();

    public void setRows(List<Company> companies) {
        rows = new ArrayList<Company>(companies);
        fireTableDataChanged();
    }

    public Company getCompany(int row) { return rows.get(row); }
    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return columns.length; }
    @Override public String getColumnName(int column) { return columns[column]; }
    @Override public Object getValueAt(int row, int column) {
        Company company = rows.get(row);
        return column == 0 ? company.getId() : company.getName();
    }
}
