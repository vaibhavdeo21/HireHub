import React, { useEffect, useState } from 'react';
import { Bar, BarChart, Cell, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { recruiterApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { RecruiterAnalytics } from '../../types/api';
import { LoadingSpinner, StatCard } from '../../components/ui/UiPrimitives';
import { formatEnum } from '../../utils/formatters';

const COLORS = ['#2563EB', '#3B82F6', '#0EA5E9', '#6366F1', '#10B981', '#F43F5E', '#94A3B8'];

export const RecruiterAnalyticsPage: React.FC = () => {
  const { showToast } = useToast();
  const [data, setData] = useState<RecruiterAnalytics | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    recruiterApi
      .analytics()
      .then(setData)
      .catch((err) => showToast(extractErrorMessage(err), 'error'))
      .finally(() => setLoading(false));
  }, [showToast]);

  if (loading) return <LoadingSpinner label="Loading hiring analytics..." />;
  if (!data) return null;

  const series = Object.entries(data.pipelineBreakdown).map(([k, v]) => ({
    name: formatEnum(k),
    value: v,
  }));

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Hiring Analytics</h1>
        <p className="text-sm text-slate-500">Live recruitment conversion metrics across your company.</p>
      </div>

      <div className="grid gap-4 sm:grid-cols-4">
        <StatCard label="Total Jobs" value={data.totalJobs} />
        <StatCard label="Open Roles" value={data.openJobs} />
        <StatCard label="Applications" value={data.totalApplications} />
        <StatCard label="Selection Rate" value={`${data.selectionRatePercentage}%`} />
      </div>

      <div className="grid gap-6 lg:grid-cols-2">
        <div className="card p-6">
          <h2 className="text-base font-semibold text-slate-900 mb-4">Candidates by Stage</h2>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={series}>
                <XAxis dataKey="name" tick={{ fontSize: 10 }} />
                <YAxis allowDecimals={false} />
                <Tooltip />
                <Bar dataKey="value" fill="#2563EB" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
        <div className="card p-6">
          <h2 className="text-base font-semibold text-slate-900 mb-4">Stage Distribution</h2>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={series.filter((s) => s.value > 0)} dataKey="value" nameKey="name" outerRadius={95} label>
                  {series.map((_, idx) => (
                    <Cell key={idx} fill={COLORS[idx % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>
    </div>
  );
};
