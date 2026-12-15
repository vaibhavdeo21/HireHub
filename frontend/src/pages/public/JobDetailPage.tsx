import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Bookmark, Building2, CheckCircle2, Flag, MapPin, ShieldCheck, Sparkles } from 'lucide-react';
import { candidateApi, jobsApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { JobDetail, JobMatch, Resume } from '../../types/api';
import { LoadingSpinner } from '../../components/ui/UiPrimitives';
import { formatDate, formatEnum, formatSalary } from '../../utils/formatters';

export const JobDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const jobId = Number(id);
  const { user } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [job, setJob] = useState<JobDetail | null>(null);
  const [match, setMatch] = useState<JobMatch | null>(null);
  const [resumes, setResumes] = useState<Resume[]>([]);
  const [loading, setLoading] = useState(true);

  const [applyOpen, setApplyOpen] = useState(false);
  const [selectedResumeId, setSelectedResumeId] = useState<string>('');
  const [coverLetter, setCoverLetter] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const [reportOpen, setReportOpen] = useState(false);
  const [reportReason, setReportReason] = useState('');
  const [reportDetails, setReportDetails] = useState('');

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        const data = await jobsApi.getById(jobId);
        setJob(data);
        if (user?.role === 'CANDIDATE') {
          const [m, resList] = await Promise.all([
            jobsApi.getMatch(jobId).catch(() => null),
            candidateApi.listResumes().catch(() => []),
          ]);
          setMatch(m);
          setResumes(resList);
          const def = resList.find((r) => r.isDefault) || resList[0];
          if (def) setSelectedResumeId(String(def.id));
        }
      } catch (err) {
        showToast(extractErrorMessage(err, 'Unable to load job details.'), 'error');
      } finally {
        setLoading(false);
      }
    };
    void load();
  }, [jobId, user, showToast]);

  const toggleSave = async () => {
    if (!user) {
      navigate('/login');
      return;
    }
    if (!job) return;
    try {
      if (job.savedByCurrentCandidate) {
        await candidateApi.unsaveJob(job.id);
        setJob({ ...job, savedByCurrentCandidate: false });
        showToast('Removed from saved jobs.', 'info');
      } else {
        await candidateApi.saveJob(job.id);
        setJob({ ...job, savedByCurrentCandidate: true });
        showToast('Job saved!', 'success');
      }
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleApply = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!job) return;
    setSubmitting(true);
    try {
      await candidateApi.apply(job.id, {
        resumeId: selectedResumeId ? Number(selectedResumeId) : undefined,
        coverLetter: coverLetter || undefined,
      });
      setJob({ ...job, appliedByCurrentCandidate: true });
      setApplyOpen(false);
      showToast('Application submitted successfully!', 'success');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSubmitting(false);
    }
  };

  const handleReport = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!job) return;
    try {
      await jobsApi.report(job.id, { reason: reportReason, details: reportDetails });
      setReportOpen(false);
      setReportReason('');
      setReportDetails('');
      showToast('Job reported for administrator review.', 'success');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Loading job details..." />;
  if (!job) return <div className="mx-auto max-w-4xl px-4 py-12 text-center">Job not found.</div>;

  return (
    <div className="mx-auto max-w-5xl px-4 py-10 sm:px-6 lg:px-8">
      <Link to="/jobs" className="text-sm font-medium text-brand-600 hover:underline">
        ← Back to all jobs
      </Link>

      <div className="mt-4 grid gap-6 lg:grid-cols-3">
        <div className="lg:col-span-2 space-y-6">
          <div className="card p-6 sm:p-8">
            <div className="flex flex-wrap items-start justify-between gap-4">
              <div>
                <h1 className="text-2xl font-bold text-slate-900">{job.title}</h1>
                <div className="mt-2 flex flex-wrap items-center gap-3 text-sm text-slate-600">
                  <span className="inline-flex items-center gap-1.5 font-medium text-slate-800">
                    <Building2 className="h-4 w-4 text-slate-400" /> {job.company.name}
                  </span>
                  {job.company.verificationStatus === 'VERIFIED' && (
                    <span className="inline-flex items-center gap-1 rounded-full bg-emerald-50 px-2.5 py-0.5 text-xs font-medium text-emerald-700">
                      <ShieldCheck className="h-3.5 w-3.5" /> Verified Employer
                    </span>
                  )}
                  <span className="inline-flex items-center gap-1">
                    <MapPin className="h-4 w-4 text-slate-400" /> {job.location}
                  </span>
                </div>
              </div>
              {user?.role === 'CANDIDATE' && (
                <div className="flex items-center gap-2">
                  <button onClick={toggleSave} className="btn-secondary">
                    <Bookmark className={`h-4 w-4 ${job.savedByCurrentCandidate ? 'fill-brand-600 text-brand-600' : ''}`} />
                    {job.savedByCurrentCandidate ? 'Saved' : 'Save'}
                  </button>
                  {job.appliedByCurrentCandidate ? (
                    <span className="inline-flex items-center gap-1.5 rounded-lg bg-emerald-50 px-4 py-2 text-sm font-semibold text-emerald-700 border border-emerald-200">
                      <CheckCircle2 className="h-4 w-4" /> Applied
                    </span>
                  ) : (
                    <button onClick={() => setApplyOpen(true)} className="btn-primary">
                      Apply Now
                    </button>
                  )}
                </div>
              )}
              {!user && (
                <Link to="/login" className="btn-primary">
                  Sign in to Apply
                </Link>
              )}
            </div>

            <div className="mt-6 grid grid-cols-2 sm:grid-cols-4 gap-4 border-y border-slate-200 py-4 text-xs">
              <div>
                <div className="text-slate-500">Work Mode</div>
                <div className="mt-1 font-semibold text-slate-900">{formatEnum(job.workMode)}</div>
              </div>
              <div>
                <div className="text-slate-500">Type</div>
                <div className="mt-1 font-semibold text-slate-900">{formatEnum(job.employmentType)}</div>
              </div>
              <div>
                <div className="text-slate-500">Experience</div>
                <div className="mt-1 font-semibold text-slate-900">
                  {formatEnum(job.experienceLevel)} ({job.minExperienceYears}+ yrs)
                </div>
              </div>
              <div>
                <div className="text-slate-500">Compensation</div>
                <div className="mt-1 font-semibold text-slate-900">
                  {formatSalary(job.salaryMin, job.salaryMax, job.currency)}
                </div>
              </div>
            </div>

            <div className="mt-6 space-y-6 text-sm leading-relaxed text-slate-700">
              <div>
                <h2 className="text-base font-semibold text-slate-900">Role Description</h2>
                <p className="mt-2 whitespace-pre-line">{job.description}</p>
              </div>
              {job.requirements && (
                <div>
                  <h2 className="text-base font-semibold text-slate-900">Requirements</h2>
                  <p className="mt-2 whitespace-pre-line">{job.requirements}</p>
                </div>
              )}
              {job.skills.length > 0 && (
                <div>
                  <h2 className="text-base font-semibold text-slate-900">Skills</h2>
                  <div className="mt-2 flex flex-wrap gap-2">
                    {job.skills.map((s) => (
                      <span
                        key={s.skillId}
                        className={`rounded-lg border px-3 py-1 text-xs font-medium ${
                          s.required
                            ? 'border-brand-200 bg-brand-50 text-brand-700'
                            : 'border-slate-200 bg-slate-50 text-slate-600'
                        }`}
                      >
                        {s.skillName} {s.required ? '(Required)' : '(Preferred)'}
                      </span>
                    ))}
                  </div>
                </div>
              )}
            </div>

            {user && (
              <div className="mt-8 border-t border-slate-200 pt-4 flex justify-between items-center text-xs text-slate-500">
                <span>Posted {formatDate(job.createdAt)}</span>
                <button
                  onClick={() => setReportOpen(true)}
                  className="inline-flex items-center gap-1 text-slate-500 hover:text-rose-600"
                >
                  <Flag className="h-3.5 w-3.5" /> Report Job
                </button>
              </div>
            )}
          </div>
        </div>

        {/* Sidebar */}
        <div className="space-y-6">
          {match && (
            <div className="card p-6 border-brand-200 bg-gradient-to-b from-brand-50/50 to-white">
              <div className="flex items-center justify-between">
                <span className="inline-flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wide text-brand-700">
                  <Sparkles className="h-4 w-4" /> Smart Match
                </span>
                <span className="text-2xl font-bold text-brand-700">{match.overallMatchPercentage}%</span>
              </div>
              <div className="mt-4 space-y-2 text-xs">
                <div className="flex justify-between">
                  <span className="text-slate-600">Experience</span>
                  <span className="font-semibold text-slate-900">{formatEnum(match.experienceCompatibility)}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-600">Location</span>
                  <span className="font-semibold text-slate-900">{formatEnum(match.locationCompatibility)}</span>
                </div>
              </div>
              {match.matchingSkills.length > 0 && (
                <div className="mt-4">
                  <div className="text-xs font-semibold text-emerald-700">Matching Skills</div>
                  <div className="mt-1.5 flex flex-wrap gap-1">
                    {match.matchingSkills.map((sk) => (
                      <span key={sk} className="rounded bg-emerald-50 px-2 py-0.5 text-xs text-emerald-700">
                        {sk}
                      </span>
                    ))}
                  </div>
                </div>
              )}
              {match.missingSkills.length > 0 && (
                <div className="mt-3">
                  <div className="text-xs font-semibold text-amber-700">Missing Skills</div>
                  <div className="mt-1.5 flex flex-wrap gap-1">
                    {match.missingSkills.map((sk) => (
                      <span key={sk} className="rounded bg-amber-50 px-2 py-0.5 text-xs text-amber-700">
                        {sk}
                      </span>
                    ))}
                  </div>
                </div>
              )}
            </div>
          )}

          <div className="card p-6">
            <h3 className="text-sm font-semibold text-slate-900">About {job.company.name}</h3>
            <p className="mt-2 text-xs leading-relaxed text-slate-600">
              {job.company.description || 'Verified employer hiring through HireFlow.'}
            </p>
            <div className="mt-4 space-y-1.5 text-xs text-slate-500">
              {job.company.industry && <div>Industry: <span className="text-slate-800">{job.company.industry}</span></div>}
              {job.company.companySize && <div>Size: <span className="text-slate-800">{job.company.companySize}</span></div>}
              {job.company.website && (
                <div>
                  Website:{' '}
                  <a href={job.company.website} target="_blank" rel="noreferrer" className="text-brand-600 hover:underline">
                    {job.company.website}
                  </a>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Apply Modal */}
      {applyOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="card w-full max-w-lg p-6">
            <h3 className="text-lg font-bold text-slate-900">Apply for {job.title}</h3>
            <form onSubmit={handleApply} className="mt-4 space-y-4">
              <div>
                <label className="label-text">Select Resume</label>
                {resumes.length === 0 ? (
                  <p className="text-xs text-amber-700 bg-amber-50 p-2.5 rounded-lg">
                    No PDF resume uploaded yet. You can apply now or{' '}
                    <Link to="/candidate/resumes" className="underline font-semibold">upload a resume</Link> first.
                  </p>
                ) : (
                  <select
                    className="input-field"
                    value={selectedResumeId}
                    onChange={(e) => setSelectedResumeId(e.target.value)}
                  >
                    {resumes.map((r) => (
                      <option key={r.id} value={r.id}>
                        {r.originalFilename} {r.isDefault ? '(Default)' : ''}
                      </option>
                    ))}
                  </select>
                )}
              </div>
              <div>
                <label className="label-text">Cover Letter (optional)</label>
                <textarea
                  rows={4}
                  className="input-field"
                  placeholder="Share why you are a great fit for this opportunity..."
                  value={coverLetter}
                  onChange={(e) => setCoverLetter(e.target.value)}
                />
              </div>
              <div className="flex justify-end gap-2">
                <button type="button" onClick={() => setApplyOpen(false)} className="btn-secondary">
                  Cancel
                </button>
                <button type="submit" disabled={submitting} className="btn-primary">
                  {submitting ? 'Submitting...' : 'Submit Application'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Report Modal */}
      {reportOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="card w-full max-w-md p-6">
            <h3 className="text-lg font-bold text-slate-900">Report Job Listing</h3>
            <form onSubmit={handleReport} className="mt-4 space-y-4">
              <div>
                <label className="label-text">Reason</label>
                <input
                  required
                  className="input-field"
                  placeholder="e.g. Misleading salary, spam, scam"
                  value={reportReason}
                  onChange={(e) => setReportReason(e.target.value)}
                />
              </div>
              <div>
                <label className="label-text">Details</label>
                <textarea
                  rows={3}
                  className="input-field"
                  value={reportDetails}
                  onChange={(e) => setReportDetails(e.target.value)}
                />
              </div>
              <div className="flex justify-end gap-2">
                <button type="button" onClick={() => setReportOpen(false)} className="btn-secondary">
                  Cancel
                </button>
                <button type="submit" className="btn-danger">Submit Report</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
