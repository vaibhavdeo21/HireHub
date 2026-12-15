import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Sparkles } from 'lucide-react';
import { candidateApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { JobMatch } from '../../types/api';
import { EmptyState, LoadingSpinner } from '../../components/ui/UiPrimitives';
import { formatEnum } from '../../utils/formatters';

export const CandidateRecommendationsPage: React.FC = () => {
  const { showToast } = useToast();
  const [matches, setMatches] = useState<JobMatch[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    candidateApi
      .recommendations(25)
      .then(setMatches)
      .catch((err) => showToast(extractErrorMessage(err), 'error'))
      .finally(() => setLoading(false));
  }, [showToast]);

  if (loading) return <LoadingSpinner label="Computing smart job matches..." />;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Smart Job Recommendations</h1>
        <p className="text-sm text-slate-500">
          Ranked transparently using weighted skills (50%), experience (25%), location/work mode (15%), and job type (10%).
        </p>
      </div>

      {matches.length === 0 ? (
        <EmptyState
          title="No open jobs to match right now"
          description="Check back soon or ensure your profile skills and preferences are updated."
        />
      ) : (
        <div className="space-y-4">
          {matches.map((m) => (
            <div key={m.job.id} className="card p-6">
              <div className="flex flex-wrap items-start justify-between gap-4">
                <div>
                  <Link to={`/jobs/${m.job.id}`} className="text-lg font-semibold text-slate-900 hover:text-brand-600">
                    {m.job.title}
                  </Link>
                  <p className="text-sm text-slate-600">{m.job.companyName} · {m.job.location}</p>
                  <p className="mt-1 text-xs text-slate-500">
                    Experience: <span className="font-medium text-slate-700">{formatEnum(m.experienceCompatibility)}</span> ·{' '}
                    Location: <span className="font-medium text-slate-700">{formatEnum(m.locationCompatibility)}</span>
                  </p>
                </div>
                <div className="flex items-center gap-3">
                  <div className="flex items-center gap-1.5 rounded-xl bg-brand-50 px-3.5 py-2 text-brand-700">
                    <Sparkles className="h-4 w-4" />
                    <span className="text-lg font-bold">{m.overallMatchPercentage}%</span>
                  </div>
                  <Link to={`/jobs/${m.job.id}`} className="btn-primary text-xs">View &amp; Apply</Link>
                </div>
              </div>

              <div className="mt-4 grid gap-4 sm:grid-cols-2 border-t border-slate-100 pt-4 text-xs">
                <div>
                  <span className="font-semibold text-emerald-700">Matching Skills ({m.matchingSkills.length})</span>
                  <div className="mt-1.5 flex flex-wrap gap-1.5">
                    {m.matchingSkills.length === 0 ? (
                      <span className="text-slate-400">None yet</span>
                    ) : (
                      m.matchingSkills.map((s) => (
                        <span key={s} className="rounded bg-emerald-50 px-2 py-0.5 text-emerald-700">{s}</span>
                      ))
                    )}
                  </div>
                </div>
                <div>
                  <span className="font-semibold text-amber-700">Missing Skills ({m.missingSkills.length})</span>
                  <div className="mt-1.5 flex flex-wrap gap-1.5">
                    {m.missingSkills.length === 0 ? (
                      <span className="text-emerald-600">All listed skills matched!</span>
                    ) : (
                      m.missingSkills.map((s) => (
                        <span key={s} className="rounded bg-amber-50 px-2 py-0.5 text-amber-700">{s}</span>
                      ))
                    )}
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
