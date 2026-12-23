package ru.jobplatform;

import ru.jobplatform.application.ApplicationService;
import ru.jobplatform.application.CompanyService;
import ru.jobplatform.application.VacancyService;
import ru.jobplatform.auth.AuthenticationService;
import ru.jobplatform.infrastructure.db.ConnectionFactory;
import ru.jobplatform.infrastructure.repository.JdbcApplicationRepository;
import ru.jobplatform.infrastructure.repository.JdbcAuthenticationRepository;
import ru.jobplatform.infrastructure.repository.JdbcCompanyRepository;
import ru.jobplatform.infrastructure.repository.JdbcVacancyRepository;
import ru.jobplatform.ui.AppStyle;
import ru.jobplatform.ui.AuthFrame;
import ru.jobplatform.ui.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppStyle.install();
            ConnectionFactory connections = new ConnectionFactory();
            AuthenticationService authentication = new AuthenticationService(
                    new JdbcAuthenticationRepository(connections));
            VacancyService vacancies = new VacancyService(new JdbcVacancyRepository(connections));
            CompanyService companies = new CompanyService(new JdbcCompanyRepository(connections));
            ApplicationService applications = new ApplicationService(new JdbcApplicationRepository(connections));

            AuthFrame login = new AuthFrame(authentication, session -> {
                MainFrame main = new MainFrame(vacancies, companies, applications, session);
                main.setVisible(true);
            });
            login.setVisible(true);
        });
    }
}
