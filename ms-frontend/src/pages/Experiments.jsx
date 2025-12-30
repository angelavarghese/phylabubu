// src/pages/Experiments.jsx
import React, { useState, useEffect } from 'react';
import { Loader, AlertCircle } from 'lucide-react';
import apiClient from '../api/client';

export default function ExperimentsList({ currentUser }) {
  const [experiments, setExperiments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchExperiments = async () => {
      setLoading(true);
      setError(null);
      try {
        const response = await apiClient.get('/experiments_list');
        setExperiments(response.data || []);
      } catch (err) {
        setError(err.message || 'Failed to fetch experiments');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchExperiments();
  }, []);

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

        {loading && (
          <div className="flex items-center justify-center p-6">
            <Loader className="w-6 h-6 animate-spin text-indigo-600 mr-2" />
            <span>Loading experiments...</span>
          </div>
        )}

        {error && (
          <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg m-6 flex items-center">
            <AlertCircle className="w-5 h-5 mr-2" />
            {error}
          </div>
        )}

        <div className="p-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {!loading && experiments.map((exp) => (
              <div key={exp.expId} className="border rounded-lg p-6 hover:shadow-lg transition">
                <h3 className="text-xl font-bold mb-2">{exp.expName}</h3>
                <p className="text-gray-600 mb-4">{exp.description}</p>
                <div className="mb-4">
                  <p className="text-sm font-semibold text-gray-700">Required Apparatus:</p>
                  <p className="text-sm text-gray-600">{exp.apparatusList || 'N/A'}</p>
                </div>
                {exp.videoLink && (
                  <div className="mb-4">
                    <a
                      href={exp.videoLink}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="text-sm text-blue-600 hover:text-blue-700 underline"
                    >
                      📹 Watch Video Guide
                    </a>
                  </div>
                )}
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
