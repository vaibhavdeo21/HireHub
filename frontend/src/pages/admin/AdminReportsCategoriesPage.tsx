import React, { useEffect, useState } from 'react';
import { adminApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { JobCategory, JobReportItem, ReportStatus } from '../../types/api';
import { EmptyState, LoadingSpinner, StatusBadge } from '../../components/ui/UiPrimitives';

export const AdminReportsCategoriesPage: React.FC = () => {
  const { showToast } = useToast();
  const [reports, setReports] = useState<JobReportItem[]>([]);
  const [categories, setCategories] = useState<JobCategory[]>([]);
  const [newCategory, setNewCategory] = useState('');
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const [rep, cats] = await Promise.all([adminApi.reports({ page: 0 }), adminApi.categories()]);
      setReports(rep.content);
      setCategories(cats);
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

  const resolve = async (id: number, status: ReportStatus) => {
    try {
      await adminApi.resolveReport(id, status, status === 'RESOLVED_REMOVED' ? 'Removed by admin' : 'Dismissed');
      showToast('Report updated.', 'success');
      void load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const addCategory = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newCategory.trim()) return;
    try {
      await adminApi.createCategory(newCategory);
      setNewCategory('');
      showToast('Category created.', 'success');
      void load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Loading reports & categories..." />;

  return (
    <div className="space-y-8">
      <div className="space-y-4">
        <h1 className="text-2xl font-bold text-slate-900">Reported Job Postings</h1>
        {reports.length === 0 ? (
          <EmptyState title="No job reports" description="Flagged listings reported by users will appear here." />
        ) : (
          <div className="space-y-3">
            {reports.map((r) => (
              <div key={r.id} className="card p-4 flex flex-wrap items-center justify-between gap-4">
                <div>
                  <div className="flex items-center gap-2">
                    <span className="font-semibold text-slate-900">{r.jobTitle}</span>
                    <StatusBadge status={r.status} />
                  </div>
                  <p className="text-xs text-slate-600 mt-1">
                    {r.companyName} · Reason: <strong>{r.reason}</strong> · Reported by {r.reportedByEmail}
                  </p>
                  {r.details && <p className="text-xs text-slate-500 mt-1">{r.details}</p>}
                </div>
                {r.status === 'PENDING' && (
                  <div className="flex gap-2">
                    <button onClick={() => resolve(r.id, 'RESOLVED_REMOVED')} className="btn-danger text-xs">
                      Remove Job
                    </button>
                    <button onClick={() => resolve(r.id, 'DISMISSED')} className="btn-secondary text-xs">
                      Dismiss
                    </button>
                  </div>
                )}
              </div>
            ))}
          </div>
        )}
      </div>

      <div className="card p-6 space-y-4">
        <h2 className="text-lg font-bold text-slate-900">Job Categories</h2>
        <form onSubmit={addCategory} className="flex gap-2 max-w-md">
          <input
            required
            className="input-field"
            placeholder="New category name"
            value={newCategory}
            onChange={(e) => setNewCategory(e.target.value)}
          />
          <button type="submit" className="btn-primary">Add</button>
        </form>
        <div className="grid gap-2 sm:grid-cols-2 md:grid-cols-3">
          {categories.map((c) => (
            <div key={c.id} className="flex items-center justify-between rounded-lg border border-slate-200 px-3 py-2 text-sm">
              <span className={c.active ? 'text-slate-900 font-medium' : 'text-slate-400 line-through'}>{c.name}</span>
              <button
                onClick={async () => {
                  await adminApi.toggleCategory(c.id);
                  void load();
                }}
                className="text-xs font-medium text-brand-600 hover:underline"
              >
                {c.active ? 'Disable' : 'Enable'}
              </button>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
