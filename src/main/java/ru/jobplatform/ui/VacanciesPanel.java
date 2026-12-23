package ru.jobplatform.ui;

import ru.jobplatform.application.ApplicationService;
import ru.jobplatform.application.VacancyService;
import ru.jobplatform.domain.Company;
import ru.jobplatform.domain.UserSession;
import ru.jobplatform.domain.Vacancy;
import ru.jobplatform.domain.VacancyDraft;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class VacanciesPanel extends JPanel {
    private final VacancyService service;
    private final ApplicationService applications;
    private final UserSession session;
    private final VacancyTableModel model = new VacancyTableModel();
    private final JTable table = new JTable(model);
    private final JTextField search = new JTextField(26);
    private final JLabel count = new JLabel("0 записей");
    private final JLabel message = new JLabel(" ");
    private List<Company> companies = new ArrayList<Company>();

    public VacanciesPanel(VacancyService service, ApplicationService applications, UserSession session) {
        this.service = service;
        this.applications = applications;
        this.session = session;
        setLayout(new BorderLayout(0, 16));
        setBackground(AppStyle.BACKGROUND);
        setBorder(new EmptyBorder(22, 28, 18, 28));
        add(createToolbar(), BorderLayout.NORTH);
        add(createTableCard(), BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);
        refreshCompanies();
        refresh();
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        search.setFont(AppStyle.BODY);
        search.setPreferredSize(new Dimension(300, 40));
        search.putClientProperty("JTextField.placeholderText", "Название, компания или город");
        JButton find = AppStyle.button("Найти", false);
        JButton create = AppStyle.button("Добавить вакансию", true);
        JButton apply = AppStyle.button("Откликнуться", true);
        create.setVisible(session.isRecruiter());
        apply.setVisible(true);
        JPanel searchGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchGroup.setOpaque(false);
        searchGroup.add(search);
        searchGroup.add(find);
        toolbar.add(searchGroup, BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(apply);
        actions.add(create);
        toolbar.add(actions, BorderLayout.EAST);
        find.addActionListener(event -> refresh());
        search.addActionListener(event -> refresh());
        create.addActionListener(event -> editVacancy(null));
        apply.addActionListener(event -> applySelected());
        return toolbar;
    }

    private JPanel createTableCard() {
        JPanel card = AppStyle.card();
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppStyle.SURFACE);
        header.setBorder(new EmptyBorder(14, 16, 14, 16));
        JLabel title = new JLabel("Список вакансий");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(AppStyle.INK);
        count.setFont(AppStyle.BODY);
        count.setForeground(AppStyle.MUTED);
        header.add(title, BorderLayout.WEST);
        header.add(count, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        AppStyle.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        card.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        actions.setBackground(AppStyle.SURFACE);
        JButton reload = AppStyle.button("Обновить", false);
        JButton edit = AppStyle.button("Изменить", false);
        JButton delete = AppStyle.button("Удалить", false);
        edit.setVisible(session.isRecruiter());
        delete.setVisible(session.isRecruiter());
        actions.add(reload);
        actions.add(edit);
        actions.add(delete);
        card.add(actions, BorderLayout.SOUTH);
        reload.addActionListener(event -> refresh());
        edit.addActionListener(event -> editSelected());
        delete.addActionListener(event -> deleteSelected());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2 && session.isRecruiter()) editSelected();
            }
        });
        return card;
    }

    public void refreshCompanies() {
        if (!session.isRecruiter()) return;
        new DbTask<List<Company>>("load-companies", () -> service.companies(), new DbTask.Callback<List<Company>>() {
            @Override public void success(List<Company> result) { companies = result; }
            @Override public void failure(Exception error) { showError(error); }
        }).start();
    }

    private void refresh() {
        String query = search.getText().trim();
        message.setText("Загружаю вакансии…");
        new DbTask<List<Vacancy>>("search-vacancies",
                () -> service.search(query, !session.isRecruiter()), new DbTask.Callback<List<Vacancy>>() {
            @Override public void success(List<Vacancy> result) {
                model.setRows(result);
                count.setText(result.size() + " записей");
                message.setText("Список обновлён");
            }
            @Override public void failure(Exception error) { showError(error); }
        }).start();
    }

    private Vacancy selectedVacancy() {
        int selectedRow = table.getSelectedRow();
        return selectedRow < 0 ? null : model.get(table.convertRowIndexToModel(selectedRow));
    }

    private void editSelected() {
        Vacancy vacancy = selectedVacancy();
        if (vacancy == null) { showInfo("Выберите вакансию в таблице."); return; }
        editVacancy(vacancy);
    }

    private void editVacancy(Vacancy original) {
        if (companies.isEmpty()) {
            showInfo("Добавьте компанию во вкладке «Компании», прежде чем создавать вакансию.");
            return;
        }
        VacancyDialog dialog = new VacancyDialog(SwingUtilities.getWindowAncestor(this),
                original == null ? "Новая вакансия" : "Изменить вакансию", companies, original);
        dialog.setVisible(true);
        VacancyDraft draft = dialog.getResult();
        if (draft == null) return;
        new DbTask<Void>("save-vacancy", () -> {
            if (original == null) service.create(draft);
            else service.update(original.getId(), draft);
            return null;
        }, new DbTask.Callback<Void>() {
            @Override public void success(Void value) { message.setText("Вакансия сохранена"); refresh(); }
            @Override public void failure(Exception error) { showError(error); }
        }).start();
    }

    private void applySelected() {
        Vacancy vacancy = selectedVacancy();
        if (vacancy == null) { showInfo("Выберите вакансию, на которую хотите откликнуться."); return; }
        JTextArea letter = new JTextArea(5, 32);
        letter.setLineWrap(true);
        letter.setWrapStyleWord(true);
        int answer = JOptionPane.showConfirmDialog(this, new JScrollPane(letter),
                "Сопроводительное письмо (необязательно)", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) return;
        new DbTask<Void>("submit-application", () -> {
            applications.submit(vacancy.getId(), session.getUserId(), letter.getText());
            return null;
        }, new DbTask.Callback<Void>() {
            @Override public void success(Void value) { message.setText("Отклик отправлен"); showInfo("Ваш отклик отправлен работодателю."); }
            @Override public void failure(Exception error) { showError(error); }
        }).start();
    }

    private void deleteSelected() {
        Vacancy vacancy = selectedVacancy();
        if (vacancy == null) { showInfo("Выберите вакансию в таблице."); return; }
        int answer = JOptionPane.showConfirmDialog(this, "Удалить вакансию «" + vacancy.getTitle() + "»?",
                "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        new DbTask<Void>("delete-vacancy", () -> { service.delete(vacancy.getId()); return null; }, new DbTask.Callback<Void>() {
            @Override public void success(Void value) { message.setText("Вакансия удалена"); refresh(); }
            @Override public void failure(Exception error) { showError(error); }
        }).start();
    }

    private void showInfo(String text) { JOptionPane.showMessageDialog(this, text, "Вакансии", JOptionPane.INFORMATION_MESSAGE); }
    private void showError(Exception error) {
        message.setText("Ошибка при работе с базой данных");
        JOptionPane.showMessageDialog(this, error.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}

