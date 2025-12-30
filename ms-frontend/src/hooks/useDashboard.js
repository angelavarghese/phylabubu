import { useState, useEffect } from 'react';
import apiClient from '../api/client';

export default function useDashboard() {
  const [counts, setCounts] = useState({ students: 0, teachers: 0, batches: 0, pendingComplaints: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    let mounted = true;
    const fetchAll = async () => {
      setLoading(true);
      setError(null);
      try {
        const countsPartial = { students: 0, teachers: 0, batches: 0, pendingComplaints: 0 };

        try {
          const studentsRes = await apiClient.get('/students');
          countsPartial.students = Array.isArray(studentsRes.data) ? studentsRes.data.length : 0;
        } catch (e) {
          console.warn('Failed to fetch students for dashboard', e.message || e);
        }

        try {
          const teachersRes = await apiClient.get('/teachers');
          countsPartial.teachers = Array.isArray(teachersRes.data) ? teachersRes.data.length : 0;
        } catch (e) {
          console.warn('Failed to fetch teachers for dashboard', e.message || e);
        }

        try {
          const batchesRes = await apiClient.get('/batches');
          countsPartial.batches = Array.isArray(batchesRes.data) ? batchesRes.data.length : 0;
        } catch (e) {
          console.warn('Failed to fetch batches for dashboard', e.message || e);
        }

        try {
          const complaintsRes = await apiClient.get('/complaints');
          countsPartial.pendingComplaints = Array.isArray(complaintsRes.data)
            ? complaintsRes.data.filter(c => c.status === 'pending').length
            : 0;
        } catch (e) {
          // complaints may be protected; don't fail entire dashboard because of it
          console.warn('Failed to fetch complaints for dashboard', e.message || e);
        }

        if (!mounted) return;
        setCounts(countsPartial);
      } catch (err) {
        setError(err.message || 'Failed to fetch dashboard stats');
      } finally {
        setLoading(false);
      }
    };

    fetchAll();
    return () => { mounted = false; };
  }, []);

  return { counts, loading, error };
}
