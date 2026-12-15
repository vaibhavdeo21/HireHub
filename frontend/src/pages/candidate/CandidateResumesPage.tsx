import React, { useEffect, useState } from 'react';
import { Download, FileText, Star, Trash2, Upload } from 'lucide-react';
import { candidateApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { Resume } from '../../types/api';
import { ConfirmDialog, EmptyState, LoadingSpinner } from '../../components/ui/UiPrimitives';
import { formatBytes, formatDate } from '../../utils/formatters';

export const CandidateResumesPage: React.FC = () => {
  const { showToast } = useToast();
  const [resumes, setResumes] = useState<Resume[]>([]);
  const [loading, setLoading] = useState(true);
  const [uploading, setUploading] = useState(false);
  const [deleteId, setDeleteId] = useState<number | null>(null);

  const load = async () => {
    setLoading(true);
    try {
      setResumes(await candidateApi.listResumes());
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

  const handleUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploading(true);
    try {
      await candidateApi.uploadResume(file, resumes.length === 0);
      showToast('PDF resume uploaded securely.', 'success');
      void load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  const handleDownload = async (r: Resume) => {
    try {
      const response = await candidateApi.downloadResumeBlob(r.id);
      const url = URL.createObjectURL(new Blob([response.data], { type: 'application/pdf' }));
      const a = document.createElement('a');
      a.href = url;
      a.download = r.originalFilename;
      a.click();
      URL.revokeObjectURL(url);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const confirmDelete = async () => {
    if (deleteId == null) return;
    try {
      await candidateApi.deleteResume(deleteId);
      showToast('Resume deleted.', 'info');
      setDeleteId(null);
      void load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
      setDeleteId(null);
    }
  };

  if (loading) return <LoadingSpinner label="Loading resumes..." />;

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Resume Management</h1>
          <p className="text-sm text-slate-500">Upload PDF resumes (max 5 MB). Only you and authorized hiring teams can access them.</p>
        </div>
        <label className="btn-primary cursor-pointer">
          <Upload className="h-4 w-4" /> {uploading ? 'Uploading...' : 'Upload PDF Resume'}
          <input type="file" accept="application/pdf,.pdf" className="hidden" disabled={uploading} onChange={handleUpload} />
        </label>
      </div>

      {resumes.length === 0 ? (
        <EmptyState title="No resumes uploaded" description="Upload a PDF resume so you can attach it when applying for jobs." />
      ) : (
        <div className="grid gap-4">
          {resumes.map((r) => (
            <div key={r.id} className="card p-5 flex flex-wrap items-center justify-between gap-4">
              <div className="flex items-center gap-3">
                <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-brand-50 text-brand-600">
                  <FileText className="h-5 w-5" />
                </div>
                <div>
                  <div className="flex items-center gap-2">
                    <span className="font-semibold text-slate-900">{r.originalFilename}</span>
                    {r.isDefault && (
                      <span className="rounded-full bg-emerald-50 px-2 py-0.5 text-xs font-medium text-emerald-700">Default</span>
                    )}
                  </div>
                  <p className="text-xs text-slate-500">{formatBytes(r.fileSize)} · Uploaded {formatDate(r.uploadedAt)}</p>
                </div>
              </div>
              <div className="flex items-center gap-2">
                {!r.isDefault && (
                  <button
                    onClick={async () => {
                      await candidateApi.setDefaultResume(r.id);
                      showToast('Default resume updated.', 'success');
                      void load();
                    }}
                    className="btn-secondary text-xs"
                  >
                    <Star className="h-3.5 w-3.5" /> Set Default
                  </button>
                )}
                <button onClick={() => handleDownload(r)} className="btn-secondary text-xs">
                  <Download className="h-3.5 w-3.5" /> Download
                </button>
                <button onClick={() => setDeleteId(r.id)} className="btn-secondary text-xs text-rose-600">
                  <Trash2 className="h-3.5 w-3.5" /> Delete
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      <ConfirmDialog
        open={deleteId != null}
        title="Delete Resume"
        message="Are you sure you want to delete this resume? Resumes attached to submitted applications cannot be removed."
        confirmLabel="Delete"
        danger
        onConfirm={confirmDelete}
        onCancel={() => setDeleteId(null)}
      />
    </div>
  );
};
