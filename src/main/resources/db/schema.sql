-- PostgreSQL schema for a job search and recruitment platform.
-- Run with: psql -d job_platform -f schema.sql

BEGIN;

CREATE SCHEMA IF NOT EXISTS hiring;
SET search_path = hiring, public;

CREATE TABLE users (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email           text NOT NULL,
    password_hash   text NOT NULL,
    full_name       text NOT NULL,
    phone           text,
    is_active       boolean NOT NULL DEFAULT true,
    created_at      timestamptz NOT NULL DEFAULT now(),
    updated_at      timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT users_email_not_blank CHECK (btrim(email) <> ''),
    CONSTRAINT users_full_name_not_blank CHECK (btrim(full_name) <> '')
);
CREATE UNIQUE INDEX users_email_lower_uq ON users (lower(email));

CREATE TABLE platform_admins (
    user_id bigint PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE candidate_profiles (
    user_id         bigint PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    headline        text,
    summary         text,
    city            text,
    desired_salary numeric(12,2),
    currency_code   char(3),
    resume_url      text,
    visibility      text NOT NULL DEFAULT 'public'
                    CHECK (visibility IN ('public', 'registered', 'private')),
    created_at      timestamptz NOT NULL DEFAULT now(),
    updated_at      timestamptz NOT NULL DEFAULT now(),
    CHECK (desired_salary IS NULL OR desired_salary >= 0),
    CHECK (currency_code IS NULL OR currency_code ~ '^[A-Z]{3}$')
);

CREATE TABLE companies (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name            text NOT NULL,
    description     text,
    website_url     text,
    industry        text,
    city            text,
    created_at      timestamptz NOT NULL DEFAULT now(),
    updated_at      timestamptz NOT NULL DEFAULT now(),
    CHECK (btrim(name) <> '')
);

CREATE TABLE company_members (
    company_id      bigint NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    user_id         bigint NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    member_role     text NOT NULL DEFAULT 'recruiter'
                    CHECK (member_role IN ('owner', 'admin', 'recruiter')),
    joined_at       timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (company_id, user_id)
);
CREATE INDEX company_members_user_idx ON company_members (user_id, company_id);

CREATE TABLE skills (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name            text NOT NULL,
    normalized_name text GENERATED ALWAYS AS (lower(btrim(name))) STORED,
    CONSTRAINT skills_name_not_blank CHECK (btrim(name) <> ''),
    CONSTRAINT skills_normalized_name_uq UNIQUE (normalized_name)
);

CREATE TABLE candidate_skills (
    candidate_id    bigint NOT NULL REFERENCES candidate_profiles(user_id) ON DELETE CASCADE,
    skill_id        bigint NOT NULL REFERENCES skills(id) ON DELETE RESTRICT,
    proficiency     smallint CHECK (proficiency BETWEEN 1 AND 5),
    years_experience numeric(4,1) CHECK (years_experience >= 0),
    PRIMARY KEY (candidate_id, skill_id)
);
CREATE INDEX candidate_skills_skill_candidate_idx ON candidate_skills (skill_id, candidate_id);

CREATE TABLE vacancies (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_id      bigint NOT NULL REFERENCES companies(id) ON DELETE RESTRICT,
    created_by      bigint REFERENCES users(id) ON DELETE SET NULL,
    title           text NOT NULL,
    description     text NOT NULL,
    employment_type text NOT NULL CHECK (employment_type IN ('full_time', 'part_time', 'contract', 'internship', 'temporary')),
    work_format     text NOT NULL DEFAULT 'onsite' CHECK (work_format IN ('onsite', 'hybrid', 'remote')),
    city            text,
    salary_min      numeric(12,2),
    salary_max      numeric(12,2),
    currency_code   char(3),
    status          text NOT NULL DEFAULT 'draft' CHECK (status IN ('draft', 'published', 'paused', 'closed')),
    published_at    timestamptz,
    expires_at      timestamptz,
    created_at      timestamptz NOT NULL DEFAULT now(),
    updated_at      timestamptz NOT NULL DEFAULT now(),
    CHECK (btrim(title) <> ''),
    CHECK (salary_min IS NULL OR salary_min >= 0),
    CHECK (salary_max IS NULL OR salary_max >= 0),
    CHECK (salary_min IS NULL OR salary_max IS NULL OR salary_min <= salary_max),
    CHECK (currency_code IS NULL OR currency_code ~ '^[A-Z]{3}$'),
    CHECK (expires_at IS NULL OR published_at IS NULL OR expires_at > published_at)
);
CREATE INDEX vacancies_published_search_idx ON vacancies (published_at DESC, city, employment_type)
    WHERE status = 'published';
CREATE INDEX vacancies_company_status_idx ON vacancies (company_id, status, created_at DESC);
CREATE INDEX vacancies_title_fts_idx ON vacancies USING gin (to_tsvector('simple', title || ' ' || description));

CREATE TABLE vacancy_skills (
    vacancy_id      bigint NOT NULL REFERENCES vacancies(id) ON DELETE CASCADE,
    skill_id        bigint NOT NULL REFERENCES skills(id) ON DELETE RESTRICT,
    is_required     boolean NOT NULL DEFAULT true,
    PRIMARY KEY (vacancy_id, skill_id)
);
CREATE INDEX vacancy_skills_skill_vacancy_idx ON vacancy_skills (skill_id, vacancy_id);

CREATE TABLE applications (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vacancy_id      bigint NOT NULL REFERENCES vacancies(id) ON DELETE RESTRICT,
    candidate_id    bigint NOT NULL REFERENCES candidate_profiles(user_id) ON DELETE RESTRICT,
    cover_letter    text,
    status          text NOT NULL DEFAULT 'submitted'
                    CHECK (status IN ('submitted', 'reviewing', 'interview', 'offer', 'rejected', 'withdrawn', 'hired')),
    applied_at      timestamptz NOT NULL DEFAULT now(),
    updated_at      timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT applications_candidate_vacancy_uq UNIQUE (candidate_id, vacancy_id)
);
CREATE INDEX applications_vacancy_status_idx ON applications (vacancy_id, status, applied_at DESC);
CREATE INDEX applications_candidate_recent_idx ON applications (candidate_id, applied_at DESC);
CREATE INDEX applications_open_recent_idx ON applications (applied_at DESC) WHERE status IN ('submitted', 'reviewing', 'interview');

CREATE TABLE application_status_history (
    id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    application_id  bigint NOT NULL REFERENCES applications(id) ON DELETE CASCADE,
    old_status      text,
    new_status      text NOT NULL,
    changed_at      timestamptz NOT NULL DEFAULT now(),
    changed_by      bigint REFERENCES users(id) ON DELETE SET NULL
);
CREATE INDEX application_history_app_time_idx ON application_status_history (application_id, changed_at DESC);

CREATE TABLE saved_vacancies (
    candidate_id    bigint NOT NULL REFERENCES candidate_profiles(user_id) ON DELETE CASCADE,
    vacancy_id      bigint NOT NULL REFERENCES vacancies(id) ON DELETE CASCADE,
    saved_at        timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (candidate_id, vacancy_id)
);
CREATE INDEX saved_vacancies_vacancy_idx ON saved_vacancies (vacancy_id, candidate_id);

CREATE FUNCTION set_updated_at() RETURNS trigger
LANGUAGE plpgsql AS $$
BEGIN
    NEW.updated_at := now();
    RETURN NEW;
END;
$$;

CREATE TRIGGER users_set_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER candidate_profiles_set_updated_at BEFORE UPDATE ON candidate_profiles
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER companies_set_updated_at BEFORE UPDATE ON companies
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER vacancies_set_updated_at BEFORE UPDATE ON vacancies
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE TRIGGER applications_set_updated_at BEFORE UPDATE ON applications
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE FUNCTION log_application_status_change() RETURNS trigger
LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO hiring.application_status_history (application_id, old_status, new_status)
        VALUES (NEW.id, NULL, NEW.status);
    ELSIF NEW.status IS DISTINCT FROM OLD.status THEN
        INSERT INTO hiring.application_status_history (application_id, old_status, new_status)
        VALUES (NEW.id, OLD.status, NEW.status);
    END IF;
    RETURN NEW;
END;
$$;
CREATE TRIGGER applications_status_history
    AFTER INSERT OR UPDATE OF status ON applications
    FOR EACH ROW EXECUTE FUNCTION log_application_status_change();

COMMIT;


