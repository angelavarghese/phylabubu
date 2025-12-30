# Quick Start Guide - Physics Lab Management System

## System Architecture

```
┌─────────────────────────────────┐
│  React Frontend (Vite)          │
│  http://localhost:5174          │
│  - Student Pages                │
│  - Teacher Pages                │
│  - Admin Pages                  │
└────────────────┬────────────────┘
                 │ HTTP (Dev Proxy)
                 ▼
┌─────────────────────────────────┐
│  Spring Boot Backend            │
│  http://localhost:8080          │
│  - REST API                     │
│  - Authentication               │
│  - Data Management              │
└────────────────┬────────────────┘
                 │ JDBC
                 ▼
┌─────────────────────────────────┐
│  PostgreSQL Database            │
│  localhost:5432                 │
│  - Student Data                 │
│  - Session Records              │
│  - Complaints                   │
└─────────────────────────────────┘
```

## Prerequisites

Before starting, ensure you have:
- Java 21 installed
- Node.js 18+ installed  
- PostgreSQL 12+ running
- Maven (bundled with backend as `mvnw`)
- npm or yarn package manager

## Starting the System

### Step 1: Start PostgreSQL
```powershell
# If using PostgreSQL service (Windows)
Start-Service PostgreSQL

# Or if running standalone, ensure it's listening on port 5432
netstat -anop TCP | Select-String 5432
```

### Step 2: Start the Backend
```powershell
cd c:\Users\angel\PersonalProjects\phylabubu\phys-lab-ms-backend

# Run with Maven wrapper
mvnw spring-boot:run

# Or build and run JAR
mvnw clean package
java -jar target/phys-lab-ms-0.0.1-SNAPSHOT.jar
```

**Expected Output:**
```
Started PhysLabMsApplication in X.XXX seconds
Tomcat started on port 8080
```

### Step 3: Start the Frontend
```powershell
cd c:\Users\angel\PersonalProjects\phylabubu\ms-frontend

npm install  # Only needed first time

npm run dev
```

**Expected Output:**
```
ROLLDOWN-VITE v7.2.5  ready in 347 ms

  ➜  Local:   http://localhost:5174/
```

### Step 4: Open in Browser
Navigate to: **http://localhost:5174**

---

## Login Credentials

### Student Account
- **Email:** student1@example.com
- **Password:** password

### Teacher Account  
- **Email:** teacher1@example.com
- **Password:** password

### Admin/Staff Account
- **Email:** admin@example.com
- **Password:** password

---

## Testing Quick Verification

### Test 1: Backend Connectivity
```powershell
# Check if backend is responding
Invoke-WebRequest -Uri http://localhost:8080/api/students | Select-Object StatusCode
# Expected: 200
```

### Test 2: Database Connectivity
```powershell
# Check if database has data
Invoke-WebRequest -Uri http://localhost:8080/api/experiments_list | `
  Select-Object @{N='Count';E={($_.Content | ConvertFrom-Json).Count}}
# Expected: 6 (or more)
```

### Test 3: Frontend Loads
```powershell
# Check if frontend is serving
Invoke-WebRequest -Uri http://localhost:5174 | Select-Object StatusCode
# Expected: 200
```

---

## Using the Application

### For Students
1. Login with student credentials
2. View assigned experiments
3. Submit experiment records
4. View attendance history
5. File complaints

**Menu Items:**
- Dashboard
- Experiments
- My Records
- Attendance
- Complaints

### For Teachers
1. Login with teacher credentials
2. View students in your batch
3. Mark attendance for sessions
4. Review student records
5. View all sessions

**Menu Items:**
- Dashboard
- My Students (filter by batch)
- Mark Attendance (create sessions, toggle present/absent)
- Sessions
- Review Records
- Experiments

### For Admin/Staff
1. Login with admin credentials
2. Manage students and teachers
3. View and resolve complaints
4. Create batches and sessions
5. Generate reports

**Menu Items:**
- Dashboard
- Students
- Teachers
- Batches
- Complaints
- Reports

---

## API Endpoint Reference

### Common Endpoints

**Students**
- `GET /api/students` - All students
- `GET /api/students/{id}` - Single student
- `GET /api/students/batch/{batchId}` - Students by batch

**Attendance**
- `GET /api/sessions` - All sessions
- `POST /api/sessions` - Create session
- `GET /api/attendance-records` - Attendance records
- `PUT /api/attendance-records` - Update marks

**Experiments**
- `GET /api/experiments_list` - All experiments
- `GET /api/experiment-records` - Experiment records
- `POST /api/experiment-records` - Submit record

**Complaints**
- `GET /api/complaints` - All complaints
- `POST /api/complaints` - File complaint
- `PATCH /api/complaints/{id}` - Resolve complaint

**Other**
- `GET /api/batches` - All batches
- `GET /api/staff` - All staff

---

## Troubleshooting

### Issue: "Connection refused" when accessing API
**Solution:** 
- Verify backend is running: `netstat -anop TCP | Select-String 8080`
- Check PostgreSQL is running: `netstat -anop TCP | Select-String 5432`
- Restart backend service

### Issue: "CORS error" or "Access-Control-Allow-Origin missing"
**Solution:**
- Backend CORS is configured in `SecurityConfig.java`
- Ensure `.cors(withDefaults())` is in the HttpSecurity chain
- Restart backend after configuration changes

### Issue: Frontend shows "Network Error"
**Solution:**
- Check dev console (F12) for actual error message
- Verify API base URL is correct in `.env` file
- Check Vite dev proxy is working: `GET http://localhost:5174` should load
- Verify backend responds: `GET http://localhost:8080/api/students`

