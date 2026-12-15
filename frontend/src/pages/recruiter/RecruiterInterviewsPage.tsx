import React, { useEffect, useState } from 'react';
import { Calendar, MapPin, Trash2 } from 'lucide-react';
import { recruiterApi, sharedApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { InterviewItem, InterviewStatus } from '../../types/api';
import { ConfirmDialog, EmptyState, LoadingSpinner, StatusBadge } from '../../components/ui/UiPrimitives';
import { formatDateTime, formatEnum } from '../../utils/formatters';

export const RecruiterInterviewsPage: React.FC = () => {
  const { showToast } = useToast();
  const [interviews, setInterviews] = useState<InterviewItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [cancelId, setCancelId] = useState<number | null>(null);

  const load = async () => {
    setLoading(true);
    try {
      const res = await sharedApi.myInterviews(0);
      setInterviews(res.content);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const markCompleted = async (i: InterviewItem) => {
    try {
      await recruiterApi.updateInterview(i.id, {
        scheduledStart: i.scheduledStart,
        scheduledEnd: i.scheduledEnd,
        interviewType: i.interviewType,
        meetingLinkOrLocation: i.meetingLinkOrLocation,
        status: 'COMPLETED' as InterviewStatus,
        notes: i.notes,
      });
      showToast('Interview marked completed.', 'success');
      void load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const confirmCancel = async () => {
    if (cancelId == null) return;
    try {
      await recruiterApi.cancelInterview(cancelId);
      showToast('Interview cancelled.', 'info');
      setCancelId(null);
      void load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
      setCancelId(null);
    }
  };

  if (loading) return <LoadingSpinner label="Loading scheduled interviews..." />;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Interview Management</h1>
        <p className="text-sm text-slate-500">Schedule new interviews from the Applicants pipeline or manage upcoming sessions here.</p>
      </div>

      {interviews.length === 0 ? (
        <EmptyState title="No interviews scheduled" description="Open an applicant in the Pipeline page to schedule a conflict-checked interview." />
      ) : (
        <div className="space-y-4">
          {interviews.map((i) => (
            <div key={i.id} className="card p-5 flex flex-wrap items-center justify-between gap-4">
              <div>
                <div className="flex items-center gap-2.5">
                  <h3 className="text-base font-semibold text-slate-900">{i.candidateName}</h3>
                  <StatusBadge status={i.status} />
                </div>
                <p className="text-sm text-slate-600">{i.jobTitle}</p>
                <div className="mt-2 flex flex-wrap gap-4 text-xs text-slate-500">
                  <span className="inline-flex items-center gap-1">
                    <Calendar className="h-3.5 w-3.5" /> {formatDateTime(i.scheduledStart)} – {formatDateTime(i.scheduledEnd)}
                  </span>
                  <span className="inline-flex items-center gap-1">
                    <MapPin className="h-3.5 w-3.5" /> {formatEnum(i.interviewType)}: {i.meetingLinkOrLocation}
                  </span>
                </div>
              </div>
              {i.status !== 'CANCELLED' && i.status !== 'COMPLETED' && (
                <div className="flex items-center gap-2">
                  <button onClick={() => markCompleted(i)} className="btn-secondary text-xs text-emerald-700">
                    Mark Completed
                  </button>
                  <button onClick={() => setCancelId(i.id)} className="btn-secondary text-xs text-rose-600">
                    <Trash2 className="h-3.5 w-3.5" /> Cancel
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      <ConfirmDialog
        open={cancelId != null}
        title="Cancel Interview"
        message="Cancel this scheduled interview and notify the candidate?"
        confirmLabel="Cancel Interview"
        danger
        onConfirm={confirmCancel}
        onCancel={() => setCancelId(null)}
      />
    </div>
  );
};
