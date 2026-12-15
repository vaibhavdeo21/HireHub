import React, { useEffect, useState } from 'react';
import { adminApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { JobSummary } from '../../types/api';
import { ConfirmDialog, EmptyState, LoadingSpinner, Pagination, StatusBadge } from '../../components/ui/UiPrimitives';

export const AdminModerationPage: React.FC = () => {
  const { showToast } = useToast();
  const [jobs, setJobs] = useState<JobSummary[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [removeId, setRemoveId] = useState<number | null>(null);

  const load = async (targetPage = page) => {
    setLoading(true);
    try {
      const res = await adminApi.jobs(targetPage);
      setJobs(res.content);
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

  const confirmRemove = async () => {
    if (removeId == null) return;
    try {
      await adminApi.removeJob(removeId);
      showToast('Job listing removed.', 'info');
      setRemoveId(null);
      void load(page);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
      setRemoveId(null);
    }
  };

  if (loading) return <LoadingSpinner label="Loading jobs for moderation..." />;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Job Moderation</h1>
        <p className="text-sm text-slate-500">Audit all job listings and remove fraudulent or policy-violating posts.</p>
      </div>

      {jobs.length === 0 ? (
        <EmptyState title="No jobs in platform" />
      ) : (
        <div className="space-y-3">
          {jobs.map((j) => (
            <div key={j.id} className="card p-4 flex flex-wrap items-center justify-between gap-4">
              <div>
                <div className="flex items-center gap-2">
                  <span className="font-semibold text-slate-900">{j.title}</span>
                  <StatusBadge status={j.status} />
                </div>
                <p className="text-xs text-slate-500">{j.companyName} · {j.location}</p>
              </div>
              {j.status !== 'REMOVED' && (
                <button onClick={() => setRemoveId(j.id)} className="btn-danger text-xs">
                  Remove Job
                </button>
              )}
            </div>
          ))}
          <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        </div>
      )}

      <ConfirmDialog
        open={removeId != null}
        title="Remove Job Posting"
        message="This will permanently hide the job from public search and record an audit log entry."
        confirmLabel="Remove Job"
        danger
        onConfirm={confirmRemove}
        onCancel={() => setRemoveId(null)}
      />
    </div>
  );
};
