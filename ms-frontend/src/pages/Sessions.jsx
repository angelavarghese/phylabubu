// src/pages/Sessions.jsx
import React from "react";
import { Calendar, Clock, BookOpen } from "lucide-react";
//import { useNavigate } from "react-router-dom";
//const navigate = useNavigate();

export default function TeacherSessions() {
  const sessions = [
    {
      id: 1,
      batch: "CSE 3A",
      topic: "Experiment 5 – File System Implementation",
      date: "2025-01-10",
      time: "2:00 PM",
    },
    {
      id: 2,
      batch: "CSE 3B",
      topic: "Experiment 3 – Process Scheduling",
      date: "2025-01-12",
      time: "10:00 AM",
    },
    {
      id: 3,
      batch: "CSE 3C",
      topic: "Experiment 2 – Linked List Implementation",
      date: "2025-01-15",
      time: "11:00 AM",
    },
  ];

  return (
    <div className="p-6">
      <h1 className="text-2xl font-bold mb-6 text-gray-800">Upcoming Sessions</h1>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        {sessions.map((s) => (
          <div
            key={s.id}
            className="bg-white p-6 rounded-lg shadow hover:shadow-lg transition"
          >
            <h2 className="text-xl font-semibold text-indigo-700 mb-2">
              {s.batch}
            </h2>

            <div className="flex items-center text-gray-600 mb-2">
              <BookOpen className="w-5 h-5 mr-2" />
              {s.topic}
            </div>

            <div className="flex items-center text-gray-600 mb-2">
              <Calendar className="w-5 h-5 mr-2" />
              {s.date}
            </div>

            <div className="flex items-center text-gray-600 mb-4">
              <Clock className="w-5 h-5 mr-2" />
              {s.time}
            </div>

            <button 
                //onClick={() => navigate(`/sessions/${s.id}`)}
                className="mt-3 w-full bg-indigo-600 text-white py-2 rounded-lg hover:bg-indigo-700 transition">
              Take Session
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}
