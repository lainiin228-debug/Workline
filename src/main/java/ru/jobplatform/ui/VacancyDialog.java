package ru.jobplatform.ui;

import ru.jobplatform.domain.Company;
import ru.jobplatform.domain.Vacancy;
import ru.jobplatform.domain.VacancyDraft;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class VacancyDialog extends JDialog {
    private final JComboBox<Company> company = new JComboBox<Company>();
    private final JTextField title = new JTextField(28);
    private final JTextField city = new JTextField(28);
    private final JTextField minimumSalary = new JTextField(12);
    private final JTextField maximumSalary = new JTextField(12);
    private final JTextField currency = new JTextField("KZT", 5);
    private final JComboBox<UiChoice> employmentType = new JComboBox<UiChoice>(new UiChoice[]{
            new UiChoice("full_time", "Полная занятость"),
            new UiChoice("part_time", "Частичная занятость"),
            new UiChoice("contract", "Контракт"),
            new UiChoice("internship", "Стажировка"),
            new UiChoice("temporary", "Временная работа")});
    private final JComboBox<UiChoice> workFormat = new JComboBox<UiChoice>(new UiChoice[]{
            new UiChoice("onsite", "В офисе"),
            new UiChoice("hybrid", "Гибридный формат"),
            new UiChoice("remote", "Удалённо")});
    private final JComboBox<UiChoice> status = new JComboBox<UiChoice>(new UiChoice[]{
            new UiChoice("draft", "Черновик"),
            new UiChoice("published", "Опубликована"),
            new UiChoice("paused", "Приостановлена"),
            new UiChoice("closed", "Закрыта")});
    private final JTextArea description = new JTextArea(7, 28);
    private VacancyDraft result;

    public VacancyDialog(Window owner, String heading, List<Company> companies, Vacancy existing) {
        super(owner, heading, ModalityType.APPLICATION_MODAL);
        setLayout(new BorderLayout(14, 14));
        getContentPane().setBackground(AppStyle.BACKGROUND);
        for (Company item : companies) company.addItem(item);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        add(createForm(), BorderLayout.CENTER);
        add(createActions(), BorderLayout.SOUTH);
        if (existing != null) populate(existing);
        setMinimumSize(new Dimension(560, 560));
        pack();
        setLocationRelativeTo(owner);
    }

    private JPanel createForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(10, 12, 0, 12));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 6, 5, 6);
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        int row = 0;
        addRow(form, constraints, row++, "Компания", company);
        addRow(form, constraints, row++, "Название вакансии", title);
        addRow(form, constraints, row++, "Тип занятости", employmentType);
        addRow(form, constraints, row++, "Формат работы", workFormat);
        addRow(form, constraints, row++, "Город", city);

        JPanel salary = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        salary.setOpaque(false);
        salary.add(new JLabel("от"));
        salary.add(minimumSalary);
        salary.add(new JLabel("до"));
        salary.add(maximumSalary);
        salary.add(currency);
        addRow(form, constraints, row++, "Зарплата", salary);
        addRow(form, constraints, row++, "Статус вакансии", status);
        addRow(form, constraints, row, "Описание", new JScrollPane(description));
        return form;
    }

    private void addRow(JPanel form, GridBagConstraints constraints, int row, String label, Component input) {
        constraints.gridy = row;
        constraints.gridx = 0;
        constraints.weightx = 0;
        form.add(new JLabel(label), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        form.add(input, constraints);
    }

    private JPanel createActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        actions.setOpaque(false);
        JButton cancel = AppStyle.button("Отмена", false);
        JButton save = AppStyle.button("Сохранить", true);
        cancel.addActionListener(event -> dispose());
        save.addActionListener(event -> saveDraft());
        actions.add(cancel);
        actions.add(save);
        return actions;
    }

    private void populate(Vacancy vacancy) {
        for (int index = 0; index < company.getItemCount(); index++) {
            if (company.getItemAt(index).getId() == vacancy.getCompanyId()) {
                company.setSelectedIndex(index);
                break;
            }
        }
        title.setText(vacancy.getTitle());
        city.setText(vacancy.getCity());
        minimumSalary.setText(vacancy.getSalaryMin() == null ? "" : vacancy.getSalaryMin().toPlainString());
        maximumSalary.setText(vacancy.getSalaryMax() == null ? "" : vacancy.getSalaryMax().toPlainString());
        currency.setText(vacancy.getCurrency() == null ? "KZT" : vacancy.getCurrency().trim());
        employmentType.setSelectedIndex(UiChoice.indexOf(employmentType, vacancy.getEmploymentType()));
        workFormat.setSelectedIndex(UiChoice.indexOf(workFormat, vacancy.getWorkFormat()));
        status.setSelectedIndex(UiChoice.indexOf(status, vacancy.getStatus()));
    }

    private void saveDraft() {
        try {
            Company selectedCompany = (Company) company.getSelectedItem();
            result = new VacancyDraft(
                    selectedCompany == null ? 0 : selectedCompany.getId(),
                    title.getText(), description.getText(), selectedValue(employmentType), selectedValue(workFormat),
                    city.getText(), parseSalary(minimumSalary.getText()), parseSalary(maximumSalary.getText()),
                    currency.getText().trim().toUpperCase(), selectedValue(status));
            dispose();
        } catch (IllegalArgumentException error) {
            JOptionPane.showMessageDialog(this, error.getMessage(), "Проверьте данные", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String selectedValue(JComboBox<UiChoice> combo) {
        UiChoice choice = (UiChoice) combo.getSelectedItem();
        return choice == null ? null : choice.getValue();
    }

    private BigDecimal parseSalary(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return new BigDecimal(value.trim().replace(',', '.'));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Введите зарплату числом.");
        }
    }

    public VacancyDraft getResult() { return result; }
}
