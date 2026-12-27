import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Search } from 'lucide-react';
import { customerApi } from '../api/client';
import { StatusBadge, formatCurrency, formatDate } from '../components/StatusBadge';

const FILTERS = ['ALL', 'BOOKED', 'ACCEPTED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'];

export function RideHistoryPage() {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [query, setQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');

  useEffect(() => {
    let active = true;
    customerApi
      .getBookings()
      .then((res) => {
        if (active) setBookings(res?.data || []);
      })
      .catch((err) => {
        if (active) setError(err.message || 'Unable to fetch booking history.');
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return bookings.filter((b) => {
      const st = String(b.bookingStatus || '').toUpperCase();
      const matchesStatus =
        statusFilter === 'ALL' ||
        (statusFilter === 'CANCELLED' ? st.startsWith('CANCELLED') : st === statusFilter);
      const matchesQuery =
        !q ||
        String(b.id).includes(q) ||
        String(b.sourceLoc || '').toLowerCase().includes(q) ||
        String(b.destinationLoc || '').toLowerCase().includes(q) ||
        String(b.vehicleName || '').toLowerCase().includes(q) ||
        String(b.driverName || '').toLowerCase().includes(q);
      return matchesStatus && matchesQuery;
    });
  }, [bookings, query, statusFilter]);

  return (
    <div className="container page-shell">
      <div className="page-header">
        <div>
          <h1>Ride history</h1>
          <p>Review every booking, driver assignment, fare, and payment receipt.</p>
        </div>
        <Link to="/book" className="btn btn-primary">
          Book a ride
          <ArrowRight size={16} />
        </Link>
      </div>

      <div className="card stack-md" style={{ marginBottom: 22 }}>
        <div className="row-between">
          <div className="input-with-icon" style={{ flex: '1 1 280px', maxWidth: 420 }}>
            <span className="input-icon-left"><Search size={16} /></span>
            <input
              type="search"
              className="input"
              placeholder="Search by route, driver, vehicle, or #ID..."
              value={query}
              onChange={(e) => setQuery(e.target.value)}
            />
          </div>
          <span className="text-sm text-muted tabular">
            {filtered.length} of {bookings.length} trip(s)
          </span>
        </div>
        <div className="chip-row">
          {FILTERS.map((f) => (
            <button
              key={f}
              type="button"
              className={`chip${statusFilter === f ? ' active' : ''}`}
              onClick={() => setStatusFilter(f)}
            >
              {f.replace('_', ' ')}
            </button>
          ))}
        </div>
      </div>

      {error && <div className="alert alert-danger" style={{ marginBottom: 18 }}>{error}</div>}

      {loading ? (
        <div className="card stack-sm">
          <div className="skeleton" style={{ height: 42 }} />
          <div className="skeleton" style={{ height: 42 }} />
          <div className="skeleton" style={{ height: 42 }} />
        </div>
      ) : filtered.length === 0 ? (
        <div className="card empty-state">
          <h3>No matching rides</h3>
          <p>{bookings.length === 0 ? 'You have not booked any rides yet.' : 'Try clearing your search or status filter.'}</p>
          {bookings.length === 0 && (
            <Link to="/book" className="btn btn-primary">Book your first ride</Link>
          )}
        </div>
      ) : (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Trip</th>
                <th>Route</th>
                <th>Vehicle &amp; driver</th>
                <th>Date</th>
                <th>Fare</th>
                <th>Status</th>
                <th>Payment</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {filtered.map((b) => (
                <tr key={b.id}>
                  <td className="mono" style={{ fontWeight: 600 }}>#{b.id}</td>
                  <td>
                    <strong style={{ display: 'block', color: 'var(--ink)' }}>{b.sourceLoc}</strong>
                    <span className="text-xs text-muted">→ {b.destinationLoc}</span>
                  </td>
                  <td>
                    <div>{b.vehicleName || '—'}</div>
                    <span className="text-xs text-muted">{b.driverName || '—'} · {b.distanceTravelled} km</span>
                  </td>
                  <td>{formatDate(b.bookingDate)}</td>
                  <td className="mono" style={{ fontWeight: 600 }}>{formatCurrency(b.fare)}</td>
                  <td><StatusBadge status={b.bookingStatus} /></td>
                  <td><StatusBadge status={b.paymentStatus} /></td>
                  <td style={{ textAlign: 'right' }}>
                    <Link to={`/rides/${b.id}`} className="btn btn-secondary btn-sm">
                      Details
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
