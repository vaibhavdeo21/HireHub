import React, { useEffect, useState } from 'react';
import { adminApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { Company, VerificationStatus } from '../../types/api';
import { EmptyState, LoadingSpinner, Pagination, StatusBadge } from '../../components/ui/UiPrimitives';

export const AdminCompaniesPage: React.FC = () => {
  const { showToast } = useToast();
  const [companies, setCompanies] = useState<Company[]>([]);
  const [status, setStatus] = useState<VerificationStatus | ''>('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);

  const load = async (targetPage = page) => {
    setLoading(true);
    try {
      const res = await adminApi.companies({ status: status || undefined, page: targetPage });
      setCompanies(res.content);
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
  }, [page, status]);

  const updateVerification = async (id: number, vStatus: VerificationStatus) => {
    try {
      await adminApi.verifyCompany(id, vStatus);
      showToast(`Company marked ${vStatus}.`, 'success');
      void load(page);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Company Verification</h1>
          <p className="text-sm text-slate-500">Review employer details and grant verified badges.</p>
        </div>
        <select className="input-field w-48" value={status} onChange={(e) => { setPage(0); setStatus(e.target.value as VerificationStatus | ''); }}>
          <option value="">All Statuses</option>
          <option value="PENDING">Pending</option>
          <option value="VERIFIED">Verified</option>
          <option value="REJECTED">Rejected</option>
        </select>
      </div>

      {loading ? (
        <LoadingSpinner label="Loading companies..." />
      ) : companies.length === 0 ? (
        <EmptyState title="No companies found" />
      ) : (
        <div className="space-y-4">
          {companies.map((c) => (
            <div key={c.id} className="card p-5 flex flex-wrap items-center justify-between gap-4">
              <div>
                <div className="flex items-center gap-2.5">
                  <h3 className="text-base font-semibold text-slate-900">{c.name}</h3>
                  <StatusBadge status={c.verificationStatus} />
                </div>
                <p className="text-xs text-slate-500 mt-1">
                  {c.industry || 'Industry N/A'} · {c.location || 'Location N/A'} {c.website ? `· ${c.website}` : ''}
                </p>
              </div>
              <div className="flex gap-2">
                {c.verificationStatus !== 'VERIFIED' && (
                  <button onClick={() => updateVerification(c.id, 'VERIFIED')} className="btn-primary text-xs">
                    Verify
                  </button>
                )}
                {c.verificationStatus !== 'REJECTED' && (
                  <button onClick={() => updateVerification(c.id, 'REJECTED')} className="btn-secondary text-xs text-rose-600">
                    Reject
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
