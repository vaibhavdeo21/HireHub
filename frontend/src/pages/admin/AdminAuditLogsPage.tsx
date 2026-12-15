import React, { useEffect, useState } from 'react';
import { adminApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { AuditLogItem, PlatformSettingItem } from '../../types/api';
import { LoadingSpinner, Pagination } from '../../components/ui/UiPrimitives';
import { formatDateTime } from '../../utils/formatters';

export const AdminAuditLogsPage: React.FC = () => {
  const { showToast } = useToast();
  const [logs, setLogs] = useState<AuditLogItem[]>([]);
  const [settings, setSettings] = useState<PlatformSettingItem[]>([]);
  const [actionFilter, setActionFilter] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);

  const loadLogs = async (targetPage = page) => {
    setLoading(true);
    try {
      const [logRes, setRes] = await Promise.all([
        adminApi.auditLogs({ action: actionFilter || undefined, page: targetPage }),
        adminApi.settings(),
      ]);
      setLogs(logRes.content);
      setTotalPages(logRes.totalPages);
      setSettings(setRes);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadLogs(page);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page]);

  const saveSetting = async (key: string, value: string) => {
    try {
      await adminApi.updateSetting(key, value);
      showToast(`Setting ${key} updated.`, 'success');
      void loadLogs(page);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Loading audit logs..." />;

  return (
    <div className="space-y-8">
      <div className="space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="text-2xl font-bold text-slate-900">Security Audit Logs</h1>
            <p className="text-sm text-slate-500">Immutable trace of authentication and administrative operations.</p>
          </div>
          <div className="flex gap-2">
            <input
              className="input-field w-56"
              placeholder="Filter by action (e.g. LOGIN)"
              value={actionFilter}
              onChange={(e) => setActionFilter(e.target.value)}
            />
            <button onClick={() => { setPage(0); void loadLogs(0); }} className="btn-secondary">Filter</button>
          </div>
        </div>

        <div className="card overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-slate-200 bg-slate-50 font-semibold uppercase text-slate-500">
              <tr>
                <th className="px-4 py-3">Timestamp</th>
                <th className="px-4 py-3">Actor</th>
                <th className="px-4 py-3">Action</th>
                <th className="px-4 py-3">Entity</th>
                <th className="px-4 py-3">IP</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {logs.map((l) => (
                <tr key={l.id}>
                  <td className="px-4 py-2.5 text-slate-500">{formatDateTime(l.createdAt)}</td>
                  <td className="px-4 py-2.5 font-medium text-slate-800">{l.actorEmail || 'System'}</td>
                  <td className="px-4 py-2.5 font-mono text-brand-700">{l.action}</td>
                  <td className="px-4 py-2.5 text-slate-600">{l.entityType} {l.entityId ? `#${l.entityId}` : ''}</td>
                  <td className="px-4 py-2.5 text-slate-500">{l.ipAddress || '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="px-4 pb-4">
            <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
          </div>
        </div>
      </div>

      {settings.length > 0 && (
        <div className="card p-6 space-y-4">
          <h2 className="text-lg font-bold text-slate-900">Platform Settings</h2>
          <div className="space-y-3">
            {settings.map((s) => (
              <SettingRow key={s.key} item={s} onSave={saveSetting} />
            ))}
          </div>
        </div>
      )}
    </div>
  );
};

const SettingRow: React.FC<{ item: PlatformSettingItem; onSave: (k: string, v: string) => void }> = ({ item, onSave }) => {
  const [val, setVal] = useState(item.value);
  return (
    <div className="flex flex-wrap items-center justify-between gap-4 border-b border-slate-100 pb-3 text-sm">
      <div>
        <div className="font-mono text-xs font-semibold text-slate-900">{item.key}</div>
        <div className="text-xs text-slate-500">{item.description}</div>
      </div>
      <div className="flex items-center gap-2">
        <input className="input-field w-40" value={val} onChange={(e) => setVal(e.target.value)} />
        <button onClick={() => onSave(item.key, val)} className="btn-secondary text-xs">Save</button>
      </div>
    </div>
  );
};
