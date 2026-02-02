// src/components/Header.jsx
import React, { useState, useEffect } from 'react';
import { Menu, X, Bell, Trash2 } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import apiClient from '../api/client';
import { useNavigate } from 'react-router-dom';

export default function Header({ sidebarOpen, setSidebarOpen, currentView }) {
  const { currentUser } = useAuth();
  const [notifications, setNotifications] = useState([]);
  const [showNotifications, setShowNotifications] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);
  const navigate = useNavigate();

  const fetchNotifications = async () => {
    try {
      console.log("Fetching notifications for recipientId:", currentUser.id);
      const res = await apiClient.get(`/notifications?recipientId=${currentUser.id}`);

      // Filter notifications for staff: only show COMPLAINT_FILED type
      let filteredNotifications = res.data;
      if (currentUser?.role === 'staff') {
        filteredNotifications = res.data.filter(n => n.type === 'COMPLAINT_FILED');
      }

      setNotifications(filteredNotifications);
      setUnreadCount(filteredNotifications.filter(n => !n.isRead).length);
    } catch (e) {
      console.error('Failed to fetch notifications', e);
    }
  };

  const markAsRead = async (notification) => {
    const id = notification.id || notification.notifId;
    if (!id) {
      console.error("Notification ID missing", notification);
      return;
    }
    try {
      await apiClient.put(`/notifications/${id}/read`);
      await fetchNotifications();

      // Navigate based on notification type
      if (notification.type === 'COMPLAINT_FILED') {
        navigate('/complaints');
      } else if (notification.type === 'EXPERIMENT_ASSIGNED') {
        navigate('/records');
      } else {
        navigate('/records');
      }
    } catch (e) {
      console.error('Failed to mark as read:', e.response?.data || e.message);
    }
  };

  const clearAllNotifications = async () => {
    try {
      console.log("Clearing notifications for recipientId:", currentUser.id);
      const response = await apiClient.delete(`/notifications/clear?recipientId=${currentUser.id}`);
      console.log("Clear response:", response);
      await fetchNotifications();
    } catch (e) {
      console.error('Failed to clear notifications:', e.response?.data || e.message);
    }
  };

  useEffect(() => {
    if (currentUser?.id) {
      fetchNotifications();
      const interval = setInterval(fetchNotifications, 30000); // Poll every 30s
      return () => clearInterval(interval);
    }
  }, [currentUser]);

  return (
    <div className="bg-white shadow-sm px-6 py-4 flex items-center justify-between">
      <div className="flex items-center">
        <button onClick={() => setSidebarOpen(!sidebarOpen)} className="mr-4">
          {sidebarOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
        </button>
        <img src="/rvce-logo.jpeg" alt="Logo" className="h-8 mr-3 bg-white rounded p-0.5" />
        <h1 className="text-2xl font-bold text-gray-800 capitalize">{currentView}</h1>
      </div>
      <div className="flex items-center gap-4">
        <div className="relative">
          <button
            onClick={() => setShowNotifications(!showNotifications)}
            className="p-2 rounded-full hover:bg-gray-100 relative"
          >
            <Bell className="w-6 h-6 text-gray-600" />
            {unreadCount > 0 && (
              <span className="absolute top-1 right-1 w-2.5 h-2.5 bg-red-500 rounded-full border border-white"></span>
            )}
          </button>

          {showNotifications && (
            <div className="absolute right-0 mt-2 w-80 bg-white rounded-lg shadow-xl border border-gray-200 z-50 max-h-96 overflow-y-auto">
              <div className="p-3 border-b font-semibold text-gray-700 flex justify-between items-center">
                <span>Notifications</span>
                <button
                  onClick={clearAllNotifications}
                  className="text-red-500 hover:text-red-700 text-sm flex items-center"
                >
                  <Trash2 className="w-4 h-4 mr-1" /> Clear All
                </button>
              </div>
              {notifications.length === 0 ? (
                <div className="p-4 text-center text-gray-500 text-sm">No notifications</div>
              ) : (
                <div>
                  {notifications.map(n => (
                    <div
                      key={n.id || n.notifId}
                      className={`p-3 border-b last:border-0 hover:bg-gray-50 cursor-pointer ${!(n.isRead || n.read) ? 'bg-blue-50' : ''} ${n.type === 'COMPLAINT_FILED' ? 'border-l-4 border-red-500' : ''}`}
                      onClick={() => markAsRead(n)}
                    >
                      <p className="text-sm text-gray-800">{n.message}</p>
                      <p className="text-xs text-gray-500 mt-1">{new Date(n.createdAt).toLocaleString()}</p>
                      {n.type === 'COMPLAINT_FILED' && (
                        <p className="text-xs text-red-500 font-medium mt-1">Complaint</p>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}
        </div>

        <span className="text-gray-600 mr-2">{currentUser?.name}</span>
        <div className="w-10 h-10 bg-indigo-600 rounded-full flex items-center justify-center text-white font-bold">
          {currentUser?.name?.charAt(0) || 'U'}
        </div>
      </div>
    </div>
  );
}
