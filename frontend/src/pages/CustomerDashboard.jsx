import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  AlertTriangle,
  ArrowRight,
  Bell,
  Car,
  CheckCircle2,
  CreditCard,
  MapPin,
  Navigation,
} from 'lucide-react';
import { customerApi, paymentApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { LocationAutocomplete } from '../components/LocationAutocomplete';
import { StatusBadge, formatCurrency, formatDate } from '../components/StatusBadge';

export function CustomerDashboard() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [pickup, setPickup] = useState(user?.currentLoc || '');
  const [destination, setDestination] = useState('');
  const [activeBooking, setActiveBooking] = useState(null);
  const [bookings, setBookings] = useState([]);
  const [payments, setPayments] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let mounted = true;
    async function load() {
      setLoading(true);
      const [histRes, payRes] = await Promise.allSettled([
        customerApi.getBookings(),
        paymentApi.getMyPayments(),
      ]);
      if (!mounted) return;
      const list = histRes.status === 'fulfilled' ? histRes.value?.data || [] : [];
      setBookings(list);
      const active =
        list.find((b) =>
          ['BOOKED', 'PENDING', 'ACCEPTED', 'IN_PROGRESS'].includes(
            String(b.bookingStatus || '').toUpperCase()
          )
        ) || null;
      setActiveBooking(active);
      if (payRes.status === 'fulfilled') setPayments(payRes.value?.data || []);
      setLoading(false);
    }
    load();
    return () => {
      mounted = false;
    };
  }, []);

  const handleQuickBook = (e) => {
    e.preventDefault();
    const params = new URLSearchParams();
    if (pickup.trim()) params.set('source', pickup.trim());
    if (destination.trim()) params.set('destination', destination.trim());
    navigate(`/book?${params.toString()}`);
  };

  const completedCount = bookings.filter((b) => String(b.bookingStatus).toUpperCase() === 'COMPLETED').length;
  const totalSpent = payments.reduce((sum, p) => sum + (Number(p.amount) || 0), 0);

  const notifications = [];
  if (activeBooking) {
    notifications.push({
      title: `Active ride #${activeBooking.id} — ${activeBooking.bookingStatus.replace(/_/g, ' ')}`,
      detail: `${activeBooking.sourceLoc} to ${activeBooking.destinationLoc}`,
      to: `/rides/${activeBooking.id}`,
    });
  }
  if ((user?.penaltyCount || 0) > 0) {
    notifications.push({
      title: `Cancellation counter: ${user.penaltyCount}`,
      detail: `Your next completed ride will settle applicable cancellation fees.`,
    });
  }
  if (bookings[0] && String(bookings[0].bookingStatus).toUpperCase() === 'COMPLETED') {
    notifications.push({
      title: `Trip #${bookings[0].id} completed`,
      detail: `${formatCurrency(bookings[0].fare)} · ${bookings[0].destinationLoc}`,
      to: `/rides/${bookings[0].id}`,
    });
  }

  return (
    <div className="container page-shell">
      <div className="page-header">
        <div>
          <h1>Welcome back, {user?.name?.split(' ')[0] || 'Rider'}</h1>
          <p>
            {user?.currentLoc ? `Default city: ${user.currentLoc}` : 'Plan your next trip or track an ongoing ride.'}
          </p>
        </div>
        <Link to="/book" className="btn btn-primary">
          Book a ride
          <ArrowRight size={16} />
        </Link>
      </div>

      {activeBooking && (
        <div className="active-ride-banner">
          <div>
            <div className="row-gap" style={{ marginBottom: 6 }}>
              <StatusBadge status={activeBooking.bookingStatus} />
              <span className="mono text-sm">Ride #{activeBooking.id}</span>
            </div>
            <strong style={{ fontSize: '1.08rem', display: 'block' }}>
              {activeBooking.sourceLoc} → {activeBooking.destinationLoc}
            </strong>
            <span className="text-sm text-muted">
              {activeBooking.vehicleName} ({activeBooking.vehicleNo}) · Driver: {activeBooking.driverName || 'Assigned'} · {formatCurrency(activeBooking.fare)}
            </span>
          </div>
          <Link to={`/rides/${activeBooking.id}`} className="btn btn-primary">
            View ride status
            <ArrowRight size={16} />
          </Link>
        </div>
      )}

      {(user?.penaltyCount || 0) > 0 && (
        <div className="alert alert-warning" style={{ marginBottom: 22 }}>
          <AlertTriangle size={18} style={{ flexShrink: 0, marginTop: 2 }} />
          <span>
            You have <strong>{user.penaltyCount}</strong> recent cancellation(s) on file. Subsequent cancellations apply progressive fees (10% / 20%).
          </span>
        </div>
      )}

      <div className="kpi-grid">
        <div className="kpi-card">
          <div className="kpi-label"><span>Total rides</span><Car size={16} /></div>
          <div className="kpi-value">{loading ? '—' : bookings.length}</div>
          <div className="kpi-meta">{completedCount} completed trips</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label"><span>Total spend</span><CreditCard size={16} /></div>
          <div className="kpi-value">{loading ? '—' : formatCurrency(totalSpent)}</div>
          <div className="kpi-meta">Across {payments.length} settled payment(s)</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label"><span>Active status</span><Navigation size={16} /></div>
          <div className="kpi-value" style={{ fontSize: '1.25rem', paddingTop: 4 }}>
            {loading ? '—' : activeBooking ? activeBooking.bookingStatus.replace(/_/g, ' ') : 'No active ride'}
          </div>
          <div className="kpi-meta">{activeBooking ? `ETA ~${activeBooking.estimatedTime} mins` : 'Ready to book'}</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label"><span>Home city</span><MapPin size={16} /></div>
          <div className="kpi-value" style={{ fontSize: '1.25rem', paddingTop: 4 }}>{user?.currentLoc || '—'}</div>
          <div className="kpi-meta"><Link to="/profile" style={{ color: 'var(--accent)' }}>Edit profile</Link></div>
        </div>
      </div>

      <div className="dashboard-grid">
        <div className="stack-lg">
          <form className="card" onSubmit={handleQuickBook}>
            <h2 style={{ fontSize: '1.25rem', marginBottom: 6 }}>Quick ride booking</h2>
            <p className="text-sm text-muted" style={{ marginBottom: 18 }}>
              Compare available vehicles and upfront fares for your route.
            </p>
            <div className="form-grid-2" style={{ marginBottom: 14 }}>
              <LocationAutocomplete
                id="dash-pickup"
                label="Pickup"
                value={pickup}
                onChange={setPickup}
                placeholder="Indiranagar, Bengaluru"
                variant="pickup"
                required
              />
              <LocationAutocomplete
                id="dash-dest"
                label="Destination"
                value={destination}
                onChange={setDestination}
                placeholder="MG Road, Bengaluru"
                variant="dest"
                required
              />
            </div>
            <button type="submit" className="btn btn-primary" id="dash-search-btn">
              Find rides
              <ArrowRight size={16} />
            </button>
          </form>

          <section className="card">
            <div className="row-between" style={{ marginBottom: 16 }}>
              <h2 style={{ fontSize: '1.2rem' }}>Recent rides</h2>
              <Link to="/history" className="text-sm" style={{ color: 'var(--accent)', fontWeight: 600 }}>
                View all
              </Link>
            </div>
            {loading ? (
              <div className="stack-sm">
                <div className="skeleton" style={{ height: 48 }} />
                <div className="skeleton" style={{ height: 48 }} />
              </div>
            ) : bookings.length === 0 ? (
              <div className="empty-state" style={{ padding: '24px 12px' }}>
                <p>No trips yet. Book your first electric ride to see history here.</p>
                <Link to="/book" className="btn btn-secondary btn-sm">Book now</Link>
              </div>
            ) : (
              <div className="stack-sm">
                {bookings.slice(0, 4).map((b) => (
                  <Link
                    key={b.id}
                    to={`/rides/${b.id}`}
                    className="row-between"
                    style={{
                      padding: '12px 14px',
                      borderRadius: 'var(--radius-md)',
                      border: '1px solid var(--border)',
                      background: 'var(--bg-elevated)',
                    }}
                  >
                    <div>
                      <strong style={{ fontSize: '0.92rem', display: 'block' }}>
                        {b.sourceLoc} → {b.destinationLoc}
                      </strong>
                      <span className="text-xs text-muted">
                        #{b.id} · {formatDate(b.bookingDate)} · {b.vehicleName || 'Flash Ride'}
                      </span>
                    </div>
                    <div className="row-gap">
                      <span className="mono" style={{ fontWeight: 600 }}>{formatCurrency(b.fare)}</span>
                      <StatusBadge status={b.bookingStatus} />
                    </div>
                  </Link>
                ))}
              </div>
            )}
          </section>
        </div>

        <aside className="stack-lg">
          <section className="card">
            <div className="row-gap" style={{ marginBottom: 14 }}>
              <Bell size={18} color="var(--accent)" />
              <h2 style={{ fontSize: '1.15rem' }}>Notifications</h2>
            </div>
            {notifications.length === 0 ? (
              <p className="text-sm text-muted">You’re all caught up. Updates for bookings and receipts will appear here.</p>
            ) : (
              <div className="stack-sm">
                {notifications.map((n, i) => (
                  <div
                    key={i}
                    style={{
                      padding: 12,
                      borderRadius: 'var(--radius-md)',
                      background: 'var(--bg-elevated)',
                      border: '1px solid var(--border)',
                    }}
                  >
                    <div className="row-gap" style={{ gap: 6, marginBottom: 2 }}>
                      <CheckCircle2 size={14} color="var(--accent)" />
                      <strong style={{ fontSize: '0.88rem' }}>{n.title}</strong>
                    </div>
                    <p className="text-xs text-muted">{n.detail}</p>
                    {n.to && (
                      <Link to={n.to} className="text-xs" style={{ color: 'var(--accent)', fontWeight: 600, display: 'inline-block', marginTop: 6 }}>
                        Open trip →
                      </Link>
                    )}
                  </div>
                ))}
              </div>
            )}
          </section>

          <section className="card">
            <h2 style={{ fontSize: '1.15rem', marginBottom: 12 }}>Account summary</h2>
            <div className="detail-row"><span>Full name</span><strong>{user?.name}</strong></div>
            <div className="detail-row"><span>Mobile</span><span className="mono">{user?.mobileNo}</span></div>
            <div className="detail-row"><span>Email</span><span>{user?.email || '—'}</span></div>
            <div className="detail-row"><span>City</span><span>{user?.currentLoc || '—'}</span></div>
            <Link to="/profile" className="btn btn-secondary btn-block btn-sm" style={{ marginTop: 14 }}>
              Manage profile &amp; security
            </Link>
          </section>
        </aside>
      </div>
    </div>
  );
}
