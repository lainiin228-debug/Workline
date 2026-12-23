package ru.jobplatform.ui;

import ru.jobplatform.application.CompanyService;
import ru.jobplatform.domain.Company;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class CompaniesPanel extends JPanel {
    private final CompanyService service;
    private final CompanyTableModel model = new CompanyTableModel();
    private final JTable table = new JTable(model);
    private final JLabel message = new JLabel(" ");

    public CompaniesPanel(CompanyService service) {
        this.service = service;
        setLayout(new BorderLayout(0, 16));
        setBackground(AppStyle.BACKGROUND);
        setBorder(new EmptyBorder(22, 28, 18, 28));
        add(createToolbar(), BorderLayout.NORTH);
        add(createTableCard(), BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);
        refresh();
    }

    private JPanel createToolbar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel description = new JLabel("Управляйте компаниями, размещающими вакансии");
        description.setFont(AppStyle.BODY);
        description.setForeground(AppStyle.MUTED);
        panel.add(description, BorderLayout.WEST);
        JButton add = AppStyle.button("＋  Добавить компанию", true);
        add.addActionListener(event -> editCompany(null));
        panel.add(add, BorderLayout.EAST);
        return panel;
    }

    private JPanel createTableCard() {
        JPanel card = AppStyle.card();
        AppStyle.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        actions.setBackground(AppStyle.SURFACE);
        JButton reload = AppStyle.button("Обновить", false);
        JButton edit = AppStyle.button("Изменить", false);
        JButton delete = AppStyle.button("Удалить", false);
        actions.add(reload);
        actions.add(edit);
        actions.add(delete);
        card.add(actions, BorderLayout.SOUTH);
        reload.addActionListener(event -> refresh());
        edit.addActionListener(event -> editSelected());
        delete.addActionListener(event -> deleteSelected());
        return card;
    }

    private void refresh() {
        message.setText("Загружаю компании…");
        new DbTask<List<Company>>("load-companies", () -> service.findAll(), new DbTask.Callback<List<Company>>() {
            @Override public void success(List<Company> result) {
                model.setRows(result);
                message.setText(result.size() + " компаний");
            }
            @Override public void failure(Exception error) { showError(error); }
        }).start();
    }

    private Company selectedCompany() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.getCompany(table.convertRowIndexToModel(row));
    }

    private void editSelected() {
        Company company = selectedCompany();
        if (company == null) { showInfo("Выберите компанию в таблице."); return; }
        editCompany(company);
    }

    private void editCompany(Company original) {
        JTextField name = new JTextField(original == null ? "" : original.getName(), 26);
        JTextField city = new JTextField(26);
        JTextField industry = new JTextField(26);
        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.add(new JLabel("Название компании"));
        form.add(name);
        if (original == null) {
            form.add(new JLabel("Город (необязательно)"));
            form.add(city);
            form.add(new JLabel("Отрасль (необязательно)"));
            form.add(industry);
        }
        int result = JOptionPane.showConfirmDialog(this, form,
                original == null ? "Новая компания" : "Изменить компанию",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        try {
            if (name.getText().trim().isEmpty()) {
                showInfo("Введите название компании.");
                return;
            }
        } catch (RuntimeException error) {
            showError(error);
            return;
        }

        new DbTask<Void>("save-company", () -> {
            if (original == null) {
                service.create(name.getText(), city.getText(), industry.getText());
            } else {
                service.update(original.getId(), name.getText(), null, null);
            }
            return null;
        }, new DbTask.Callback<Void>() {
            @Override public void success(Void value) {
                message.setText(original == null ? "Компания добавлена" : "Название обновлено");
                refresh();
            }
            @Override public void failure(Exception error) { showError(error); }
        }).start();
    }

    private void deleteSelected() {
        Company company = selectedCompany();
        if (company == null) { showInfo("Выберите компанию в таблице."); return; }
        int answer = JOptionPane.showConfirmDialog(this,
                "Удалить компанию «" + company.getName() + "»?\nКомпанию с вакансиями удалить нельзя.",
                "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        new DbTask<Void>("delete-company", () -> {
            service.delete(company.getId());
            return null;
        }, new DbTask.Callback<Void>() {
            @Override public void success(Void value) { refresh(); }
            @Override public void failure(Exception error) { showError(error); }
        }).start();
    }

    private void showInfo(String text) {
        JOptionPane.showMessageDialog(this, text, "Компании", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(Exception error) {
        message.setText("Ошибка при работе с базой данных");
        JOptionPane.showMessageDialog(this, error.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
