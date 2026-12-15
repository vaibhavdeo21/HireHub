import React, { useEffect, useState } from 'react';
import { Calendar, MapPin } from 'lucide-react';
import { sharedApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { InterviewItem } from '../../types/api';
import { EmptyState, LoadingSpinner, StatusBadge } from '../../components/ui/UiPrimitives';
import { formatDateTime, formatEnum } from '../../utils/formatters';

export const CandidateInterviewsPage: React.FC = () => {
  const { showToast } = useToast();
  const [interviews, setInterviews] = useState<InterviewItem[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    sharedApi
      .myInterviews(0)
      .then((res) => setInterviews(res.content))
      .catch((err) => showToast(extractErrorMessage(err), 'error'))
      .finally(() => setLoading(false));
  }, [showToast]);

  if (loading) return <LoadingSpinner label="Loading interview schedule..." />;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Interview Schedule</h1>
        <p className="text-sm text-slate-500">Upcoming and past interviews across your active applications.</p>
      </div>

      {interviews.length === 0 ? (
        <EmptyState title="No interviews scheduled" description="When a recruiter schedules an interview, it will appear here." />
      ) : (
        <div className="space-y-4">
          {interviews.map((i) => (
            <div key={i.id} className="card p-5 flex flex-wrap items-start justify-between gap-4">
              <div>
                <div className="flex items-center gap-2.5">
                  <h3 className="text-base font-semibold text-slate-900">{i.jobTitle}</h3>
                  <StatusBadge status={i.status} />
                </div>
                <p className="text-sm text-slate-600">{i.companyName} · Interviewer: {i.recruiterName}</p>
                <div className="mt-2 flex flex-wrap gap-4 text-xs text-slate-500">
                  <span className="inline-flex items-center gap-1">
                    <Calendar className="h-3.5 w-3.5" /> {formatDateTime(i.scheduledStart)} – {formatDateTime(i.scheduledEnd)}
                  </span>
                  <span className="inline-flex items-center gap-1">
                    <MapPin className="h-3.5 w-3.5" /> {formatEnum(i.interviewType)}: {i.meetingLinkOrLocation}
                  </span>
                </div>
                {i.notes && <p className="mt-2 text-xs text-slate-600 bg-slate-50 p-2.5 rounded-lg">{i.notes}</p>}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
