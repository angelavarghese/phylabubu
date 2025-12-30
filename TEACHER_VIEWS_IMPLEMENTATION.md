# Teacher Views Implementation

## Overview
This document outlines the implementation of teacher-specific views in the Physics Lab Management System frontend. These views enable teachers to manage attendance, view their students, and interact with attendance sessions.

## Routes Added

The following routes have been added to `App.jsx`:
- `/teacher/attendance` - Mark attendance for students
- `/teacher/students` - View students filtered by batch

## Pages Created

### 1. TeacherAttendance.jsx
**Location:** `src/pages/TeacherAttendance.jsx`

**Functionality:**
- Two-step form interface for marking attendance
- Step 1: Select batch and session date
- Step 2: View students and toggle present/absent status

**Key Features:**
- Fetches students by batch ID using `useTeacherStudents(batchId)`
- Creates a new attendance session via `startSession()`
- Marks attendance for students via `updateAttendanceMarks()`
- Real-time toggle buttons for marking attendance status
- Loading and error states with user feedback

**API Endpoints Used:**
- `POST /api/sessions` - Create new attendance session
- `GET /api/sessions/{sessionId}/records` - Fetch attendance records
- `PUT /api/attendance-records` - Update attendance marks
- `GET /api/students/batch/{batchId}` - Fetch students by batch

### 2. TeacherStudents.jsx
**Location:** `src/pages/TeacherStudents.jsx`

**Functionality:**
- Display students filtered by batch ID
- Shows student information: name, email, batch ID, and student ID

**Key Features:**
- Batch ID filter input field
- Real-time filtering without form submission
- Student table with detailed information
- Loading and error states with user feedback

**API Endpoints Used:**
- `GET /api/students/batch/{batchId}` - Fetch students by batch

## Custom Hooks

### useAttendance.js

#### `useAttendanceSession()`
Manages attendance session state and operations.

**Returns:**
```javascript
{
  session: Object,              // Current session object
  records: Array,               // Attendance records for session
  loading: Boolean,             // Loading state
  error: String,                // Error message if any
  startSession(data),           // Function to start new session
  fetchSessionRecords(id),      // Function to fetch session records
  updateAttendanceMarks(records) // Function to update marks
}
```

**Example Usage:**
```javascript
const { startSession, fetchSessionRecords, records } = useAttendanceSession();

// Start a new session
const newSession = await startSession({
  batchId: 1,
  sessionDate: '2024-01-15'
});

// Fetch records for that session
await fetchSessionRecords(newSession.sessionId);

// Update marks
await updateAttendanceMarks(updatedRecords);
```

### useStudents.js

#### `useTeacherStudents(batchId)`
Fetches students in a specific batch.

**Parameters:**
- `batchId` (Number): Batch ID to filter students

**Returns:**
```javascript
{
  students: Array,    // Array of student objects
  loading: Boolean,   // Loading state
  error: String      // Error message if any
}
```

**Example Usage:**
```javascript
const { students, loading, error } = useTeacherStudents(batchId);

// Renders student list once loaded
students.forEach(student => {
  console.log(student.id, student.name, student.email);
});
```

## Sidebar Updates

The teacher menu in `Sidebar.jsx` has been updated with new navigation items:

```javascript
teacher: [
  { icon: Home, label: 'Dashboard', path: '/' },
  { icon: Users, label: 'My Students', path: '/teacher/students' },
  { icon: Calendar, label: 'Mark Attendance', path: '/teacher/attendance' },
  { icon: Calendar, label: 'Sessions', path: '/sessions' },
  { icon: FileText, label: 'Review Records', path: '/records' },
  { icon: BookOpen, label: 'Experiments', path: '/experiments' },
]
```

## API Endpoints Used

All endpoints are prefixed with `/api`:

### Attendance Endpoints
- `POST /sessions` - Create new attendance session
- `GET /sessions` - Get all sessions
- `GET /sessions/{sessionId}` - Get session details
- `GET /sessions/{sessionId}/records` - Get attendance records for session
- `GET /attendance-records` - Get attendance records (with optional studentId param)
- `PUT /attendance-records` - Update multiple attendance records

