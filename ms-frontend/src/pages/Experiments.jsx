// src/pages/Experiments.jsx
import React from 'react';
import { mockData } from '../data/mockData';

export default function ExperimentsList({ currentUser }) {
  return (
    <div className="p-6">
      <div className="bg-white rounded-lg shadow">
        <div className="p-6 border-b flex items-center justify-between">
          <h2 className="text-2xl font-bold">Experiments</h2>
          {currentUser?.role === 'teacher' && (
            <button className="bg-indigo-600 text-white px-4 py-2 rounded-lg hover:bg-indigo-700">
              Create Experiment
            </button>
          )}
        </div>
        <div className="p-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {mockData.experiments.map(exp => (
              <div key={exp.id} className="border rounded-lg p-6 hover:shadow-lg transition">
                <h3 className="text-xl font-bold mb-2">{exp.name}</h3>
                <p className="text-gray-600 mb-4">{exp.description}</p>
                <div className="mb-4">
                  <p className="text-sm font-semibold text-gray-700">Required Apparatus:</p>
                  <p className="text-sm text-gray-600">{exp.apparatus}</p>
                </div>
                {currentUser?.role === 'student' && (
                  <button className="bg-indigo-600 text-white px-4 py-2 rounded-lg hover:bg-indigo-700 w-full">
                    Submit Record
                  </button>
                )}
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
