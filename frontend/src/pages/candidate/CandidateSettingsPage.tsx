import React, { useEffect, useState } from 'react';
import { candidateApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { CandidateProfile } from '../../types/api';
import { LoadingSpinner } from '../../components/ui/UiPrimitives';

export const CandidateSettingsPage: React.FC = () => {
  const { showToast } = useToast();
  const [profile, setProfile] = useState<CandidateProfile | null>(null);
  const [openToWork, setOpenToWork] = useState(true);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    candidateApi
      .getProfile()
      .then((p) => {
        setProfile(p);
        setOpenToWork(p.openToWork);
      })
      .catch((err) => showToast(extractErrorMessage(err), 'error'))
      .finally(() => setLoading(false));
  }, [showToast]);

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!profile) return;
    try {
      const updated = await candidateApi.updateProfile({
        fullName: profile.fullName,
        phone: profile.phone,
        headline: profile.headline,
        summary: profile.summary,
        location: profile.location,
        yearsOfExperience: profile.yearsOfExperience,
        preferredWorkMode: profile.preferredWorkMode || null,
        preferredEmploymentType: profile.preferredEmploymentType || null,
        expectedSalary: profile.expectedSalary ?? null,
        openToWork,
      });
      setProfile(updated);
      showToast('Settings updated.', 'success');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Loading settings..." />;

  return (
    <div className="max-w-2xl space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900">Candidate Settings</h1>
        <p className="text-sm text-slate-500">Manage job availability and visibility preferences.</p>
      </div>
      <form onSubmit={handleSave} className="card p-6 space-y-4">
        <div className="flex items-center justify-between">
          <div>
            <h3 className="text-sm font-semibold text-slate-900">Open to Work</h3>
            <p className="text-xs text-slate-500">Indicate whether you are actively looking for new opportunities.</p>
          </div>
          <input
            type="checkbox"
            checked={openToWork}
            onChange={(e) => setOpenToWork(e.target.checked)}
            className="h-4 w-4 accent-brand-600"
          />
        </div>
        <div className="pt-2 border-t border-slate-100 flex justify-end">
          <button type="submit" className="btn-primary">Save Settings</button>
        </div>
      </form>
    </div>
  );
};