### Student Endpoints
- `GET /students` - Get all students
- `GET /students/batch/{batchId}` - Get students in a batch
- `GET /students/{id}` - Get student by ID

## Data Flow

### Marking Attendance
```
1. User selects batch → useTeacherStudents fetches students
2. User selects date and clicks "Start Session"
3. startSession() creates new session → returns sessionId
4. fetchSessionRecords() fetches attendance records for that session
5. User toggles presence status for each student
6. User clicks "Submit Marks"
7. updateAttendanceMarks() sends updated records to backend
8. Success message displayed to user
```

### Viewing Students
```
1. User enters batch ID → useTeacherStudents triggers
2. Hook fetches students from /api/students/batch/{batchId}
3. Students display in table once loaded
4. User can clear filter to start over
```

## Error Handling

Both pages include comprehensive error handling:
- Loading states with spinner and message
- Error states with alert icon and error message
- Try-catch blocks in async operations
- User-friendly error messages
- Fallback UI for error scenarios

## Frontend Stack
- **Framework:** React 19
- **HTTP Client:** Axios with custom configuration
- **Icons:** Lucide React
- **Styling:** Tailwind CSS
- **Routing:** React Router v7

## Backend Requirements

For these views to work, the backend must provide:

### PostgreSQL Entities
- `Student` table with columns: id, name, email, batchId, etc.
- `Batch` table with columns: id, batchName, etc.
- `AttendanceSession` table with columns: sessionId, batchId, sessionDate, etc.
- `AttendanceRecord` table with columns: recordId, sessionId, studentId, status, etc.

### Spring Boot Endpoints
All endpoints should follow RESTful conventions with proper:
- HTTP status codes (200 for success, 400 for bad request, 404 for not found, 500 for server error)
- JSON request/response bodies
- CORS headers for development (already configured)
- Role-based access control (implemented in SecurityConfig)

## Testing Checklist

- [ ] Frontend dev server running on http://localhost:5174
- [ ] Backend API running on http://localhost:8080
- [ ] PostgreSQL running on port 5432
- [ ] CORS properly configured in backend
- [ ] Teacher can login with teacher role
- [ ] Teacher can navigate to "My Students" and filter by batch
- [ ] Teacher can navigate to "Mark Attendance" and:
  - Select a batch
  - Select a date
  - Start a new session
  - Mark students as present/absent
  - Submit marks successfully
- [ ] All API calls complete without errors
- [ ] Loading states appear while data is fetching
- [ ] Error messages display if API calls fail

## Current Implementation Status

✅ **Completed:**
- Custom hooks for attendance and student data fetching
- Teacher attendance page with session creation and marking
- Teacher students page with batch filtering
- API client integration with Vite proxy
- Sidebar navigation updated with teacher routes
- App.jsx routes properly configured
- Backend CORS configuration enabled

⚠️ **In Progress:**
- Field mapping validation
- Integration testing with real data

❌ **Not Yet Started:**
- Staff complaint resolution view
- Equipment issuance tracking (deferred per user request)
- Notification system
- Reporting and analytics

## Notes

- The application uses a Vite dev proxy to forward API requests to the Spring Boot backend
- All API calls use relative URLs (`/api/*`) which are forwarded to `http://localhost:8080/api`
- Custom hooks handle loading, error, and success states automatically
- The role-based routing is handled by the `useAuth()` context

## Next Steps

1. **Verify Teacher Functionality:**
   - Test marking attendance with real data
   - Verify attendance records are saved correctly

2. **Build Staff Views:**
   - Create staff complaint resolution page
   - Add staff experiments list view

3. **Implement Missing Backend:**
   - Create ComplaintController and ComplaintService
   - Add endpoints for complaint resolution

4. **Add Advanced Features:**
   - Notification system for session reminders
   - Email notifications for session attendance
   - Reporting and analytics dashboard
