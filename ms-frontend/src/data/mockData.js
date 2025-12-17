// src/data/mockData.js
export const mockData = {
  students: [
    { id: 1, usn: 'CS001', name: 'Alice Johnson', email: 'alice@example.com', password: 'alice123', batchId: 1 },
    { id: 2, usn: 'CS002', name: 'Bob Smith', email: 'bob@example.com', password: 'bob123',batchId: 1 },
    { id: 3, usn: 'CS003', name: 'Carol White', email: 'carol@example.com',password: 'carol123', batchId: 2 },
  ],
  teachers: [
    { id: 1, name: 'Dr. Smith', email: 'smith@example.com', password: 'smith123',dept: 'Computer Science' },
    { id: 2, name: 'Prof. Johnson', email: 'johnson@example.com',password: 'johnson123', dept: 'Electronics' },
  ],
  admin: [
    { id: 1, name: 'Lab Admin', email: 'admin@example.com', password: 'admin123' }
  ],
  batches: [
    { id: 1, batchNo: 'B1', sem: 5, branch: 'CSE', teacherId: 1 },
    { id: 2, batchNo: 'B2', sem: 5, branch: 'CSE', teacherId: 1 },
  ],
  experiments: [
    { id: 1, name: 'Data Structures Lab', description: 'Implement linked lists', apparatus: 'Computer, IDE' },
    { id: 2, name: 'Digital Logic Lab', description: 'Build full adder circuit', apparatus: 'Logic gates, breadboard' },
  ],
  sessions: [
    { id: 1, batchId: 1, date: '2025-11-25', sessionId: 'S001' },
    { id: 2, batchId: 2, date: '2025-11-26', sessionId: 'S002' },
  ],
  complaints: [
    { id: 1, studentId: 1, apparatusName: 'Oscilloscope', description: 'Not working', status: 'pending', date: '2025-11-20' },
    { id: 2, studentId: 2, apparatusName: 'Computer #5', description: 'Keyboard broken', status: 'resolved', date: '2025-11-19' },
  ],
  records: [
    { id: 1, studentId: 1, expId: 1, sessionId: 1, status: 'submitted', experimentDoneIn: '2025-11-22' },
    { id: 2, studentId: 2, expId: 1, sessionId: 1, status: 'graded', experimentDoneIn: '2025-11-22' },
  ],
  attendance: [
    { id: 1, sessionId: 1, studentId: 1, status: 'present' },
    { id: 2, sessionId: 1, studentId: 2, status: 'absent' },
  ]
};
