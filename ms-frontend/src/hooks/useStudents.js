import { useState, useEffect } from 'react';
import apiClient from '../api/client';

/**
 * Hook to fetch students in a specific batch (for teachers)
 */
export const useTeacherStudents = (batchId) => {
  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (!batchId) return;

    const fetchStudents = async () => {
      setLoading(true);
      setError(null);
      try {
        const response = await apiClient.get(`/students/batch/${batchId}`);
        setStudents(response.data);
      } catch (err) {
        setError(err.message || 'Failed to fetch students');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchStudents();
  }, [batchId]);

  return { students, loading, error };
};

/**
 * Hook to fetch all students (for admin/staff)
 */
export const useAllStudents = () => {
  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchStudents = async () => {
      setLoading(true);
      setError(null);
      try {
        const response = await apiClient.get('/students');
        setStudents(response.data);
      } catch (err) {
        setError(err.message || 'Failed to fetch students');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchStudents();
  }, []);

  return { students, loading, error };
};
