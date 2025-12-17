// src/pages/Batches.jsx
import React from "react";
import { Users, BookOpen, Calendar } from "lucide-react";

export default function TeacherBatches() {
  const batches = [
    {
      id: 1,
      name: "CSE 3A",
      students: 32,
      subject: "DBMS Lab",
      schedule: "Mon & Wed - 2 PM",
    },
    {
      id: 2,
      name: "CSE 3B",
      students: 35,
      subject: "OS Lab",
      schedule: "Tue & Thu - 10 AM",
    },
    {
      id: 3,
      name: "CSE 3C",
      students: 30,
      subject: "DSA Lab",
      schedule: "Fri - 11 AM",
    },
  ];

  return (
    <div className="p-6">
      <h1 className="text-2xl font-bold mb-6 text-gray-800">My Batches</h1>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        {batches.map((b) => (
          <div
            key={b.id}
            className="bg-white p-6 rounded-lg shadow hover:shadow-lg transition"
          >
            <h2 className="text-xl font-semibold text-indigo-700 mb-2">
              {b.name}
            </h2>

            <div className="flex items-center text-gray-600 mb-2">
              <Users className="w-5 h-5 mr-2" />
              {b.students} Students
            </div>

            <div className="flex items-center text-gray-600 mb-2">
              <BookOpen className="w-5 h-5 mr-2" />
              {b.subject}
            </div>

            <div className="flex items-center text-gray-600 mb-4">
              <Calendar className="w-5 h-5 mr-2" />
              {b.schedule}
            </div>

            <button className="mt-3 w-full bg-indigo-600 text-white py-2 rounded-lg hover:bg-indigo-700 transition">
              View Details
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}

