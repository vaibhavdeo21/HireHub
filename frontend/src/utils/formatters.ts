export function formatEnum(val?: string | null): string {
  if (!val) return '—';
  return val
    .toLowerCase()
    .split('_')
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
    .join(' ');
}

export function formatSalary(min?: number, max?: number, currency = 'USD'): string {
  if (min == null && max == null) return 'Competitive';
  const fmt = new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency,
    maximumFractionDigits: 0,
  });
  if (min != null && max != null) return `${fmt.format(min)} – ${fmt.format(max)}`;
  if (min != null) return `From ${fmt.format(min)}`;
  return `Up to ${fmt.format(max!)}`;
}

export function formatDate(iso?: string | null): string {
  if (!iso) return '—';
  return new Date(iso).toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
}

export function formatDateTime(iso?: string | null): string {
  if (!iso) return '—';
  return new Date(iso).toLocaleString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function formatBytes(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
}

export function statusBadgeClass(status: string): string {
  switch (status) {
    case 'OPEN':
    case 'ACTIVE':
    case 'VERIFIED':
    case 'SELECTED':
    case 'COMPLETED':
      return 'bg-emerald-50 text-emerald-700 border-emerald-200';
    case 'SHORTLISTED':
    case 'INTERVIEW_SCHEDULED':
    case 'SCHEDULED':
    case 'RESCHEDULED':
      return 'bg-blue-50 text-blue-700 border-blue-200';
    case 'APPLIED':
    case 'UNDER_REVIEW':
    case 'PENDING':
    case 'PAUSED':
      return 'bg-amber-50 text-amber-700 border-amber-200';
    case 'REJECTED':
    case 'SUSPENDED':
    case 'REMOVED':
    case 'CANCELLED':
    case 'RESOLVED_REMOVED':
      return 'bg-rose-50 text-rose-700 border-rose-200';
    default:
      return 'bg-slate-100 text-slate-700 border-slate-200';
  }
}
