import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Bell, Bookmark, Calendar, ClipboardList, Sparkles } from 'lucide-react';
import { candidateApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { CandidateDashboard } from '../../types/api';
import { EmptyState, LoadingSpinner, StatCard } from '../../components/ui/UiPrimitives';
import { formatEnum } from '../../utils/formatters';

export const CandidateDashboardPage: React.FC = () => {
  const [data, setData] = useState<CandidateDashboard | null>(null);
  const [loading, setLoading] = useState(true);
  const { showToast } = useToast();

  useEffect(() => {
    candidateApi
      .dashboard()
      .then(setData)
      .catch((err) => showToast(extractErrorMessage(err), 'error'))
      .finally(() => setLoading(false));
  }, [showToast]);

  if (loading) return <LoadingSpinner label="Loading your dashboard..." />;
  if (!data) return null;

  return (
    <div className="space-y-8">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Candidate Dashboard</h1>
          <p className="text-sm text-slate-500">Track applications, upcoming interviews, and smart job matches.</p>
        </div>
        <Link to="/jobs" className="btn-primary">Browse Open Jobs</Link>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
        <StatCard label="Applications" value={data.totalApplications} icon={<ClipboardList className="h-5 w-5" />} />
        <StatCard label="Shortlisted" value={data.shortlistedApplications} icon={<Sparkles className="h-5 w-5" />} />
        <StatCard label="Interviews" value={data.upcomingInterviews} icon={<Calendar className="h-5 w-5" />} />
        <StatCard label="Saved Jobs" value={data.savedJobsCount} icon={<Bookmark className="h-5 w-5" />} />
        <StatCard label="Unread Alerts" value={data.unreadNotifications} icon={<Bell className="h-5 w-5" />} />
      </div>

      <div>
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-lg font-semibold text-slate-900">Top Recommended Jobs</h2>
          <Link to="/candidate/recommendations" className="text-sm font-medium text-brand-600 hover:underline">
            View all matches →
          </Link>
        </div>

        {data.topRecommendations.length === 0 ? (
          <EmptyState
            title="No job recommendations yet"
            description="Add skills and preferences to your profile to unlock tailored job scores."
            action={<Link to="/candidate/profile" className="btn-primary">Complete Profile</Link>}
          />
        ) : (
          <div className="grid gap-4 md:grid-cols-2">
            {data.topRecommendations.map((m) => (
              <Link
                key={m.job.id}
                to={`/jobs/${m.job.id}`}
                className="card p-5 transition hover:border-brand-300"
              >
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <h3 className="font-semibold text-slate-900">{m.job.title}</h3>
                    <p className="text-sm text-slate-600">{m.job.companyName} · {m.job.location}</p>
                    <p className="mt-1 text-xs text-slate-500">
                      {formatEnum(m.job.workMode)} · {formatEnum(m.job.employmentType)}
                    </p>
                  </div>
                  <span className="rounded-lg bg-brand-50 px-2.5 py-1 text-sm font-bold text-brand-700">
                    {m.overallMatchPercentage}%
                  </span>
                </div>
                {m.matchingSkills.length > 0 && (
                  <div className="mt-3 flex flex-wrap gap-1.5">
                    {m.matchingSkills.slice(0, 4).map((s) => (
                      <span key={s} className="rounded bg-emerald-50 px-2 py-0.5 text-xs text-emerald-700">{s}</span>
                    ))}
                  </div>
                )}
              </Link>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
