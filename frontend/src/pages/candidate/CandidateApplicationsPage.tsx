import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ChevronDown, ChevronUp } from 'lucide-react';
import { candidateApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { ApplicationDetail, ApplicationSummary } from '../../types/api';
import { ConfirmDialog, EmptyState, LoadingSpinner, Pagination, StatusBadge } from '../../components/ui/UiPrimitives';
import { formatDate, formatDateTime } from '../../utils/formatters';

export const CandidateApplicationsPage: React.FC = () => {
  const { showToast } = useToast();
  const [apps, setApps] = useState<ApplicationSummary[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [expanded, setExpanded] = useState<Record<number, ApplicationDetail>>({});
  const [withdrawId, setWithdrawId] = useState<number | null>(null);

  const load = async (targetPage = page) => {
    setLoading(true);
    try {
      const res = await candidateApi.myApplications(targetPage);
      setApps(res.content);
      setTotalPages(res.totalPages);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void load(page);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page]);

  const toggleDetails = async (id: number) => {
    if (expanded[id]) {
      const copy = { ...expanded };
      delete copy[id];
      setExpanded(copy);
      return;
    }
    try {
      const detail = await candidateApi.getApplication(id);
      setExpanded((prev) => ({ ...prev, [id]: detail }));
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const confirmWithdraw = async () => {
    if (withdrawId == null) return;
    try {
      await candidateApi.withdrawApplication(withdrawId);
      showToast('Application withdrawn.', 'info');
      setWithdrawId(null);
      void load(page);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
      setWithdrawId(null);
    }
  };

  if (loading) return <LoadingSpinner label="Loading applications..." />;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">My Applications</h1>
        <p className="text-sm text-slate-500">Follow every status update across your recruitment pipeline.</p>
      </div>

      {apps.length === 0 ? (
        <EmptyState
          title="No applications yet"
          description="Discover open jobs and submit your first application."
          action={<Link to="/jobs" className="btn-primary">Browse Jobs</Link>}
        />
      ) : (
        <div className="space-y-4">
          {apps.map((app) => {
            const detail = expanded[app.id];
            const canWithdraw = ['APPLIED', 'UNDER_REVIEW', 'SHORTLISTED', 'INTERVIEW_SCHEDULED'].includes(app.status);
            return (
              <div key={app.id} className="card p-5">
                <div className="flex flex-wrap items-center justify-between gap-4">
                  <div>
                    <Link to={`/jobs/${app.jobId}`} className="text-base font-semibold text-slate-900 hover:text-brand-600">
                      {app.jobTitle}
                    </Link>
                    <p className="text-sm text-slate-600">{app.companyName}</p>
                    <p className="mt-1 text-xs text-slate-400">
                      Applied {formatDate(app.appliedAt)}
                      {app.matchScoreSnapshot != null && ` · Match Score ${app.matchScoreSnapshot}%`}
                    </p>
                  </div>
                  <div className="flex items-center gap-3">
                    <StatusBadge status={app.status} />
                    <button onClick={() => toggleDetails(app.id)} className="btn-secondary text-xs">
                      Timeline {detail ? <ChevronUp className="h-3.5 w-3.5" /> : <ChevronDown className="h-3.5 w-3.5" />}
                    </button>
                    {canWithdraw && (
                      <button onClick={() => setWithdrawId(app.id)} className="btn-secondary text-xs text-rose-600">
                        Withdraw
                      </button>
                    )}
                  </div>
                </div>

                {detail && (
                  <div className="mt-4 border-t border-slate-200 pt-4 space-y-3">
                    {detail.coverLetter && (
                      <div className="text-xs text-slate-600 bg-slate-50 p-3 rounded-lg">
                        <span className="font-semibold text-slate-800">Cover Letter:</span> {detail.coverLetter}
                      </div>
                    )}
                    <div className="space-y-2">
                      <h4 className="text-xs font-semibold uppercase tracking-wide text-slate-500">Status History</h4>
                      {detail.history.map((h) => (
                        <div key={h.id} className="flex items-start justify-between text-xs border-l-2 border-brand-500 pl-3 py-1">
                          <div>
                            <span className="font-semibold text-slate-800">{h.newStatus}</span>
                            {h.comment && <p className="text-slate-600 mt-0.5">{h.comment}</p>}
                          </div>
                          <span className="text-slate-400">{formatDateTime(h.changedAt)}</span>
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            );
          })}
          <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        </div>
      )}

      <ConfirmDialog
        open={withdrawId != null}
        title="Withdraw Application"
        message="Are you sure you want to withdraw this application? This action cannot be undone."
        confirmLabel="Withdraw"
        danger
        onConfirm={confirmWithdraw}
        onCancel={() => setWithdrawId(null)}
      />
    </div>
  );
};
