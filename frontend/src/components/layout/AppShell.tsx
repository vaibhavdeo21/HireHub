import React, { useEffect, useState } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  Bell,
  Briefcase,
  Building2,
  Calendar,
  FileText,
  LayoutDashboard,
  LogOut,
  Menu,
  ShieldCheck,
  Sparkles,
  User,
  Users,
  Bookmark,
  BarChart3,
  ClipboardList,
  Settings,
  X,
  Flag,
  ScrollText,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { sharedApi } from '../../api/endpoints';

interface NavItem {
  to: string;
  label: string;
  icon: React.ReactNode;
}

export const PublicLayout: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const dashboardPath =
    user?.role === 'CANDIDATE'
      ? '/candidate/dashboard'
      : user?.role === 'RECRUITER'
        ? '/recruiter/dashboard'
        : user?.role === 'ADMIN'
          ? '/admin/dashboard'
          : '/login';

  return (
    <div className="min-h-screen flex flex-col bg-slate-50">
      <header className="sticky top-0 z-30 border-b border-slate-200 bg-white/95 backdrop-blur">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
          <div className="flex items-center gap-8">
            <Link to="/" className="flex items-center gap-2.5 font-bold text-slate-900">
              <span className="flex h-8 w-8 items-center justify-center rounded-lg bg-navy-900 text-white text-sm">
                HF
              </span>
              <span className="text-lg tracking-tight">HireFlow</span>
            </Link>
            <nav className="hidden md:flex items-center gap-6 text-sm font-medium text-slate-600">
              <NavLink to="/jobs" className={({ isActive }) => (isActive ? 'text-brand-600' : 'hover:text-slate-900')}>
                Browse Jobs
              </NavLink>
              <NavLink to="/about" className={({ isActive }) => (isActive ? 'text-brand-600' : 'hover:text-slate-900')}>
                About
              </NavLink>
              <NavLink to="/contact" className={({ isActive }) => (isActive ? 'text-brand-600' : 'hover:text-slate-900')}>
                Contact
              </NavLink>
            </nav>
          </div>
          <div className="flex items-center gap-3">
            {user ? (
              <>
                <Link to={dashboardPath} className="btn-primary">
                  Dashboard
                </Link>
                <button
                  onClick={async () => {
                    await logout();
                    navigate('/');
                  }}
                  className="btn-secondary"
                >
                  Sign out
                </button>
              </>
            ) : (
              <>
                <Link to="/login" className="btn-secondary">
                  Sign in
                </Link>
                <Link to="/register" className="btn-primary">
                  Get Started
                </Link>
              </>
            )}
          </div>
        </div>
      </header>
      <main className="flex-1">
        <Outlet />
      </main>
      <footer className="border-t border-slate-200 bg-white py-8 text-xs text-slate-500">
        <div className="mx-auto flex max-w-7xl flex-col sm:flex-row items-center justify-between gap-4 px-4 sm:px-6 lg:px-8">
          <span>© {new Date().getFullYear()} HireFlow Recruitment Platform. Built with Spring Boot &amp; React.</span>
          <div className="flex gap-5">
            <Link to="/jobs" className="hover:text-slate-800">Jobs</Link>
            <Link to="/about" className="hover:text-slate-800">Architecture</Link>
            <Link to="/contact" className="hover:text-slate-800">Contact</Link>
          </div>
        </div>
      </footer>
    </div>
  );
};

