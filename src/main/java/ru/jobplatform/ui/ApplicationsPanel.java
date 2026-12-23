package ru.jobplatform.ui;

import ru.jobplatform.application.ApplicationService;
import ru.jobplatform.domain.ApplicationRecord;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class ApplicationsPanel extends JPanel {
    private final ApplicationService service;
    private final ApplicationTableModel model = new ApplicationTableModel();
    private final JTable table = new JTable(model);
    private final JLabel message = new JLabel(" ");
    private final JComboBox<UiChoice> status = new JComboBox<UiChoice>(new UiChoice[]{
            new UiChoice("submitted", "Новый отклик"),
            new UiChoice("reviewing", "На рассмотрении"),
            new UiChoice("interview", "Собеседование"),
            new UiChoice("offer", "Предложение о работе"),
            new UiChoice("rejected", "Отказ"),
            new UiChoice("withdrawn", "Отозван кандидатом"),
            new UiChoice("hired", "Принят на работу")});

    public ApplicationsPanel(ApplicationService service) {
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
        JLabel description = new JLabel("Выберите отклик и укажите текущий этап отбора кандидата");
        description.setFont(AppStyle.BODY);
        description.setForeground(AppStyle.MUTED);
        panel.add(description, BorderLayout.WEST);
        JButton refreshButton = AppStyle.button("Обновить", false);
        refreshButton.addActionListener(event -> refresh());
        panel.add(refreshButton, BorderLayout.EAST);
        return panel;
    }

    private JPanel createTableCard() {
        JPanel card = AppStyle.card();
        AppStyle.styleTable(table);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        actions.setBackground(AppStyle.SURFACE);
        JButton saveStatus = AppStyle.button("Сохранить статус", true);
        actions.add(new JLabel("Статус отклика:"));
        actions.add(status);
        actions.add(saveStatus);
        card.add(actions, BorderLayout.SOUTH);
        saveStatus.addActionListener(event -> changeStatus());
        return card;
    }

    private void refresh() {
        message.setText("Загружаю отклики…");
        new DbTask<List<ApplicationRecord>>("load-applications", () -> service.findAll(),
                new DbTask.Callback<List<ApplicationRecord>>() {
                    @Override public void success(List<ApplicationRecord> result) {
                        model.setRows(result);
                        message.setText(result.size() + " откликов");
                    }
                    @Override public void failure(Exception error) { showError(error); }
                }).start();
    }

    private void changeStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите отклик в таблице.");
            return;
        }
        ApplicationRecord application = model.getApplication(table.convertRowIndexToModel(row));
        UiChoice selectedStatus = (UiChoice) status.getSelectedItem();
        if (selectedStatus == null) return;
        new DbTask<Void>("update-application-status", () -> {
            service.changeStatus(application.getId(), selectedStatus.getValue());
            return null;
        }, new DbTask.Callback<Void>() {
            @Override public void success(Void value) { message.setText("Статус отклика обновлён"); refresh(); }
            @Override public void failure(Exception error) { showError(error); }
        }).start();
    }

    private void showError(Exception error) {
        message.setText("Ошибка при работе с базой данных");
        JOptionPane.showMessageDialog(this, error.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
