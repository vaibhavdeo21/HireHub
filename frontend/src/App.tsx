import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { ToastProvider } from './context/ToastContext';
import { DashboardLayout, PublicLayout } from './components/layout/AppShell';
import { ProtectedRoute } from './routes/ProtectedRoute';

import { LandingPage } from './pages/public/LandingPage';
import { LoginPage } from './pages/public/LoginPage';
import { RegisterPage } from './pages/public/RegisterPage';
import { JobListingsPage } from './pages/public/JobListingsPage';
import { JobDetailPage } from './pages/public/JobDetailPage';
import { AboutPage } from './pages/public/AboutPage';
import { ContactPage } from './pages/public/ContactPage';

import { CandidateDashboardPage } from './pages/candidate/CandidateDashboardPage';
import { CandidateProfilePage } from './pages/candidate/CandidateProfilePage';
import { CandidateResumesPage } from './pages/candidate/CandidateResumesPage';
import { CandidateApplicationsPage } from './pages/candidate/CandidateApplicationsPage';
import { CandidateSavedJobsPage } from './pages/candidate/CandidateSavedJobsPage';
import { CandidateRecommendationsPage } from './pages/candidate/CandidateRecommendationsPage';
import { CandidateInterviewsPage } from './pages/candidate/CandidateInterviewsPage';
import { NotificationsPage } from './pages/candidate/NotificationsPage';
import { CandidateSettingsPage } from './pages/candidate/CandidateSettingsPage';

import { RecruiterDashboardPage } from './pages/recruiter/RecruiterDashboardPage';
import { RecruiterCompanyPage } from './pages/recruiter/RecruiterCompanyPage';
import { RecruiterJobsPage } from './pages/recruiter/RecruiterJobsPage';
import { RecruiterJobFormPage } from './pages/recruiter/RecruiterJobFormPage';
import { RecruiterApplicantsPage } from './pages/recruiter/RecruiterApplicantsPage';
import { RecruiterInterviewsPage } from './pages/recruiter/RecruiterInterviewsPage';
import { RecruiterAnalyticsPage } from './pages/recruiter/RecruiterAnalyticsPage';

import { AdminDashboardPage } from './pages/admin/AdminDashboardPage';
import { AdminUsersPage } from './pages/admin/AdminUsersPage';
import { AdminCompaniesPage } from './pages/admin/AdminCompaniesPage';
import { AdminModerationPage } from './pages/admin/AdminModerationPage';
import { AdminReportsCategoriesPage } from './pages/admin/AdminReportsCategoriesPage';
import { AdminAuditLogsPage } from './pages/admin/AdminAuditLogsPage';

export const AppRoutes: React.FC = () => (
  <Routes>
    <Route element={<PublicLayout />}>
      <Route path="/" element={<LandingPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/jobs" element={<JobListingsPage />} />
      <Route path="/jobs/:id" element={<JobDetailPage />} />
      <Route path="/about" element={<AboutPage />} />
      <Route path="/contact" element={<ContactPage />} />
    </Route>

    <Route element={<ProtectedRoute allowedRoles={['CANDIDATE']} />}>
      <Route path="/candidate" element={<DashboardLayout />}>
        <Route path="dashboard" element={<CandidateDashboardPage />} />
        <Route path="profile" element={<CandidateProfilePage />} />
        <Route path="resumes" element={<CandidateResumesPage />} />
        <Route path="applications" element={<CandidateApplicationsPage />} />
        <Route path="saved" element={<CandidateSavedJobsPage />} />
        <Route path="recommendations" element={<CandidateRecommendationsPage />} />
        <Route path="interviews" element={<CandidateInterviewsPage />} />
        <Route path="notifications" element={<NotificationsPage />} />
        <Route path="settings" element={<CandidateSettingsPage />} />
      </Route>
    </Route>

    <Route element={<ProtectedRoute allowedRoles={['RECRUITER']} />}>
      <Route path="/recruiter" element={<DashboardLayout />}>
        <Route path="dashboard" element={<RecruiterDashboardPage />} />
        <Route path="company" element={<RecruiterCompanyPage />} />
        <Route path="jobs" element={<RecruiterJobsPage />} />
        <Route path="jobs/new" element={<RecruiterJobFormPage />} />
        <Route path="jobs/:id/edit" element={<RecruiterJobFormPage />} />
        <Route path="applicants" element={<RecruiterApplicantsPage />} />
        <Route path="interviews" element={<RecruiterInterviewsPage />} />
        <Route path="analytics" element={<RecruiterAnalyticsPage />} />
        <Route path="notifications" element={<NotificationsPage />} />
      </Route>
    </Route>

    <Route element={<ProtectedRoute allowedRoles={['ADMIN']} />}>
      <Route path="/admin" element={<DashboardLayout />}>
        <Route path="dashboard" element={<AdminDashboardPage />} />
        <Route path="users" element={<AdminUsersPage />} />
        <Route path="companies" element={<AdminCompaniesPage />} />
        <Route path="moderation" element={<AdminModerationPage />} />
        <Route path="reports" element={<AdminReportsCategoriesPage />} />
        <Route path="audit-logs" element={<AdminAuditLogsPage />} />
      </Route>
    </Route>

    <Route path="*" element={<Navigate to="/" replace />} />
  </Routes>
);

export function App() {
  return (
    <BrowserRouter>
      <ToastProvider>
        <AuthProvider>
          <AppRoutes />
        </AuthProvider>
      </ToastProvider>
    </BrowserRouter>
  );
}

export default App;