### Issue: "Port already in use"
**Solution:**
```powershell
# Find process using port
Get-NetTcpConnection -LocalPort 5174 -ErrorAction SilentlyContinue | Select-Object OwningProcess

# Kill process (replace PID with actual process ID)
Stop-Process -Id <PID> -Force
```

### Issue: Database connection errors
**Solution:**
- Check PostgreSQL is running: `Get-Service PostgreSQL | Select-Object Status`
- Verify connection string in `application.properties`
- Check database credentials are correct
- Ensure database tables exist: Run SQL init scripts if needed

---

## Development Workflow

### Making Changes

1. **Frontend Changes**
   - Edit files in `src/`
   - Vite hot reload will update automatically
   - Check browser console for errors

2. **Backend Changes**
   - Edit Java files in `phys-lab-ms-backend/src/main/java/`
   - Restart backend: `Ctrl+C` then `mvnw spring-boot:run`
   - Frontend will automatically reconnect

3. **Database Changes**
   - Update entities in `phys-lab-ms-backend/src/main/java/.../entity/`
   - Spring Data JPA will auto-update schema on restart
   - Check `application.properties` for JPA settings

### Debugging

**Frontend Debugging:**
```javascript
// In browser console
console.log(response) // View API response data
// Open DevTools: F12
// Network tab shows all API calls
```

**Backend Debugging:**
```bash
# Add debug logging to SecurityConfig or any service
logger.debug("Message", variable);

# Enable debug logging in application.properties
logging.level.root=DEBUG
```

### Building for Production

**Frontend:**
```powershell
cd ms-frontend
npm run build
# Output in dist/ folder
```

**Backend:**
```powershell
cd phys-lab-ms-backend
mvnw clean package
# Output JAR in target/ folder
```

---

## Project Structure

```
phylabubu/
├── ms-frontend/
│   ├── src/
│   │   ├── api/          # API client
│   │   ├── hooks/        # Custom React hooks
│   │   ├── pages/        # Page components
│   │   ├── components/   # Reusable components
│   │   └── context/      # Auth context
│   ├── package.json
│   ├── vite.config.js
│   └── tailwind.config.js
│
├── phys-lab-ms-backend/
│   ├── src/
│   │   ├── main/java/net/urumbu/phys_lab_ms/
│   │   │   ├── controller/    # REST endpoints
│   │   │   ├── service/       # Business logic
│   │   │   ├── entity/        # JPA entities
│   │   │   ├── dto/           # Data transfer objects
│   │   │   ├── repository/    # Data access
│   │   │   └── config/        # Spring configuration
│   │   └── resources/
│   │       └── application.properties
│   ├── pom.xml
│   └── mvnw
│
└── README.md             # Project documentation
```

---

## Common Tasks

### Adding a New API Endpoint
1. Create controller method in `Controller` class
2. Add `@RequestMapping` or `@GetMapping`/`@PostMapping`
3. Call service layer for business logic
4. Return DTO object
5. Frontend will automatically pick it up via API client

### Adding a New Frontend Page
1. Create component in `src/pages/`
2. Import necessary hooks
3. Add route in `App.jsx`
4. Add menu item in `Sidebar.jsx`

### Adding a Custom Hook
1. Create file in `src/hooks/useXxx.js`
2. Use `useState` and `useEffect` for state management
3. Make API calls using `apiClient`
4. Return state and functions
5. Import and use in components

---

## Performance Tips

- **Database Queries:** Use `@Query` annotation for optimized queries
- **API Response:** Implement pagination for large datasets
- **Frontend:** Use React.memo for expensive components
- **Caching:** Implement request caching for frequently accessed data
- **Bundle Size:** Check bundle size with `npm run build`

---

## Security Notes

⚠️ **Development Only:**
- CORS is open to localhost development URLs
- Authentication uses simple password (not hashed properly)
- No HTTPS/SSL in development
- Debug logging is enabled

🔒 **For Production:**
- Implement proper JWT authentication
- Enable HTTPS/SSL
- Configure CORS for specific production domain
- Disable debug logging
- Use environment variables for sensitive data
- Implement rate limiting
- Add input validation and sanitization

---

## Support & Documentation

For more detailed information, see:
- `PROJECT_STATUS.md` - Current project status and progress
- `TEACHER_VIEWS_IMPLEMENTATION.md` - Teacher features documentation
- Backend: `README.md` in `phys-lab-ms-backend/`
- Frontend: `README.md` in `ms-frontend/`

---

## Useful Commands

```powershell
# Frontend
npm run dev              # Start dev server
npm run build            # Build for production
npm run preview          # Preview production build
npm install              # Install dependencies

# Backend
mvnw spring-boot:run     # Run with Maven
mvnw clean package       # Build JAR
java -jar target/*.jar   # Run JAR directly

# Database
# Start PostgreSQL (if service)
Start-Service PostgreSQL

# Check if ports are listening
netstat -anop TCP | Select-String 5174,8080,5432
```

---

## Next Steps

After verifying everything works:
1. Test marking attendance as a teacher
2. Test submitting experiment records as a student
3. Test filing complaints
4. Implement staff complaint resolution
5. Add notification system
6. Build reporting dashboard

---

**Happy coding! 🚀**
