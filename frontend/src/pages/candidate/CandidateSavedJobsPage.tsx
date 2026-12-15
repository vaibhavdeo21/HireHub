import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Trash2 } from 'lucide-react';
import { candidateApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { JobSummary } from '../../types/api';
import { EmptyState, LoadingSpinner, Pagination } from '../../components/ui/UiPrimitives';
import { formatEnum, formatSalary } from '../../utils/formatters';

export const CandidateSavedJobsPage: React.FC = () => {
  const { showToast } = useToast();
  const [jobs, setJobs] = useState<JobSummary[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);

  const load = async (targetPage = page) => {
    setLoading(true);
    try {
      const res = await candidateApi.listSavedJobs(targetPage);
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

  if (loading) return <LoadingSpinner label="Loading saved jobs..." />;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Saved Jobs</h1>
        <p className="text-sm text-slate-500">Bookmark opportunities to compare or apply later.</p>
      </div>

      {jobs.length === 0 ? (
        <EmptyState
          title="No saved jobs"
          description="Browse open roles and click Save to keep track of your favourites."
          action={<Link to="/jobs" className="btn-primary">Explore Jobs</Link>}
        />
      ) : (
        <div className="space-y-4">
          {jobs.map((job) => (
            <div key={job.id} className="card p-5 flex flex-wrap items-center justify-between gap-4">
              <div>
                <Link to={`/jobs/${job.id}`} className="text-base font-semibold text-slate-900 hover:text-brand-600">
                  {job.title}
                </Link>
                <p className="text-sm text-slate-600">{job.companyName} · {job.location}</p>
                <p className="mt-1 text-xs text-slate-500">
                  {formatEnum(job.workMode)} · {formatSalary(job.salaryMin, job.salaryMax, job.currency)}
                </p>
              </div>
              <div className="flex items-center gap-2">
                <Link to={`/jobs/${job.id}`} className="btn-primary text-xs">View Job</Link>
                <button
                  onClick={async () => {
                    await candidateApi.unsaveJob(job.id);
                    showToast('Removed from saved jobs.', 'info');
                    void load(page);
                  }}
                  className="btn-secondary text-xs text-rose-600"
                >
                  <Trash2 className="h-3.5 w-3.5" /> Remove
                </button>
              </div>
            </div>
          ))}
          <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        </div>
      )}
    </div>
  );
};
