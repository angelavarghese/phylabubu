# First-Login Password Setup Feature

## Overview
When users are bulk-imported via API, their password field is `NULL`. On first login attempt, users are prompted to set their password with strict security requirements.

## Password Security Constraints

All passwords must meet these requirements:

1. **Minimum Length**: 8 characters (maximum 128 characters)
2. **Uppercase Letter**: Must contain at least one uppercase letter (A-Z)
3. **Lowercase Letter**: Must contain at least one lowercase letter (a-z)
4. **Digit**: Must contain at least one digit (0-9)
5. **Special Character**: Must contain at least one special character from: `!@#$%^&*()_+-=[]{}|;:,.<>?`
6. **No Sequential Characters**: Cannot contain 3+ sequential characters (e.g., "abc", "123", "xyz")
7. **Username Independence**: Cannot contain the user's username (case-insensitive)

## Example Valid Passwords
- `MyPassword123!`
- `SecurePass@2025`
- `Labs#Secure456`
- `Physics!Lab2025`

## Example Invalid Passwords
- `password123` - No uppercase, no special character
- `PASS123!` - No lowercase
- `Pasword!` - Only 8 chars but missing digit
- `MyPass123` - No special character
- `MyPassword123abc` - Contains sequential characters
- `JohnSmith2024!` - Username is "John", contains "John"

## Backend Implementation

### New Files Created:
1. **PasswordValidator.java** - Validates password against all constraints
2. **SetPasswordRequest.java** - DTO for password setup request
3. **SetPasswordResponse.java** - DTO for password setup response

### Modified Files:
1. **AuthService.java** - Added `setPasswordFirstTime()` method
2. **AuthServiceImpl.java** - Implemented first-login password setup logic
3. **AuthController.java** - Added `/api/auth/set-password` endpoint
4. **Login logic** - Updated to detect NULL passwords and throw `PASSWORD_NOT_SET` error

### API Endpoints:

#### POST /api/auth/login
Login with credentials.

**Request:**
```json
{
  "username": "john@example.com",
  "password": "MyPassword123!",
  "role": "student"
}
```

**Response (Success):**
```json
{
  "token": "Bearer eyJhb...",
  "role": "student",
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```

**Response (Password Not Set):**
```json
{
  "code": "PASSWORD_NOT_SET",
  "message": "Password not set. Please set your password first at /api/auth/set-password"
}
Status: 403
```

#### POST /api/auth/set-password
Set password for first-time users.

**Request:**
```json
{
  "username": "john@example.com",
  "role": "student",
  "password": "MySecurePass123!"
}
```

**Response (Success):**
```json
{
  "success": true,
  "message": "Password set successfully. You can now login."
}
Status: 200
```

**Response (Validation Error):**
```json
{
  "success": false,
  "message": "Password must contain at least one uppercase letter (A-Z)"
}
Status: 400
```

## Frontend Implementation

### New Files Created:
1. **SetPassword.jsx** - First-login password setup page with real-time validation

### Modified Files:
1. **Login.jsx** - Detects `PASSWORD_NOT_SET` error and displays SetPassword page

### Flow:
1. User attempts to login with username/password
2. Backend returns 403 with `PASSWORD_NOT_SET` code
3. Frontend displays SetPassword page
4. User enters new password
5. Real-time validation shows which requirements are met
6. User sets password successfully
7. User returns to login page and logs in normally

## Features

### Password Validation UI
- Real-time validation with checkmarks
- Shows which requirements are met/unmet
- Prevents form submission until all requirements met
- Passwords must match
- Show/hide password toggle buttons

### Security
- Passwords are hashed using BCrypt (10 rounds)
- Cannot set password if already set (prevents overwrite)
- Password is validated on both frontend and backend
- Special character validation is strict

### User Experience
- Clear error messages explaining what's wrong
- Visual feedback for each requirement
- Password confirmation field
- Smooth transition from login to password setup
- Success message before returning to login

## Testing Checklist

- [ ] Bulk import users with NULL passwords
- [ ] Attempt login with NULL password → shows PASSWORD_NOT_SET error
- [ ] Try invalid passwords on SetPassword page
  - [ ] Too short (< 8 chars)
  - [ ] No uppercase letter
  - [ ] No lowercase letter
  - [ ] No digit
  - [ ] No special character
  - [ ] Contains sequential characters
  - [ ] Contains username
- [ ] Set valid password successfully
- [ ] Attempt to login with new password → success
- [ ] Attempt to set password again → error "Password already set"
- [ ] Try setting password for non-existent user → error "Student/Teacher/Staff not found"
- [ ] Password validation works on frontend (real-time)
- [ ] Password validation works on backend (endpoint)

## Future Enhancements

1. **Password Change Endpoint** - Allow users to change password after first login
2. **Password History** - Prevent reusing last 5 passwords
3. **Expiration Policy** - Force password change every 90 days
4. **Forgot Password** - Email-based password reset flow
5. **Two-Factor Authentication** - Add TOTP or SMS OTP
6. **Password Strength Meter** - Visual strength indicator (weak/medium/strong)
7. **Failed Login Attempts** - Lock account after 5 failed attempts
8. **Account Lockout Notification** - Email when account is locked
