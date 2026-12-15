import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Briefcase, Calendar, CheckCircle2, Users } from 'lucide-react';
import { Bar, BarChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { recruiterApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { RecruiterAnalytics } from '../../types/api';
import { LoadingSpinner, StatCard } from '../../components/ui/UiPrimitives';
import { formatEnum } from '../../utils/formatters';

export const RecruiterDashboardPage: React.FC = () => {
  const { showToast } = useToast();
  const [analytics, setAnalytics] = useState<RecruiterAnalytics | null>(null);
  const [loading, setLoading] = useState(true);
  const [missingCompany, setMissingCompany] = useState(false);

  useEffect(() => {
    recruiterApi
      .analytics()
      .then(setAnalytics)
      .catch((err) => {
        const msg = extractErrorMessage(err);
        if (msg.toLowerCase().includes('company')) {
          setMissingCompany(true);
        } else {
          showToast(msg, 'error');
        }
      })
      .finally(() => setLoading(false));
  }, [showToast]);

  if (loading) return <LoadingSpinner label="Loading recruiter workspace..." />;

  if (missingCompany) {
    return (
      <div className="card p-8 max-w-xl mx-auto text-center">
        <h2 className="text-xl font-bold text-slate-900">Set up your Company Profile</h2>
        <p className="mt-2 text-sm text-slate-600">
          Create your company profile before publishing job openings and reviewing candidates.
        </p>
        <Link to="/recruiter/company" className="btn-primary mt-6">
          Configure Company Profile
        </Link>
      </div>
    );
  }

  if (!analytics) return null;

  const chartData = Object.entries(analytics.pipelineBreakdown).map(([stage, count]) => ({
    stage: formatEnum(stage),
    count,
  }));

  return (
    <div className="space-y-8">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Recruiter Dashboard</h1>
          <p className="text-sm text-slate-500">Overview of your active jobs, candidate pipeline, and interviews.</p>
        </div>
        <Link to="/recruiter/jobs/new" className="btn-primary">Post New Job</Link>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard label="Total Jobs" value={analytics.totalJobs} sublabel={`${analytics.openJobs} currently open`} icon={<Briefcase className="h-5 w-5" />} />
        <StatCard label="Total Applicants" value={analytics.totalApplications} icon={<Users className="h-5 w-5" />} />
        <StatCard label="Upcoming Interviews" value={analytics.upcomingInterviews} icon={<Calendar className="h-5 w-5" />} />
        <StatCard label="Selection Rate" value={`${analytics.selectionRatePercentage}%`} icon={<CheckCircle2 className="h-5 w-5" />} />
      </div>

      <div className="card p-6">
        <h2 className="text-base font-semibold text-slate-900 mb-4">Recruitment Pipeline Funnel</h2>
        <div className="h-72 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={chartData}>
              <XAxis dataKey="stage" tick={{ fontSize: 11 }} />
              <YAxis allowDecimals={false} />
              <Tooltip />
              <Bar dataKey="count" fill="#2563EB" radius={[6, 6, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
};
