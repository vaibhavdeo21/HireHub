import React, { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Calendar, Download, Eye, MessageSquarePlus, X } from 'lucide-react';
import { candidateApi, recruiterApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import {
  ApplicationDetail,
  ApplicationStatus,
  ApplicationSummary,
  CandidateProfile,
  InterviewType,
  JobSummary,
} from '../../types/api';
import { EmptyState, LoadingSpinner, Pagination, StatusBadge } from '../../components/ui/UiPrimitives';
import { formatDate, formatDateTime } from '../../utils/formatters';

const ALLOWED_NEXT: Record<ApplicationStatus, ApplicationStatus[]> = {
  APPLIED: ['UNDER_REVIEW', 'SHORTLISTED', 'INTERVIEW_SCHEDULED', 'REJECTED'],
  UNDER_REVIEW: ['SHORTLISTED', 'INTERVIEW_SCHEDULED', 'SELECTED', 'REJECTED'],
  SHORTLISTED: ['INTERVIEW_SCHEDULED', 'SELECTED', 'REJECTED'],
  INTERVIEW_SCHEDULED: ['SHORTLISTED', 'SELECTED', 'REJECTED'],
  SELECTED: [],
  REJECTED: [],
  WITHDRAWN: [],
};

export const RecruiterApplicantsPage: React.FC = () => {
  const [searchParams] = useSearchParams();
  const initialJobId = searchParams.get('jobId') || '';
  const { showToast } = useToast();

  const [jobs, setJobs] = useState<JobSummary[]>([]);
  const [apps, setApps] = useState<ApplicationSummary[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);

  const [jobId, setJobId] = useState(initialJobId);
  const [statusFilter, setStatusFilter] = useState<ApplicationStatus | ''>('');
  const [keyword, setKeyword] = useState('');

  const [selectedDetail, setSelectedDetail] = useState<ApplicationDetail | null>(null);
  const [candidateProfile, setCandidateProfile] = useState<CandidateProfile | null>(null);
  const [nextStatus, setNextStatus] = useState<ApplicationStatus | ''>('');
  const [statusComment, setStatusComment] = useState('');
  const [noteText, setNoteText] = useState('');

  // Schedule interview form inside modal
  const [interviewOpen, setInterviewOpen] = useState(false);
  const [startStr, setStartStr] = useState('');
  const [endStr, setEndStr] = useState('');
  const [intType, setIntType] = useState<InterviewType>('VIDEO');
  const [meetingLink, setMeetingLink] = useState('');
  const [intNotes, setIntNotes] = useState('');

  useEffect(() => {
    recruiterApi.listJobs(0).then((r) => setJobs(r.content)).catch(() => {});
  }, []);

  const load = async (targetPage = page) => {
    setLoading(true);
    try {
      const res = await recruiterApi.listApplications({
        jobId: jobId ? Number(jobId) : undefined,
        status: statusFilter || undefined,
        keyword: keyword || undefined,
        page: targetPage,
      });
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
  }, [page, jobId, statusFilter]);

  const openInspector = async (app: ApplicationSummary) => {
    try {
      const [detail, prof] = await Promise.all([
        candidateApi.getApplication(app.id),
        recruiterApi.viewCandidateProfile(app.candidateId),
      ]);
      setSelectedDetail(detail);
      setCandidateProfile(prof);
      const transitions = ALLOWED_NEXT[detail.status] || [];
      setNextStatus(transitions[0] || '');
      setStatusComment('');
      setNoteText('');
      setInterviewOpen(false);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleStatusUpdate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedDetail || !nextStatus) return;
    try {
      const updated = await recruiterApi.updateApplicationStatus(selectedDetail.id, nextStatus, statusComment || undefined);
      setSelectedDetail(updated);
      const transitions = ALLOWED_NEXT[updated.status] || [];
      setNextStatus(transitions[0] || '');
      setStatusComment('');
      showToast('Pipeline status updated.', 'success');
      void load(page);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleAddNote = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedDetail || !noteText.trim()) return;
    try {
      const added = await recruiterApi.addNote(selectedDetail.id, noteText);
      setSelectedDetail({
        ...selectedDetail,
        recruiterNotes: [added, ...selectedDetail.recruiterNotes],
      });
      setNoteText('');
      showToast('Private note saved.', 'success');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleScheduleInterview = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedDetail) return;
    try {
      await recruiterApi.scheduleInterview({
        applicationId: selectedDetail.id,
        scheduledStart: new Date(startStr).toISOString(),
        scheduledEnd: new Date(endStr).toISOString(),
        interviewType: intType,
        meetingLinkOrLocation: meetingLink,
        notes: intNotes || undefined,
      });
      showToast('Interview scheduled and candidate notified!', 'success');
      setInterviewOpen(false);
      const refreshed = await candidateApi.getApplication(selectedDetail.id);
      setSelectedDetail(refreshed);
      void load(page);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const downloadResume = async (resumeId: number, filename: string) => {
    try {
      const res = await candidateApi.downloadResumeBlob(resumeId);
      const url = URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      a.click();
      URL.revokeObjectURL(url);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Applicants &amp; Recruitment Pipeline</h1>
        <p className="text-sm text-slate-500">Review candidates, inspect resumes, advance stages, and schedule interviews.</p>
      </div>

      <div className="card p-4 grid gap-3 sm:grid-cols-4">
        <select className="input-field" value={jobId} onChange={(e) => { setPage(0); setJobId(e.target.value); }}>
          <option value="">All Company Jobs</option>
          {jobs.map((j) => (
            <option key={j.id} value={j.id}>{j.title}</option>
          ))}
        </select>
        <select className="input-field" value={statusFilter} onChange={(e) => { setPage(0); setStatusFilter(e.target.value as ApplicationStatus | ''); }}>
          <option value="">All Pipeline Stages</option>
          <option value="APPLIED">Applied</option>
          <option value="UNDER_REVIEW">Under Review</option>
          <option value="SHORTLISTED">Shortlisted</option>
          <option value="INTERVIEW_SCHEDULED">Interview Scheduled</option>
          <option value="SELECTED">Selected</option>
          <option value="REJECTED">Rejected</option>
          <option value="WITHDRAWN">Withdrawn</option>
        </select>
        <input
          className="input-field"
          placeholder="Search candidate name or email..."
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
        />
        <button onClick={() => { setPage(0); void load(0); }} className="btn-primary">Search</button>
      </div>

      {loading ? (
        <LoadingSpinner label="Loading applicants..." />
      ) : apps.length === 0 ? (
        <EmptyState title="No applicants found" description="Try changing the job or pipeline stage filters." />
      ) : (
        <div className="card overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-xs font-semibold uppercase text-slate-500">
              <tr>
                <th className="px-4 py-3">Candidate</th>
                <th className="px-4 py-3">Job</th>
                <th className="px-4 py-3">Match</th>
                <th className="px-4 py-3">Stage</th>
                <th className="px-4 py-3">Applied</th>
                <th className="px-4 py-3 text-right">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {apps.map((app) => (
                <tr key={app.id} className="hover:bg-slate-50">
                  <td className="px-4 py-3">
                    <div className="font-semibold text-slate-900">{app.candidateName}</div>
                    <div className="text-xs text-slate-500">{app.candidateHeadline || app.candidateEmail}</div>
                  </td>
                  <td className="px-4 py-3 text-slate-700">{app.jobTitle}</td>
                  <td className="px-4 py-3 font-semibold text-brand-700">
                    {app.matchScoreSnapshot != null ? `${app.matchScoreSnapshot}%` : '—'}
                  </td>
                  <td className="px-4 py-3"><StatusBadge status={app.status} /></td>
                  <td className="px-4 py-3 text-xs text-slate-500">{formatDate(app.appliedAt)}</td>
                  <td className="px-4 py-3 text-right">
                    <button onClick={() => openInspector(app)} className="btn-secondary text-xs">
                      <Eye className="h-3.5 w-3.5" /> Review
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="px-4 pb-4">
            <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
          </div>
        </div>
      )}

      {/* Inspector Modal */}
      {selectedDetail && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">
          <div className="card w-full max-w-3xl max-h-[90vh] overflow-y-auto p-6 space-y-6">
            <div className="flex items-start justify-between border-b border-slate-200 pb-4">
              <div>
                <div className="flex items-center gap-3">
                  <h2 className="text-xl font-bold text-slate-900">{selectedDetail.candidateName}</h2>
                  <StatusBadge status={selectedDetail.status} />
                </div>
                <p className="text-sm text-slate-600">{selectedDetail.jobTitle} · {selectedDetail.candidateEmail}</p>
              </div>
              <button onClick={() => setSelectedDetail(null)} className="text-slate-400 hover:text-slate-700">
                <X className="h-5 w-5" />
              </button>
            </div>

            {/* Profile & Resume */}
            {candidateProfile && (
              <div className="grid gap-4 sm:grid-cols-2 bg-slate-50 p-4 rounded-xl text-xs">
                <div>
                  <div className="font-semibold text-slate-800">Profile Summary</div>
                  <p className="mt-1 text-slate-600">
                    {candidateProfile.headline || '—'} ({candidateProfile.yearsOfExperience} yrs exp · {candidateProfile.location || 'Location N/A'})
                  </p>
                  <div className="mt-2 flex flex-wrap gap-1">
                    {candidateProfile.skills.map((s) => (
                      <span key={s.id} className="rounded bg-white border border-slate-200 px-2 py-0.5 text-slate-700">
                        {s.skillName}
                      </span>
                    ))}
                  </div>
                </div>
                <div className="flex flex-col justify-between items-start sm:items-end gap-2">
                  {selectedDetail.resumeId && (
                    <button
                      onClick={() => downloadResume(selectedDetail.resumeId!, selectedDetail.resumeFilename || 'resume.pdf')}
                      className="btn-secondary text-xs"
                    >
                      <Download className="h-3.5 w-3.5" /> Download Resume ({selectedDetail.resumeFilename})
                    </button>
                  )}
                  {!['REJECTED', 'WITHDRAWN', 'SELECTED'].includes(selectedDetail.status) && (
                    <button onClick={() => setInterviewOpen(!interviewOpen)} className="btn-primary text-xs">
                      <Calendar className="h-3.5 w-3.5" /> {interviewOpen ? 'Hide Interview Form' : 'Schedule Interview'}
                    </button>
                  )}
                </div>
              </div>
            )}

            {/* Schedule Interview Inline Form */}
            {interviewOpen && (
              <form onSubmit={handleScheduleInterview} className="rounded-xl border border-brand-200 bg-brand-50/40 p-4 space-y-3">
                <h3 className="text-sm font-semibold text-slate-900">Schedule Conflict-Checked Interview</h3>
                <div className="grid gap-3 sm:grid-cols-2">
                  <div>
                    <label className="label-text">Start Time</label>
                    <input required type="datetime-local" className="input-field" value={startStr} onChange={(e) => setStartStr(e.target.value)} />
                  </div>
                  <div>
                    <label className="label-text">End Time</label>
                    <input required type="datetime-local" className="input-field" value={endStr} onChange={(e) => setEndStr(e.target.value)} />
                  </div>
                  <div>
                    <label className="label-text">Interview Type</label>
                    <select className="input-field" value={intType} onChange={(e) => setIntType(e.target.value as InterviewType)}>
                      <option value="VIDEO">Video</option>
                      <option value="TECHNICAL">Technical</option>
                      <option value="HR">HR</option>
                      <option value="PHONE">Phone</option>
                      <option value="ONSITE">Onsite</option>
                    </select>
                  </div>
                  <div>
                    <label className="label-text">Meeting Link / Location</label>
                    <input required className="input-field" placeholder="https://meet.google.com/..." value={meetingLink} onChange={(e) => setMeetingLink(e.target.value)} />
                  </div>
                </div>
                <input className="input-field" placeholder="Notes or instructions for candidate..." value={intNotes} onChange={(e) => setIntNotes(e.target.value)} />
                <div className="flex justify-end">
                  <button type="submit" className="btn-primary text-xs">Confirm &amp; Send Invite</button>
                </div>
              </form>
            )}

            {/* Pipeline Transition */}
            {ALLOWED_NEXT[selectedDetail.status]?.length > 0 && (
              <form onSubmit={handleStatusUpdate} className="space-y-3 border-t border-slate-200 pt-4">
                <h3 className="text-sm font-semibold text-slate-900">Advance Recruitment Stage</h3>
                <div className="grid gap-3 sm:grid-cols-3">
                  <select className="input-field" value={nextStatus} onChange={(e) => setNextStatus(e.target.value as ApplicationStatus)}>
                    {ALLOWED_NEXT[selectedDetail.status].map((st) => (
                      <option key={st} value={st}>{st}</option>
                    ))}
                  </select>
                  <input
                    className="input-field sm:col-span-2"
                    placeholder="Optional comment for candidate & history..."
                    value={statusComment}
                    onChange={(e) => setStatusComment(e.target.value)}
                  />
                </div>
                <button type="submit" className="btn-primary text-xs">Update Status</button>
              </form>
            )}

            {/* Private Recruiter Notes */}
            <div className="border-t border-slate-200 pt-4 space-y-3">
              <h3 className="text-sm font-semibold text-slate-900">Private Recruiter Notes (Hidden from Candidate)</h3>
              <form onSubmit={handleAddNote} className="flex gap-2">
                <input
                  required
                  className="input-field flex-1"
                  placeholder="Add internal evaluation note..."
                  value={noteText}
                  onChange={(e) => setNoteText(e.target.value)}
                />
                <button type="submit" className="btn-secondary text-xs">
                  <MessageSquarePlus className="h-4 w-4" /> Add Note
                </button>
              </form>
              <div className="space-y-2">
                {selectedDetail.recruiterNotes.map((n) => (
                  <div key={n.id} className="rounded-lg bg-amber-50/70 border border-amber-200/70 p-3 text-xs">
                    <div className="flex justify-between font-semibold text-slate-800">
                      <span>{n.recruiterName}</span>
                      <span className="text-slate-400">{formatDateTime(n.createdAt)}</span>
                    </div>
                    <p className="mt-1 text-slate-700">{n.noteText}</p>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
