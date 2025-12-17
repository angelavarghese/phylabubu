// src/pages/Records.jsx
import React from "react";
import { mockData } from "../data/mockData";
import { useAuth } from "../context/AuthContext";
import { FileText } from "lucide-react";

export default function RecordsPage() {
  const { currentUser } = useAuth();

  // Only records that belong to logged-in student
  const studentRecords = mockData.records.filter(
    (r) => r.studentId === currentUser.id
  );

  const getExpName = (expId) =>
    mockData.experiments.find((exp) => exp.id === expId)?.name || "Unknown";

  return (
    <div className="p-6">
      <h1 className="text-2xl font-semibold mb-6 flex items-center gap-2">
        <FileText className="w-6 h-6 text-indigo-600" />
        My Records
      </h1>

      {studentRecords.length === 0 ? (
        <p className="text-gray-600">No records available.</p>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {studentRecords.map((record) => (
            <div
              key={record.id}
              className="bg-white p-4 rounded-lg shadow border border-gray-200"
            >
              <h2 className="font-semibold text-lg">
                {getExpName(record.expId)}
              </h2>
              <p className="text-gray-700 mt-2">
                <strong>Status:</strong> {record.status}
              </p>
              <p className="text-gray-700">
                <strong>Completed On:</strong> {record.experimentDoneIn}
              </p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