export const DashboardLayout: React.FC = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [unread, setUnread] = useState(0);
  const [mobileOpen, setMobileOpen] = useState(false);

  useEffect(() => {
    let active = true;
    sharedApi
      .unreadCount()
      .then((c) => {
        if (active) setUnread(c);
      })
      .catch(() => {});
    return () => {
      active = false;
    };
  }, []);

  const navItems: NavItem[] =
    user?.role === 'CANDIDATE'
      ? [
          { to: '/candidate/dashboard', label: 'Dashboard', icon: <LayoutDashboard className="h-4 w-4" /> },
          { to: '/jobs', label: 'Find Jobs', icon: <Briefcase className="h-4 w-4" /> },
          { to: '/candidate/recommendations', label: 'Smart Matches', icon: <Sparkles className="h-4 w-4" /> },
          { to: '/candidate/applications', label: 'My Applications', icon: <ClipboardList className="h-4 w-4" /> },
          { to: '/candidate/saved', label: 'Saved Jobs', icon: <Bookmark className="h-4 w-4" /> },
          { to: '/candidate/interviews', label: 'Interviews', icon: <Calendar className="h-4 w-4" /> },
          { to: '/candidate/profile', label: 'My Profile', icon: <User className="h-4 w-4" /> },
          { to: '/candidate/resumes', label: 'Resumes', icon: <FileText className="h-4 w-4" /> },
          { to: '/candidate/notifications', label: 'Notifications', icon: <Bell className="h-4 w-4" /> },
          { to: '/candidate/settings', label: 'Settings', icon: <Settings className="h-4 w-4" /> },
        ]
      : user?.role === 'RECRUITER'
        ? [
            { to: '/recruiter/dashboard', label: 'Dashboard', icon: <LayoutDashboard className="h-4 w-4" /> },
            { to: '/recruiter/company', label: 'Company Profile', icon: <Building2 className="h-4 w-4" /> },
            { to: '/recruiter/jobs', label: 'Manage Jobs', icon: <Briefcase className="h-4 w-4" /> },
            { to: '/recruiter/jobs/new', label: 'Post New Job', icon: <Sparkles className="h-4 w-4" /> },
            { to: '/recruiter/applicants', label: 'Pipeline & Applicants', icon: <Users className="h-4 w-4" /> },
            { to: '/recruiter/interviews', label: 'Interviews', icon: <Calendar className="h-4 w-4" /> },
            { to: '/recruiter/analytics', label: 'Analytics', icon: <BarChart3 className="h-4 w-4" /> },
            { to: '/recruiter/notifications', label: 'Notifications', icon: <Bell className="h-4 w-4" /> },
          ]
        : [
            { to: '/admin/dashboard', label: 'Overview', icon: <LayoutDashboard className="h-4 w-4" /> },
            { to: '/admin/users', label: 'Users', icon: <Users className="h-4 w-4" /> },
            { to: '/admin/companies', label: 'Verification', icon: <ShieldCheck className="h-4 w-4" /> },
            { to: '/admin/moderation', label: 'Job Moderation', icon: <Briefcase className="h-4 w-4" /> },
            { to: '/admin/reports', label: 'Reports & Categories', icon: <Flag className="h-4 w-4" /> },
            { to: '/admin/audit-logs', label: 'Audit Logs', icon: <ScrollText className="h-4 w-4" /> },
          ];

  const notifPath =
    user?.role === 'CANDIDATE'
      ? '/candidate/notifications'
      : user?.role === 'RECRUITER'
        ? '/recruiter/notifications'
        : '/admin/dashboard';

  return (
    <div className="min-h-screen flex bg-slate-50">
      {/* Desktop Sidebar */}
      <aside className="hidden lg:flex lg:w-64 lg:flex-col lg:fixed lg:inset-y-0 border-r border-slate-200 bg-white">
        <div className="flex h-16 items-center gap-2.5 border-b border-slate-200 px-6">
          <Link to="/" className="flex items-center gap-2.5 font-bold text-slate-900">
            <span className="flex h-8 w-8 items-center justify-center rounded-lg bg-navy-900 text-white text-sm">
              HF
            </span>
            <span className="text-lg tracking-tight">HireFlow</span>
          </Link>
        </div>
        <nav className="flex-1 space-y-1 p-4 overflow-y-auto">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) =>
                `flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium transition ${
                  isActive
                    ? 'bg-brand-50 text-brand-700'
                    : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
                }`
              }
            >
              {item.icon}
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>
        <div className="border-t border-slate-200 p-4">
          <div className="mb-3 px-2">
            <p className="text-sm font-semibold text-slate-900 truncate">{user?.fullName}</p>
            <p className="text-xs text-slate-500 truncate">{user?.email}</p>
          </div>
          <button
            onClick={async () => {
              await logout();
              navigate('/login');
            }}
            className="btn-secondary w-full justify-start"
          >
            <LogOut className="h-4 w-4" /> Sign out
          </button>
        </div>
      </aside>

      {/* Mobile Drawer */}
      {mobileOpen && (
        <div className="fixed inset-0 z-50 flex lg:hidden">
          <div className="fixed inset-0 bg-slate-900/50" onClick={() => setMobileOpen(false)} />
          <div className="relative flex w-64 flex-col bg-white p-4 shadow-xl">
            <div className="flex items-center justify-between pb-4 border-b border-slate-200">
              <span className="font-bold text-slate-900">HireFlow</span>
              <button onClick={() => setMobileOpen(false)}>
                <X className="h-5 w-5 text-slate-500" />
              </button>
            </div>
            <nav className="mt-4 space-y-1 flex-1">
              {navItems.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  onClick={() => setMobileOpen(false)}
                  className={({ isActive }) =>
                    `flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium ${
                      isActive ? 'bg-brand-50 text-brand-700' : 'text-slate-600'
                    }`
                  }
                >
                  {item.icon}
                  <span>{item.label}</span>
                </NavLink>
              ))}
            </nav>
          </div>
        </div>
      )}

      {/* Main Content */}
      <div className="flex-1 lg:pl-64 flex flex-col min-w-0">
        <header className="sticky top-0 z-20 flex h-16 items-center justify-between border-b border-slate-200 bg-white/95 px-4 sm:px-8 backdrop-blur">
          <div className="flex items-center gap-3">
            <button className="lg:hidden p-1.5 rounded-lg border border-slate-200" onClick={() => setMobileOpen(true)}>
              <Menu className="h-5 w-5 text-slate-700" />
            </button>
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">
              {user?.role} Workspace
            </span>
          </div>
          <div className="flex items-center gap-4">
            <Link to={notifPath} className="relative rounded-lg p-2 text-slate-500 hover:bg-slate-100">
              <Bell className="h-5 w-5" />
              {unread > 0 && (
                <span className="absolute right-1 top-1 flex h-4 min-w-[16px] items-center justify-center rounded-full bg-brand-600 px-1 text-[10px] font-bold text-white">
                  {unread}
                </span>
              )}
            </Link>
          </div>
        </header>
        <main className="flex-1 p-4 sm:p-8 max-w-7xl w-full mx-auto">
          <Outlet />
        </main>
      </div>
    </div>
  );
};
