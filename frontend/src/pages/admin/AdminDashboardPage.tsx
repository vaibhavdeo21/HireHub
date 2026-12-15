import React, { useEffect, useState } from 'react';
import { Briefcase, Building2, Flag, ShieldAlert, Users } from 'lucide-react';
import { Bar, BarChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { adminApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { AdminDashboardStats } from '../../types/api';
import { LoadingSpinner, StatCard } from '../../components/ui/UiPrimitives';

export const AdminDashboardPage: React.FC = () => {
  const { showToast } = useToast();
  const [stats, setStats] = useState<AdminDashboardStats | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    adminApi
      .dashboard()
      .then(setStats)
      .catch((err) => showToast(extractErrorMessage(err), 'error'))
      .finally(() => setLoading(false));
  }, [showToast]);

  if (loading) return <LoadingSpinner label="Loading platform metrics..." />;
  if (!stats) return null;

  const chartData = [
    { metric: 'Candidates', value: stats.totalCandidates },
    { metric: 'Recruiters', value: stats.totalRecruiters },
    { metric: 'Companies', value: stats.totalCompanies },
    { metric: 'Open Jobs', value: stats.openJobs },
    { metric: 'Applications', value: stats.totalApplications },
  ];

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Platform Administration</h1>
        <p className="text-sm text-slate-500">Monitor users, company verifications, reported listings, and system activity.</p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
        <StatCard label="Total Users" value={stats.totalUsers} sublabel={`${stats.suspendedUsers} suspended`} icon={<Users className="h-5 w-5" />} />
        <StatCard label="Companies" value={stats.totalCompanies} sublabel={`${stats.pendingCompanyVerifications} pending`} icon={<Building2 className="h-5 w-5" />} />
        <StatCard label="Open Jobs" value={stats.openJobs} icon={<Briefcase className="h-5 w-5" />} />
        <StatCard label="Applications" value={stats.totalApplications} icon={<ShieldAlert className="h-5 w-5" />} />
        <StatCard label="Pending Reports" value={stats.pendingReports} icon={<Flag className="h-5 w-5" />} />
      </div>

      <div className="card p-6">
        <h2 className="text-base font-semibold text-slate-900 mb-4">Platform Scale Snapshot</h2>
        <div className="h-72">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={chartData}>
              <XAxis dataKey="metric" />
              <YAxis allowDecimals={false} />
              <Tooltip />
              <Bar dataKey="value" fill="#0F172A" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
};
