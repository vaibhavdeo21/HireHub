import React from 'react';
import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Role } from '../types/api';
import { LoadingSpinner } from '../components/ui/UiPrimitives';

export const ProtectedRoute: React.FC<{ allowedRoles?: Role[] }> = ({ allowedRoles }) => {
  const { user, loading } = useAuth();

  if (loading) {
    return <LoadingSpinner label="Verifying session..." />;
  }
  if (!user) {
    return <Navigate to="/login" replace />;
  }
  if (allowedRoles && !allowedRoles.includes(user.role)) {
    const fallback =
      user.role === 'CANDIDATE'
        ? '/candidate/dashboard'
        : user.role === 'RECRUITER'
          ? '/recruiter/dashboard'
          : '/admin/dashboard';
    return <Navigate to={fallback} replace />;
  }
  return <Outlet />;
};
