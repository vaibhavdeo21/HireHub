import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Edit3, Plus, Users } from 'lucide-react';
import { recruiterApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { JobStatus, JobSummary } from '../../types/api';
import { EmptyState, LoadingSpinner, Pagination, StatusBadge } from '../../components/ui/UiPrimitives';
import { formatDate, formatEnum } from '../../utils/formatters';

export const RecruiterJobsPage: React.FC = () => {
  const { showToast } = useToast();
  const [jobs, setJobs] = useState<JobSummary[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);

  const load = async (targetPage = page) => {
    setLoading(true);
    try {
      const res = await recruiterApi.listJobs(targetPage);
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

  const changeStatus = async (id: number, status: JobStatus) => {
    try {
      await recruiterApi.updateJobStatus(id, status);
      showToast(`Job status updated to ${status}.`, 'success');
      void load(page);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Loading company jobs..." />;

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Manage Job Postings</h1>
          <p className="text-sm text-slate-500">Create, edit, pause, or close roles for your company.</p>
        </div>
        <Link to="/recruiter/jobs/new" className="btn-primary">
          <Plus className="h-4 w-4" /> Post Job
        </Link>
      </div>

      {jobs.length === 0 ? (
        <EmptyState
          title="No jobs posted yet"
          description="Publish your first job opening to start receiving applications."
          action={<Link to="/recruiter/jobs/new" className="btn-primary">Create Job</Link>}
        />
      ) : (
        <div className="space-y-4">
          {jobs.map((job) => (
            <div key={job.id} className="card p-5 flex flex-wrap items-center justify-between gap-4">
              <div>
                <div className="flex items-center gap-2.5">
                  <h3 className="text-base font-semibold text-slate-900">{job.title}</h3>
                  <StatusBadge status={job.status} />
                </div>
                <p className="mt-1 text-xs text-slate-500">
                  {job.location} · {formatEnum(job.workMode)} · {formatEnum(job.employmentType)} · Posted {formatDate(job.createdAt)}
                </p>
              </div>
              <div className="flex flex-wrap items-center gap-2">
                <Link to={`/recruiter/applicants?jobId=${job.id}`} className="btn-secondary text-xs">
                  <Users className="h-3.5 w-3.5" /> Applicants
                </Link>
                <Link to={`/recruiter/jobs/${job.id}/edit`} className="btn-secondary text-xs">
                  <Edit3 className="h-3.5 w-3.5" /> Edit
                </Link>
                {job.status === 'OPEN' && (
                  <button onClick={() => changeStatus(job.id, 'PAUSED')} className="btn-secondary text-xs">
                    Pause
                  </button>
                )}
                {(job.status === 'PAUSED' || job.status === 'DRAFT' || job.status === 'CLOSED') && (
                  <button onClick={() => changeStatus(job.id, 'OPEN')} className="btn-secondary text-xs text-emerald-700">
                    Reopen
                  </button>
                )}
                {job.status !== 'CLOSED' && job.status !== 'REMOVED' && (
                  <button onClick={() => changeStatus(job.id, 'CLOSED')} className="btn-secondary text-xs text-rose-600">
                    Close
                  </button>
                )}
              </div>
            </div>
          ))}
          <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        </div>
      )}
    </div>
  );
};
