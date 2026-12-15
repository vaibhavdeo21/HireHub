import React, { useEffect, useState } from 'react';
import { Bell, CheckCheck } from 'lucide-react';
import { sharedApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { NotificationItem } from '../../types/api';
import { EmptyState, LoadingSpinner, Pagination } from '../../components/ui/UiPrimitives';
import { formatDateTime } from '../../utils/formatters';

export const NotificationsPage: React.FC = () => {
  const { showToast } = useToast();
  const [items, setItems] = useState<NotificationItem[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);

  const load = async (targetPage = page) => {
    setLoading(true);
    try {
      const res = await sharedApi.notifications(targetPage);
      setItems(res.content);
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

  if (loading) return <LoadingSpinner label="Loading notifications..." />;

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Notifications</h1>
          <p className="text-sm text-slate-500">Stay up to date on applications, interviews, and deadlines.</p>
        </div>
        {items.some((n) => !n.read) && (
          <button
            onClick={async () => {
              await sharedApi.markAllNotificationsRead();
              showToast('All notifications marked as read.', 'success');
              void load(page);
            }}
            className="btn-secondary text-xs"
          >
            <CheckCheck className="h-4 w-4" /> Mark All Read
          </button>
        )}
      </div>

      {items.length === 0 ? (
        <EmptyState title="You're all caught up" description="No notifications yet." />
      ) : (
        <div className="space-y-3">
          {items.map((n) => (
            <div
              key={n.id}
              className={`card p-4 flex items-start justify-between gap-4 ${
                n.read ? 'bg-white' : 'border-brand-200 bg-brand-50/40'
              }`}
            >
              <div className="flex items-start gap-3">
                <Bell className={`h-4 w-4 mt-1 ${n.read ? 'text-slate-400' : 'text-brand-600'}`} />
                <div>
                  <h3 className="text-sm font-semibold text-slate-900">{n.title}</h3>
                  <p className="mt-0.5 text-sm text-slate-600">{n.message}</p>
                  <p className="mt-1 text-xs text-slate-400">{formatDateTime(n.createdAt)}</p>
                </div>
              </div>
              {!n.read && (
                <button
                  onClick={async () => {
                    await sharedApi.markNotificationRead(n.id);
                    void load(page);
                  }}
                  className="btn-secondary text-xs shrink-0"
                >
                  Mark read
                </button>
              )}
            </div>
          ))}
          <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        </div>
      )}
    </div>
  );
};
