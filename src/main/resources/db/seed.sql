-- Demo dataset for Workline. Safe to re-run; existing rows are left unchanged.
BEGIN;
SET search_path = hiring, public;

INSERT INTO companies (name, description, industry, city)
SELECT seed.name, seed.description, seed.industry, seed.city
FROM (VALUES
    ('Qazaq Digital', 'Разработка цифровых продуктов и корпоративных платформ.', 'Информационные технологии', 'Алматы'),
    ('Nomad Finance', 'Финансовые сервисы для частных и корпоративных клиентов.', 'Финансы', 'Астана'),
    ('GreenStep Energy', 'Проекты в области возобновляемой энергетики.', 'Энергетика', 'Шымкент'),
    ('MarketLab', 'Электронная торговля и аналитика рынка.', 'Электронная коммерция', 'Алматы'),
    ('Orda Logistics', 'Логистика и управление цепочками поставок.', 'Логистика', 'Астана')
) AS seed(name, description, industry, city)
WHERE NOT EXISTS (
    SELECT 1 FROM companies existing WHERE lower(existing.name) = lower(seed.name)
);

INSERT INTO skills (name)
VALUES
    ('Java'), ('Spring Boot'), ('PostgreSQL'), ('Git'), ('Docker'),
    ('Python'), ('SQL'), ('Power BI'), ('JavaScript'), ('React'),
    ('Figma'), ('Тестирование ПО'), ('Коммуникация'), ('Управление проектами'), ('Excel')
ON CONFLICT (normalized_name) DO NOTHING;

INSERT INTO vacancies (
    company_id, title, description, employment_type, work_format, city,
    salary_min, salary_max, currency_code, status, published_at, expires_at
)
SELECT company.id, seed.title, seed.description, seed.employment_type, seed.work_format, seed.city,
       seed.salary_min, seed.salary_max, 'KZT', 'published', now(), now() + interval '60 days'
FROM (VALUES
    ('Qazaq Digital', 'Java-разработчик', 'Разработка и поддержка серверных сервисов. Работа с REST API, PostgreSQL и командой продукта.', 'full_time', 'hybrid', 'Алматы', 900000::numeric, 1500000::numeric),
    ('Qazaq Digital', 'Инженер по тестированию', 'Проверка веб-приложений, подготовка тест-кейсов и взаимодействие с разработчиками.', 'full_time', 'hybrid', 'Алматы', 550000::numeric, 900000::numeric),
    ('Qazaq Digital', 'Frontend-разработчик', 'Разработка интерфейсов на React, интеграция с API и участие в обсуждении UX.', 'full_time', 'remote', 'Казахстан', 800000::numeric, 1300000::numeric),
    ('Nomad Finance', 'Аналитик данных', 'Подготовка отчётов, анализ продуктовых метрик и построение дашбордов для команд.', 'full_time', 'onsite', 'Астана', 700000::numeric, 1100000::numeric),
    ('Nomad Finance', 'Специалист по подбору персонала', 'Полный цикл подбора специалистов: от уточнения заявки до сопровождения оффера.', 'full_time', 'hybrid', 'Астана', 500000::numeric, 800000::numeric),
    ('GreenStep Energy', 'Инженер проекта', 'Координация этапов проекта, контроль сроков и подготовка технической документации.', 'full_time', 'onsite', 'Шымкент', 650000::numeric, 1000000::numeric),
    ('GreenStep Energy', 'Стажёр-аналитик', 'Помощь команде в сборе данных и подготовке аналитических материалов.', 'internship', 'onsite', 'Шымкент', 180000::numeric, 250000::numeric),
    ('MarketLab', 'Продуктовый аналитик', 'Анализ поведения пользователей, формирование гипотез и оценка результатов экспериментов.', 'full_time', 'remote', 'Казахстан', 750000::numeric, 1200000::numeric),
    ('MarketLab', 'Дизайнер интерфейсов', 'Проектирование пользовательских сценариев, макетов и компонентов интерфейса в Figma.', 'contract', 'hybrid', 'Алматы', 600000::numeric, 1000000::numeric),
    ('Orda Logistics', 'Менеджер по логистике', 'Планирование перевозок, взаимодействие с партнёрами и контроль сроков доставки.', 'full_time', 'onsite', 'Астана', 450000::numeric, 750000::numeric)
) AS seed(company_name, title, description, employment_type, work_format, city, salary_min, salary_max)
JOIN companies company ON lower(company.name) = lower(seed.company_name)
WHERE NOT EXISTS (
    SELECT 1 FROM vacancies existing
    WHERE existing.company_id = company.id AND lower(existing.title) = lower(seed.title)
);

INSERT INTO vacancy_skills (vacancy_id, skill_id, is_required)
SELECT vacancy.id, skill.id, seed.is_required
FROM (VALUES
    ('Qazaq Digital', 'Java-разработчик', 'Java', true),
    ('Qazaq Digital', 'Java-разработчик', 'Spring Boot', true),
    ('Qazaq Digital', 'Java-разработчик', 'PostgreSQL', true),
    ('Qazaq Digital', 'Java-разработчик', 'Git', true),
    ('Qazaq Digital', 'Инженер по тестированию', 'Тестирование ПО', true),
    ('Qazaq Digital', 'Инженер по тестированию', 'SQL', false),
    ('Qazaq Digital', 'Frontend-разработчик', 'JavaScript', true),
    ('Qazaq Digital', 'Frontend-разработчик', 'React', true),
    ('Nomad Finance', 'Аналитик данных', 'SQL', true),
    ('Nomad Finance', 'Аналитик данных', 'Python', true),
    ('Nomad Finance', 'Аналитик данных', 'Power BI', false),
    ('Nomad Finance', 'Специалист по подбору персонала', 'Коммуникация', true),
    ('Nomad Finance', 'Специалист по подбору персонала', 'Excel', false),
    ('GreenStep Energy', 'Инженер проекта', 'Управление проектами', true),
    ('GreenStep Energy', 'Стажёр-аналитик', 'Excel', true),
    ('MarketLab', 'Продуктовый аналитик', 'SQL', true),
    ('MarketLab', 'Продуктовый аналитик', 'Power BI', false),
    ('MarketLab', 'Дизайнер интерфейсов', 'Figma', true),
    ('Orda Logistics', 'Менеджер по логистике', 'Excel', true),
    ('Orda Logistics', 'Менеджер по логистике', 'Коммуникация', true)
) AS seed(company_name, vacancy_title, skill_name, is_required)
JOIN companies company ON lower(company.name) = lower(seed.company_name)
JOIN vacancies vacancy ON vacancy.company_id = company.id AND lower(vacancy.title) = lower(seed.vacancy_title)
JOIN skills skill ON skill.normalized_name = lower(btrim(seed.skill_name))
ON CONFLICT (vacancy_id, skill_id) DO NOTHING;

COMMIT;
