# Physics Lab Management System (`phylabubu`)

A full-stack Physics Lab Management System for managing lab sessions, equipment/inventory, student submissions, and scheduling, with role-based access control, JWT authentication, and Google OAuth2 / Calendar integration.

## Tech Stack

- **Frontend (`ms-frontend/`)**: React 19, Vite, React Router, Tailwind CSS, Axios, Lucide React
- **Backend (`phys-lab-ms-backend/`)**: Spring Boot (Java 21), Spring Security, Spring Data JPA (Hibernate), PostgreSQL, OAuth2 Client (Google), JavaMailSender

## Architecture

```
phylabubu/
├── ms-frontend/            # React + Vite single-page application
└── phys-lab-ms-backend/    # Spring Boot REST API & OAuth2/JWT backend
```

## Development setup

The devcontainer provides Java 21, Node.js 20, and PostgreSQL 16. PostgreSQL has no published host port; its network namespace is shared with the workspace so the backend can connect through `localhost:5432`.

Set `DB_PASSWORD` and `JWT_SECRET` as Codespaces secrets before creating or rebuilding the container. Do not put secret values in tracked files. SMTP and real Google OAuth credentials are not required for the `dev` profile: activation codes are logged locally, and Google OAuth uses local placeholder values.

After cloning, copy the ignored backend runner and initialize the Codespaces frontend URL once:

```bash
cp phys-lab-ms-backend/src/main/resources/application.properties.example phys-lab-ms-backend/src/main/resources/application.properties
cp run-backend.sh.example run-backend.sh
./scripts/setup-codespace-env.sh
```

In the first terminal, start the backend (the devcontainer starts PostgreSQL):

```bash
./run-backend.sh
```

In a second terminal, start the frontend:

```bash
cd ms-frontend
npm run dev -- --host
```

The `dev` profile seeds the anonymized dataset from `seed/demo-seed.json` only when all seeded tables are empty. It generates passwords and prints them once in a table to the backend console. Teacher T003 and student S009 have no initial password; their first login prints a one-time activation code to the console.

To load the private source dataset locally, place it in the ignored `seed-private/seed.json` file and set `SEED_FILE=$PWD/seed-private/seed.json` before running the backend. The default remains the committed anonymized dataset. Never add the private seed file to version control.

The copied backend configuration is gitignored. Set `DB_PASSWORD` and `JWT_SECRET` in the environment; the backend runner configures the local JDBC URL, dev profile, URLs, and dummy Google client values.

## Authentication & First-Login Password Setup

- Users can sign in with email/password (JWT) or Google OAuth2.
- **First-Login Password Setup**: An account without a password receives a single-use activation code by email when its owner attempts login. The code is stored as a hash, expires after 24 hours, and is required to set the first password. Existing-password resets continue to require the old password. Apply `phys-lab-ms-backend/src/main/resources/db-migration-activation-token.sql` to PostgreSQL before deploying this change.
- The frontend stores the JWT and user profile in `sessionStorage` and decodes `exp` only to end the local UI session; the backend validates the token and enforces authorization. This limits persistence across browser sessions compared with `localStorage`, but JavaScript can still read `sessionStorage`; an XSS vulnerability could expose the token. Frontend role checks are for navigation/UX only.

## Roles & Permissions

- **Student**: View lab schedules, submit lab work, and track grades/feedback.
- **Teacher**: Manage lab sessions, review student submissions, and schedule events.
- **Lab Assistant / Admin**: Manage lab equipment, inventory, and user/system administration.

## Known Limitations

- `UserCalendarToken` currently stores Google OAuth2 access and refresh tokens in plaintext in the database; encrypt at rest before production deployment.
