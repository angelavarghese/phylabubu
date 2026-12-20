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

## Prerequisites

- **Java 21**
- **Node.js** (v18+ recommended) and **npm**
- **PostgreSQL**

## Configuration

### Backend (`phys-lab-ms-backend/`)

1. Copy `phys-lab-ms-backend/src/main/resources/application.properties.example` to `phys-lab-ms-backend/src/main/resources/application.properties` (this file is gitignored).
2. Set the required environment variables (or configure them in your local `application.properties`):
   - `DB_URL` — PostgreSQL JDBC URL (e.g. `jdbc:postgresql://localhost:5432/phys-lab-ms`)
   - `DB_USERNAME` — PostgreSQL username
   - `DB_PASSWORD` — PostgreSQL password
   - `MAIL_USERNAME` — SMTP username (e.g. Gmail address)
   - `MAIL_PASSWORD` — SMTP app password
   - `MAIL_FROM` — Sender email address for outgoing notifications
   - `JWT_SECRET` — Secret key for signing JWT tokens
   - `APP_FRONTEND_URL` — Frontend base URL (e.g. `http://localhost:5173`)
   - `GOOGLE_CLIENT_ID` — Google OAuth2 client ID
   - `GOOGLE_CLIENT_SECRET` — Google OAuth2 client secret

> **Note:** `spring.jpa.hibernate.ddl-auto` defaults to `validate` in `application.properties.example`. Use `update` for local development only.

### Frontend (`ms-frontend/`)

1. Copy `ms-frontend/.env.example` to `ms-frontend/.env` (this file is gitignored).
2. Set `VITE_API_BASE_URL` (defaults to `/api`, which the Vite development proxy forwards to the backend on port 8080).

## Running the Application

### Backend

```bash
cd phys-lab-ms-backend
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
cd phys-lab-ms-backend
.\mvnw.cmd spring-boot:run
```

### Frontend

```bash
cd ms-frontend
npm install
npm run dev
```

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
