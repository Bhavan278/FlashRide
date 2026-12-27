const STATUS_META = {
  BOOKED: { label: 'Booked', cls: 'badge-info' },
  PENDING: { label: 'Pending', cls: 'badge-warning' },
  ACCEPTED: { label: 'Driver Accepted', cls: 'badge-info' },
  IN_PROGRESS: { label: 'In Progress', cls: 'badge-warning' },
  COMPLETED: { label: 'Completed', cls: 'badge-success' },
  CANCELLED_BY_CUSTOMER: { label: 'Cancelled by Rider', cls: 'badge-danger' },
  CANCELLED_BY_DRIVER: { label: 'Cancelled by Driver', cls: 'badge-danger' },
  CANCELLED: { label: 'Cancelled', cls: 'badge-danger' },
  AVAILABLE: { label: 'Available', cls: 'badge-success' },
  OFFLINE: { label: 'Offline', cls: 'badge-neutral' },
  BLOCKED: { label: 'Blocked', cls: 'badge-danger' },
  PAID: { label: 'Paid', cls: 'badge-success' },
  NOT_PAID: { label: 'Unpaid', cls: 'badge-warning' },
};

export function StatusBadge({ status }) {
  const key = String(status || 'UNKNOWN').trim().toUpperCase();
  const normalized =
    key === 'CANCELLEDBYCUSTOMER'
      ? 'CANCELLED_BY_CUSTOMER'
      : key === 'CANCELLEDBYDRIVER'
        ? 'CANCELLED_BY_DRIVER'
        : key;
  const meta = STATUS_META[normalized] || {
    label: String(status || 'Unknown').replace(/_/g, ' '),
    cls: 'badge-neutral',
  };
  return <span className={`badge ${meta.cls}`}>{meta.label}</span>;
}

export function formatCurrency(amount) {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0,
  }).format(Number(amount) || 0);
}

export function formatDate(dateVal) {
  if (!dateVal) return '—';
  const d = new Date(dateVal);
  if (Number.isNaN(d.getTime())) return String(dateVal);
  return d.toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
}

export function getVehicleImage(type) {
  const t = String(type || 'SEDAN').toUpperCase();
  if (t.includes('BIKE') || t.includes('MOTO')) return '/images/fleet-bike.jpg';
  if (t.includes('MINI') || t.includes('HATCH') || t.includes('AUTO')) return '/images/fleet-mini.jpg';
  if (t.includes('SUV') || t.includes('XL')) return '/images/fleet-suv.jpg';
  return '/images/fleet-sedan.jpg';
}
