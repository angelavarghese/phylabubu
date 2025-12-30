import { useState, useEffect } from 'react';
import apiClient from '../api/client';

/**
 * Hook to manage complaints (student + staff)
 */
export const useComplaints = () => {
  const [complaints, setComplaints] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  /**
   * Fetch all complaints
   */
  const fetchComplaints = async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await apiClient.get('/complaints');
      setComplaints(response.data);
      return response.data;
    } catch (err) {
      setError(err.message || 'Failed to fetch complaints');
      throw err;
    } finally {
      setLoading(false);
    }
  };

  /**
   * Create a new complaint (student action)
   */
  const createComplaint = async (complaintData) => {
    setLoading(true);
    setError(null);
    try {
      const response = await apiClient.post('/complaints', complaintData);
      setComplaints([...complaints, response.data]);
      return response.data;
    } catch (err) {
      setError(err.message || 'Failed to create complaint');
      throw err;
    } finally {
      setLoading(false);
    }
  };

  /**
   * Resolve a complaint (staff action)
   */
  const resolveComplaint = async (complaintId, resolutionData) => {
    setLoading(true);
    setError(null);
    try {
      const response = await apiClient.patch(`/complaints/${complaintId}`, resolutionData);
      setComplaints(
        complaints.map((c) => (c.complaintId === complaintId ? response.data : c))
      );
      return response.data;
    } catch (err) {
      setError(err.message || 'Failed to resolve complaint');
      throw err;
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchComplaints();
  }, []);

  return {
    complaints,
    loading,
    error,
    fetchComplaints,
    createComplaint,
    resolveComplaint,
  };
};
