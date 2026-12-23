package ru.jobplatform.ui;

import ru.jobplatform.application.ApplicationService;
import ru.jobplatform.application.CompanyService;
import ru.jobplatform.application.VacancyService;
import ru.jobplatform.domain.UserSession;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    private final JLabel pageTitle = AppStyle.heading("Вакансии");
    private final JLabel pageDescription = new JLabel("Публикации и поиск по вакансиям");
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pageCards = new JPanel(pageLayout);
    private final VacanciesPanel vacanciesPanel;
    private final UserSession session;
    private final JToggleButton vacanciesButton = AppStyle.navigationButton("Вакансии");
    private final JToggleButton companiesButton = AppStyle.navigationButton("Компании");
    private final JToggleButton applicationsButton = AppStyle.navigationButton("Отклики");

    public MainFrame(VacancyService vacancies, CompanyService companies,
                     ApplicationService applications, UserSession session) {
        super("Workline • Подбор персонала");
        this.session = session;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 700));
        setLocationByPlatform(true);
        getContentPane().setBackground(AppStyle.BACKGROUND);
        setLayout(new BorderLayout());

        vacanciesPanel = new VacanciesPanel(vacancies, applications, session);
        pageCards.add(vacanciesPanel, "vacancies");
        if (session.isRecruiter()) {
            pageCards.add(new CompaniesPanel(companies), "companies");
            pageCards.add(new ApplicationsPanel(applications), "applications");
        }

        add(createSidebar(), BorderLayout.WEST);
        add(createWorkspace(), BorderLayout.CENTER);
        showPage("vacancies");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(AppStyle.NAVY);
        sidebar.setPreferredSize(new Dimension(235, 1));

        JLabel brand = new JLabel("workline");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 24));
        brand.setForeground(Color.WHITE);
        brand.setBorder(new EmptyBorder(28, 26, 28, 10));
        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(createNavigation(), BorderLayout.CENTER);

        JLabel footer = new JLabel("Подбор начинается здесь");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(new Color(148, 163, 184));
        footer.setBorder(new EmptyBorder(0, 22, 24, 10));
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel createNavigation() {
        JPanel navigation = new JPanel();
        navigation.setOpaque(false);
        navigation.setBorder(new EmptyBorder(0, 14, 0, 14));
        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));

        JLabel sectionTitle = new JLabel("РАЗДЕЛЫ");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        sectionTitle.setForeground(new Color(147, 197, 253));
        sectionTitle.setBorder(new EmptyBorder(10, 12, 14, 12));
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        navigation.add(sectionTitle);

        ButtonGroup group = new ButtonGroup();
        group.add(vacanciesButton);
        group.add(companiesButton);
        group.add(applicationsButton);
        addNavigationButton(navigation, vacanciesButton, "vacancies");
        if (session.isRecruiter()) {
            addNavigationButton(navigation, companiesButton, "companies");
            addNavigationButton(navigation, applicationsButton, "applications");
        }
        return navigation;
    }

    private JPanel createWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout(0, 14));
        workspace.setBackground(AppStyle.BACKGROUND);
        workspace.setBorder(new EmptyBorder(26, 30, 18, 30));
        workspace.add(createHeader(), BorderLayout.NORTH);
        workspace.add(pageCards, BorderLayout.CENTER);
        return workspace;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("РАБОЧЕЕ ПРОСТРАНСТВО  /  ПОДБОР");
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 11));
        eyebrow.setForeground(AppStyle.MUTED);
        pageDescription.setFont(AppStyle.BODY);
        pageDescription.setForeground(AppStyle.MUTED);
        header.add(eyebrow);
        header.add(Box.createVerticalStrut(7));
        header.add(pageTitle);
        header.add(Box.createVerticalStrut(5));
        header.add(pageDescription);
        return header;
    }

    private void addNavigationButton(JPanel panel, JToggleButton button, String page) {
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 46));
        button.setPreferredSize(new Dimension(200, 46));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        panel.add(button);
        panel.add(Box.createVerticalStrut(8));
        button.addActionListener(event -> showPage(page));
    }

    private void styleNavigationButton(JToggleButton button) {
        boolean selected = button.isSelected();
        button.setBackground(selected ? AppStyle.BLUE : AppStyle.NAVY);
        button.setForeground(selected ? Color.WHITE : new Color(226, 232, 240));
        button.setBorder(new javax.swing.border.CompoundBorder(
                new javax.swing.border.LineBorder(selected ? AppStyle.BLUE : AppStyle.NAVY, 1),
                new EmptyBorder(9, 14, 9, 14)));
    }

    private void showPage(String page) {
        pageLayout.show(pageCards, page);
        vacanciesButton.setSelected("vacancies".equals(page));
        companiesButton.setSelected("companies".equals(page));
        applicationsButton.setSelected("applications".equals(page));
        styleNavigationButton(vacanciesButton);
        styleNavigationButton(companiesButton);
        styleNavigationButton(applicationsButton);

        if ("vacancies".equals(page)) {
            pageTitle.setText("Вакансии");
            pageDescription.setText("Публикации и поиск по вакансиям");
            vacanciesPanel.refreshCompanies();
        } else if ("companies".equals(page)) {
            pageTitle.setText("Компании");
            pageDescription.setText("Компании, которые размещают вакансии");
        } else {
            pageTitle.setText("Отклики");
            pageDescription.setText("Кандидаты и этапы подбора");
        }
    }
}
