import { useState, useEffect } from 'react';
import apiClient from '../api/client';

/**
 * Hook to fetch all experiments and a student's experiment records
 */
export const useStudentExperiments = (studentId) => {
  const [experiments, setExperiments] = useState([]);
  const [records, setRecords] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (!studentId) return;

    const fetchData = async () => {
      setLoading(true);
      setError(null);
      try {
        // Fetch all experiments
        const expRes = await apiClient.get('/experiments_list');
        setExperiments(expRes.data);

        // Fetch student's experiment records
        const recordsRes = await apiClient.get(`/experiment-records?studentId=${studentId}`);
        setRecords(recordsRes.data);
      } catch (err) {
        setError(err.message || 'Failed to fetch experiments');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, [studentId]);

  return { experiments, records, loading, error };
};

/**
 * Hook to submit or update an experiment record
 */
export const useSubmitExperimentRecord = () => {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const submitRecord = async (recordData) => {
    setLoading(true);
    setError(null);
    try {
      const response = await apiClient.post('/experiment-records', recordData);
      return response.data;
    } catch (err) {
      setError(err.message || 'Failed to submit record');
      throw err;
    } finally {
      setLoading(false);
    }
  };

  return { submitRecord, loading, error };
};
