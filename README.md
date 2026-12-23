# Workline — Job Platform

Java 8 desktop application built with Swing and PostgreSQL JDBC.

## Database setup

For a new database:

```powershell
createdb -U postgres job_platform
psql -U postgres -d job_platform -f .\src\main\resources\db\schema.sql
```

For a database created before administrator support, apply the migration once:

```powershell
psql -U postgres -d job_platform -f .\src\main\resources\db\migrations\V2__platform_admins.sql
```

## Load demo data

If the schema is already installed, load the sample companies, vacancies, and skills with PostgreSQL's interactive password prompt:

```powershell
psql -h localhost -p 5432 -U postgres -d job_platform -W -f .\src\main\resources\db\seed.sql
```

This script is safe to run repeatedly and adds 5 companies, 10 published vacancies, 15 skills, and vacancy-skill links. Candidate accounts and applications can then be created through the app.
## Configure connection

Defaults: `jdbc:postgresql://localhost:5432/job_platform`, user `postgres`, empty password.
Set environment variables before launching Maven:

```powershell
$env:DB_URL='jdbc:postgresql://localhost:5432/job_platform'
$env:DB_USER='postgres'
$env:DB_PASSWORD='your-postgres-password'
```

## Create the global administrator

The project includes `mvnw.cmd`; Maven does not need to be installed globally. The first run downloads Apache Maven 3.10.3 into a local cache and checks its SHA-512 checksum.

After applying the schema or migration, run the setup form:

```powershell
.\create-admin.cmd
```

Enter the administrator email, display name, and a new password in the dialog. The setup tool can create a new user or promote an existing account. Password is entered in a masked field, hashed with PBKDF2-HMAC-SHA256, and never written to SQL or stored in plaintext.

Then launch the current source from the same PowerShell window:

```powershell
.\run-workline.cmd
```

This avoids accidentally opening an older JAR. To create a standalone JAR, run `.\mvnw.cmd clean package` and launch the generated file.

## Roles and features

- Candidate registration creates a user and candidate profile in one transaction. Candidates can search published, unexpired vacancies and send one application per vacancy.
- A global administrator can access all current application sections: vacancies, companies, and application review.
- Recruiter access is based on membership in `hiring.company_members`.
- Status history is recorded by the database trigger. JDBC tasks run in dedicated threads; Swing updates return to the Event Dispatch Thread.

Role checks currently control the desktop UI for this coursework MVP. Public deployment needs server-side authorization and a restricted PostgreSQL account.






