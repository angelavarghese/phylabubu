# Authentication Setup Guide

This project implements three authentication features:
1. **Password Hashing** - BCrypt password encryption
2. **Google OAuth2** - Sign in with Google
3. **reCAPTCHA** - Bot protection (coming soon)

## Phase 1: Password Hashing ✅

### Database Migration

Run the SQL migration script to add password columns:

```bash
psql -U postgres -d phys-lab-ms -f src/main/resources/db-migration-password.sql
```

Or manually execute the SQL commands in PostgreSQL.

### Default Passwords

All existing users have been assigned the default password: `password123`

**⚠️ IMPORTANT**: Users should change their passwords after first login!

### Testing Password Authentication

1. Start the backend:
   ```bash
   cd phys-lab-ms-backend
   ./mvnw spring-boot:run
   ```

2. Start the frontend:
   ```bash
   cd ms-frontend
   npm run dev
   ```

3. Login with:
   - **Username**: Any student/teacher/staff name or email
   - **Password**: `password123` (default for all users)

## Phase 2: Google OAuth2 Setup

### Step 1: Create Google OAuth2 Credentials

1. Go to [Google Cloud Console](https://console.cloud.google.com/)

2. Create a new project or select an existing one

3. Enable APIs:
   - Navigate to **APIs & Services** > **Library**
   - Search for **Google+ API**
   - Click **Enable**

4. Create OAuth 2.0 credentials:
   - Go to **APIs & Services** > **Credentials**
   - Click **Create Credentials** > **OAuth 2.0 Client ID**
   - Select **Web application**
   - Add **Authorized JavaScript origins**:
     - `http://localhost:5174`
     - `http://localhost:8080`
   - Add **Authorized redirect URIs**:
     - `http://localhost:8080/login/oauth2/code/google`
   - Click **Create**

5. Copy the **Client ID** and **Client Secret**

### Step 2: Update application.properties

Open `phys-lab-ms-backend/src/main/resources/application.properties` and update:

```properties
spring.security.oauth2.client.registration.google.client-id=YOUR_GOOGLE_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=YOUR_GOOGLE_CLIENT_SECRET
```

Replace `YOUR_GOOGLE_CLIENT_ID` and `YOUR_GOOGLE_CLIENT_SECRET` with your actual credentials.

### Step 3: Restart Backend

```bash
cd phys-lab-ms-backend
./mvnw spring-boot:run
```

### Step 4: Test Google Login

1. Go to `http://localhost:5174/login`
2. Click **"Sign in with Google"**
3. Select your Google account
4. Grant permissions
5. You'll be redirected back to the app

**Note**: Only users with email addresses already in the database (student/teacher/staff) can log in via Google OAuth.

### How Google OAuth Works

1. User clicks "Sign in with Google"
2. Redirected to Google login page
3. Google authenticates and redirects to backend callback
4. Backend finds user by email in database
5. Backend generates token and redirects to frontend
6. Frontend stores token and logs user in

### Troubleshooting OAuth

**Error: "redirect_uri_mismatch"**
- Ensure `http://localhost:8080/login/oauth2/code/google` is added to authorized redirect URIs in Google Console

**Error: "no_account"**
- The Google email is not found in the database
- Add the user to the database first

**Error: "Access blocked"**
- Add your email as a test user in Google Console > OAuth consent screen

## Phase 3: reCAPTCHA (Coming Soon)

Will add bot protection during login.

### Features to Implement:
- reCAPTCHA v2 widget on login form
- Backend verification of reCAPTCHA token
- Failed attempt rate limiting

## API Endpoints

### Authentication Endpoints

#### POST /api/auth/login
Login with username and password.

**Request:**
```json
{
  "username": "john@example.com",
  "password": "password123",
  "role": "student"
}
```

**Response:**
```json
{
  "token": "Bearer eyJhb...",
  "role": "student",
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```

#### POST /api/auth/register/student
Register a new student account.

**Request:**
```json
{
  "studentName": "Jane Smith",
  "studentEmail": "jane@example.com",
  "usn": "USN123",
  "batchId": 1,
  "password": "securePassword123"
}
```

**Response:**
```
Student registered successfully
```

#### POST /api/auth/register/teacher
Register a new teacher account.

#### POST /api/auth/register/staff
Register a new staff account.

#### GET /oauth2/authorization/google
Initiates Google OAuth login flow.

## Security Notes

1. **Passwords are hashed** using BCrypt (10 rounds)
2. **Never store plaintext passwords** in database
3. **CORS is enabled** for localhost:5174 (frontend)
4. **CSRF is disabled** (using token-based auth)
5. **OAuth2 only works with existing users** - email must be in database

## Development Checklist

- [x] Add password fields to entities
- [x] Configure BCrypt password encoder
- [x] Update DTOs with password field
- [x] Create AuthService and AuthController
- [x] Update repositories with findBy methods
- [x] Create database migration script
- [x] Add OAuth2 client dependency
- [x] Configure OAuth2 in application.properties
- [x] Create OAuth2LoginSuccessHandler
- [x] Update SecurityConfig for OAuth2
- [x] Create frontend OAuth2Callback page
- [x] Add "Sign in with Google" button
- [ ] Get Google OAuth credentials
- [ ] Test password authentication
- [ ] Test Google OAuth authentication
- [ ] Add reCAPTCHA
- [ ] Add password change endpoint
- [ ] Add forgot password feature
