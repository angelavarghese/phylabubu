import React, { useState } from 'react';
import { BookOpen, Eye, EyeOff } from 'lucide-react';
import apiClient from '../api/client';

export default function SetPasswordPage({ username, role, onPasswordSet, activationRequired = false }) {
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [oldPassword, setOldPassword] = useState('');
  const [activationToken, setActivationToken] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [showOldPassword, setShowOldPassword] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [requiresOldPassword, setRequiresOldPassword] = useState(false);
  const [requiresActivation, setRequiresActivation] = useState(activationRequired);

  const containsSequence = (value) => {
    for (let index = 0; index < value.length - 2; index += 1) {
      const first = value.charCodeAt(index);
      const second = value.charCodeAt(index + 1);
      const third = value.charCodeAt(index + 2);
      if ((first + 1 === second && second + 1 === third) ||
          (first - 1 === second && second - 1 === third)) {
        return true;
      }
    }
    return false;
  };

  const passwordRequirements = [
    { label: 'At least 10 characters', check: (value) => value.length >= 10 },
    { label: 'No more than 128 characters', check: (value) => value.length <= 128 },
    { label: 'One uppercase letter (A-Z)', check: (value) => /[A-Z]/.test(value) },
    { label: 'One lowercase letter (a-z)', check: (value) => /[a-z]/.test(value) },
    { label: 'One digit (0-9)', check: (value) => /[0-9]/.test(value) },
    { label: 'One special character (!@#$%^&*()_+-=[]{}|;:,.<>?)', check: (value) => /[!@#$%^&*()_+\-=\x5B\]{}|;:,.<>?]/.test(value) },
    { label: 'No three consecutive ascending or descending characters', check: (value) => !containsSequence(value) },
    { label: 'Cannot contain your username', check: (value) => !value.toLowerCase().includes((username || '').toLowerCase()) }
  ];

  const checkRequirement = (requirement) => requirement.check(password);

  const allRequirementsMet = passwordRequirements.every(req => checkRequirement(req));
  const passwordsMatch = password === confirmPassword && password.length > 0;

  const handleSetPassword = async (e) => {
    e.preventDefault();
    setError('');

    if (!passwordsMatch) {
      setError('Passwords do not match');
      return;
    }

    if (!allRequirementsMet) {
      setError('Password does not meet all requirements');
      return;
    }

    setLoading(true);
    try {
      const payload = {
        username,
        role,
        password
      };
      
      // Include oldPassword if provided
      if (oldPassword) {
        payload.oldPassword = oldPassword;
      }
      if (!requiresOldPassword && activationToken.trim()) {
        payload.activationToken = activationToken.trim();
      }

      await apiClient.post('/auth/set-password', payload);

      onPasswordSet();
    } catch (err) {
      const message = err.response?.data?.message || '';
      setError('Unable to set password. Check the requirements and try again.');
      
      // If server says old password is required, show the field
      if (message.toLowerCase().includes('old password is required')) {
        setRequiresOldPassword(true);
      }
      if (message.toLowerCase().includes('activation code')) {
        setRequiresActivation(true);
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 flex items-center justify-center p-4">
      <div className="bg-white rounded-lg shadow-xl p-8 w-full max-w-md">
        <div className="text-center mb-8">
          <BookOpen className="w-16 h-16 text-indigo-600 mx-auto mb-4" />
          <h1 className="text-3xl font-bold text-gray-800">{requiresOldPassword ? 'Reset' : 'Set'} Password</h1>
          <p className="text-gray-600 mt-2">{requiresOldPassword ? 'Change password for' : 'First-time setup for'} {username}</p>
        </div>

        {error && (
          <div className="mb-4 p-4 bg-red-100 border border-red-400 text-red-700 rounded">
            {error}
          </div>
        )}

        <form onSubmit={handleSetPassword}>
          {!requiresOldPassword && requiresActivation && (
            <div className="mb-4">
              <label className="block text-gray-700 mb-2">Email activation code</label>
              <input
                type="text"
                value={activationToken}
                onChange={(e) => setActivationToken(e.target.value)}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                placeholder="Enter the code sent to your email"
                autoComplete="one-time-code"
                required
              />
            </div>
          )}

          {requiresOldPassword && (
            <div className="mb-4">
              <label className="block text-gray-700 mb-2">Current Password</label>
              <div className="relative">
                <input
                  type={showOldPassword ? 'text' : 'password'}
                  value={oldPassword}
                  onChange={(e) => setOldPassword(e.target.value)}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                  placeholder="Enter current password"
                  required
                />
                <button
                  type="button"
                  onClick={() => setShowOldPassword(!showOldPassword)}
                  className="absolute right-3 top-2.5 text-gray-400"
                >
                  {showOldPassword ? <EyeOff size={20} /> : <Eye size={20} />}
                </button>
              </div>
            </div>
          )}

          <div className="mb-4">
            <label className="block text-gray-700 mb-2">New Password</label>
            <div className="relative">
              <input
                type={showPassword ? 'text' : 'password'}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                placeholder="Enter new password"
              />
              <button
                type="button"
                onClick={() => setShowPassword(!showPassword)}
                className="absolute right-3 top-2.5 text-gray-400"
              >
                {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
              </button>
            </div>
          </div>

          <div className="mb-6">
            <label className="block text-gray-700 mb-2">Confirm Password</label>
            <div className="relative">
              <input
                type={showConfirmPassword ? 'text' : 'password'}
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
                placeholder="Confirm password"
              />
              <button
                type="button"
                onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                className="absolute right-3 top-2.5 text-gray-400"
              >
                {showConfirmPassword ? <EyeOff size={20} /> : <Eye size={20} />}
              </button>
            </div>
          </div>

          <div className="mb-6 p-4 bg-gray-50 rounded-lg">
            <h3 className="font-semibold text-gray-800 mb-3">Password Requirements:</h3>
            <ul className="space-y-2">
              {passwordRequirements.map((req, idx) => (
                <li
                  key={idx}
                  className={`flex items-center gap-2 text-sm ${
                    checkRequirement(req) ? 'text-green-600' : 'text-gray-500'
                  }`}
                >
                  <div className={`w-4 h-4 rounded-full border-2 flex items-center justify-center ${
                    checkRequirement(req) 
                      ? 'border-green-600 bg-green-600' 
                      : 'border-gray-300'
                  }`}>
                    {checkRequirement(req) && <span className="text-white text-xs">✓</span>}
                  </div>
                  {req.label}
                </li>
              ))}
            </ul>
          </div>

          <button
            type="submit"
            disabled={!allRequirementsMet || !passwordsMatch || loading ||
              (requiresOldPassword && !oldPassword) ||
              (requiresActivation && !activationToken.trim())}
            className="w-full bg-indigo-600 text-white py-2 rounded-lg hover:bg-indigo-700 transition duration-200 disabled:bg-gray-400 disabled:cursor-not-allowed"
          >
            {loading ? (requiresOldPassword ? 'Resetting...' : 'Setting Password...') : (requiresOldPassword ? 'Reset Password' : 'Set Password')}
          </button>
        </form>
      </div>
    </div>
  );
}
