import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import QRCode from 'qrcode';
import {
  AlertTriangle,
  Banknote,
  Car,
  CheckCircle2,
  MapPin,
  QrCode,
  RefreshCw,
  Wallet,
} from 'lucide-react';
import { driverApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { StatusBadge, formatCurrency, formatDate } from '../components/StatusBadge';

export function DriverDashboard() {
  const { user, refreshUser } = useAuth();
  const { showToast } = useToast();

  const [profileData, setProfileData] = useState(null);
  const [bookings, setBookings] = useState([]);
  const [earnings, setEarnings] = useState(null);
  const [loading, setLoading] = useState(true);
  const [actionId, setActionId] = useState(null);
  const [upiModal, setUpiModal] = useState(null); // { fare, upiId, upiUri, qrDataUrl }
  const [cityInput, setCityInput] = useState('');

  const loadAll = useCallback(async () => {
    setLoading(true);
    const [pRes, bRes, eRes] = await Promise.allSettled([
      driverApi.getProfile(),
      driverApi.getBookings(),
      driverApi.getEarnings(),
    ]);
    if (pRes.status === 'fulfilled') {
      setProfileData(pRes.value?.data || null);
      setCityInput(pRes.value?.data?.vehicle?.currentCity || '');
    }
    if (bRes.status === 'fulfilled') setBookings(bRes.value?.data || []);
    if (eRes.status === 'fulfilled') setEarnings(eRes.value?.data || null);
    setLoading(false);
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const driver = profileData?.driver;
  const vehicle = profileData?.vehicle;
  const currentStatus = String(driver?.status || earnings?.driverStatus || 'AVAILABLE').toUpperCase();
  const isBlocked = currentStatus === 'BLOCKED';

  const handleToggleStatus = async (nextStatus) => {
    try {
      await driverApi.updateStatus(nextStatus);
      showToast(`You are now ${nextStatus}`, 'success');
      await loadAll();
      refreshUser();
    } catch (err) {
      showToast(err.message || 'Status update failed', 'error');
    }
  };

  const handleUpdateCity = async (e) => {
    e.preventDefault();
    if (!cityInput.trim() || !driver) return;
    try {
      await driverApi.updateProfile({
        name: driver.name,
        age: driver.age,
        gender: driver.gender,
        mailid: driver.mailid,
        upiid: driver.upiid,
        currentCity: cityInput.trim(),
        pricePerKM: vehicle?.pricePerKM || null,
      });
      showToast(`Vehicle city updated to ${cityInput.trim()}`, 'success');
      await loadAll();
    } catch (err) {
      showToast(err.message || 'Failed to update city', 'error');
    }
  };

  const runAction = async (bookingId, fn, label) => {
    setActionId(bookingId);
    try {
      const res = await fn();
      showToast(res?.message || label, 'success');
      if (res?.data?.upiDetails?.upiUri) {
        const upi = res.data.upiDetails;
        let qrDataUrl = null;
        try {
          qrDataUrl = await QRCode.toDataURL(upi.upiUri, { width: 220, margin: 1 });
        } catch {
          qrDataUrl = null;
        }
        setUpiModal({
          fare: upi.fare,
          upiId: upi.upiId,
          upiUri: upi.upiUri,
          qrDataUrl,
        });
      }
      await loadAll();
    } catch (err) {
      showToast(err.message || 'Action failed', 'error');
    } finally {
      setActionId(null);
    }
  };

  const activeRides = bookings.filter((b) =>
    ['BOOKED', 'PENDING', 'ACCEPTED', 'IN_PROGRESS'].includes(String(b.bookingStatus).toUpperCase())
  );
  const pastRides = bookings.filter(
    (b) => !['BOOKED', 'PENDING', 'ACCEPTED', 'IN_PROGRESS'].includes(String(b.bookingStatus).toUpperCase())
  );

  return (
    <div className="container page-shell">
      <div className="page-header">
        <div>
          <h1>Driver console</h1>
          <p>
            Welcome, {driver?.name || user?.name}
            {vehicle ? ` · ${vehicle.name} (${vehicle.vehicleNo})` : ''}
          </p>
        </div>

        <div className="row-gap">
          <StatusBadge status={currentStatus} />
          {!isBlocked && (
            <button
              type="button"
              className={`btn ${currentStatus === 'AVAILABLE' ? 'btn-secondary' : 'btn-primary'} btn-sm`}
              onClick={() => handleToggleStatus(currentStatus === 'AVAILABLE' ? 'OFFLINE' : 'AVAILABLE')}
            >
              {currentStatus === 'AVAILABLE' ? 'Go offline' : 'Go available'}
            </button>
          )}
          <button type="button" className="btn btn-icon" onClick={loadAll} aria-label="Refresh driver console">
            <RefreshCw size={16} />
          </button>
        </div>
      </div>

      {isBlocked && (
        <div className="alert alert-danger" style={{ marginBottom: 22 }}>
          <AlertTriangle size={18} />
          <span>Your driver account is currently <strong>BLOCKED</strong> due to reaching 4 cancellations in a day. Contact an administrator to review and reinstate your account.</span>
        </div>
      )}

      <div className="kpi-grid">
        <div className="kpi-card">
          <div className="kpi-label"><span>Total earnings</span><Wallet size={16} /></div>
          <div className="kpi-value">{loading ? '—' : formatCurrency(earnings?.totalEarnings)}</div>
          <div className="kpi-meta">{earnings?.completedRides || 0} completed trips</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label"><span>UPI collections</span><QrCode size={16} /></div>
          <div className="kpi-value">{loading ? '—' : formatCurrency(earnings?.upiEarnings)}</div>
          <div className="kpi-meta">UPI ID: {driver?.upiid || '—'}</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label"><span>Cash collections</span><Banknote size={16} /></div>
          <div className="kpi-value">{loading ? '—' : formatCurrency(earnings?.cashEarnings)}</div>
          <div className="kpi-meta">Direct handoff trips</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label"><span>Active requests</span><Car size={16} /></div>
          <div className="kpi-value">{loading ? '—' : activeRides.length}</div>
          <div className="kpi-meta">{earnings?.cancelledRides || 0} cancelled historically</div>
        </div>
      </div>

      <div className="dashboard-grid" style={{ marginBottom: 28 }}>
        <section className="card">
          <div className="row-between" style={{ marginBottom: 16 }}>
            <h2 style={{ fontSize: '1.2rem' }}>Incoming &amp; active rides</h2>
            <span className="text-xs text-muted">{activeRides.length} open</span>
          </div>
          {loading ? (
            <div className="skeleton" style={{ height: 110 }} />
          ) : activeRides.length === 0 ? (
            <div className="empty-state" style={{ padding: '28px 12px' }}>
              <p>No active ride requests right now. Stay Available to receive new bookings in {vehicle?.currentCity || 'your city'}.</p>
            </div>
          ) : (
            <div className="stack-md">
              {activeRides.map((b) => {
                const st = String(b.bookingStatus).toUpperCase();
                const busy = actionId === b.id;
                return (
                  <article
                    key={b.id}
                    style={{
                      border: '1px solid var(--border-strong)',
                      borderRadius: 'var(--radius-md)',
                      padding: 18,
                      background: 'var(--bg-elevated)',
                    }}
                  >
                    <div className="row-between" style={{ marginBottom: 10 }}>
                      <div className="row-gap">
                        <span className="mono" style={{ fontWeight: 700 }}>#{b.id}</span>
                        <StatusBadge status={st} />
                      </div>
                      <strong className="mono" style={{ fontSize: '1.12rem' }}>{formatCurrency(b.fare)}</strong>
                    </div>
                    <strong style={{ display: 'block', marginBottom: 4 }}>
                      {b.sourceLoc} → {b.destinationLoc}
                    </strong>
                    <p className="text-sm text-muted" style={{ marginBottom: 14 }}>
                      Rider: {b.customerName} ({b.customerMobile}) · {b.distanceTravelled} km · ~{b.estimatedTime} mins
                    </p>
                    <div className="row-gap">
                      {(st === 'BOOKED' || st === 'PENDING') && (
                        <button
                          type="button"
                          className="btn btn-primary btn-sm"
                          disabled={busy}
                          onClick={() => runAction(b.id, () => driverApi.acceptRide(b.id), 'Ride accepted')}
                        >
                          <CheckCircle2 size={14} /> Accept ride
                        </button>
                      )}
                      {(st === 'ACCEPTED' || st === 'BOOKED') && (
                        <button
                          type="button"
                          className="btn btn-accent btn-sm"
                          disabled={busy}
                          onClick={() => runAction(b.id, () => driverApi.startRide(b.id), 'Ride started')}
                        >
                          Start trip
                        </button>
                      )}
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        disabled={busy}
                        onClick={() => runAction(b.id, () => driverApi.completeRide(b.id, 'CASH'), 'Completed with Cash')}
                      >
                        <Banknote size={14} /> Complete (Cash)
                      </button>
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        disabled={busy}
                        onClick={() => runAction(b.id, () => driverApi.completeRide(b.id, 'UPI'), 'Completed with UPI')}
                      >
                        <QrCode size={14} /> Complete (UPI)
                      </button>
                      <button
                        type="button"
                        className="btn btn-danger-outline btn-sm"
                        disabled={busy}
                        onClick={() => runAction(b.id, () => driverApi.cancelBooking(b.id), 'Ride cancelled')}
                      >
                        Reject / Cancel
                      </button>
                      <Link to={`/rides/${b.id}`} className="btn btn-ghost btn-sm">Map</Link>
                    </div>
                  </article>
                );
              })}
            </div>
          )}
        </section>

        <aside className="stack-lg">
          <section className="card">
            <h2 style={{ fontSize: '1.15rem', marginBottom: 12 }}>Vehicle &amp; dispatch city</h2>
            {vehicle ? (
              <>
                <div className="detail-row"><span>Vehicle</span><strong>{vehicle.name}</strong></div>
                <div className="detail-row"><span>Model</span><span>{vehicle.model}</span></div>
                <div className="detail-row"><span>Plate</span><span className="mono">{vehicle.vehicleNo}</span></div>
                <div className="detail-row"><span>Rate</span><span className="mono">{formatCurrency(vehicle.pricePerKM)}/km</span></div>
                <div className="detail-row"><span>Status</span><StatusBadge status={vehicle.availableStatus} /></div>
                <form onSubmit={handleUpdateCity} className="stack-sm" style={{ marginTop: 14 }}>
                  <label htmlFor="drv-city-update" className="field-label">Update operating city</label>
                  <div className="row-gap" style={{ flexWrap: 'nowrap' }}>
                    <input
                      id="drv-city-update"
                      className="input"
                      value={cityInput}
                      onChange={(e) => setCityInput(e.target.value)}
                      placeholder="Bengaluru"
                    />
                    <button type="submit" className="btn btn-secondary btn-sm">
                      <MapPin size={14} /> Save
                    </button>
                  </div>
                </form>
              </>
            ) : (
              <p className="text-sm text-muted">No vehicle linked to this profile.</p>
            )}
          </section>
        </aside>
      </div>

      <section>
        <h2 style={{ fontSize: '1.25rem', marginBottom: 14 }}>Completed &amp; past rides</h2>
        {pastRides.length === 0 ? (
          <div className="card empty-state"><p>No past rides recorded yet.</p></div>
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Ride</th>
                  <th>Rider</th>
                  <th>Route</th>
                  <th>Date</th>
                  <th>Fare</th>
                  <th>Payment</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {pastRides.map((b) => (
                  <tr key={b.id}>
                    <td className="mono">#{b.id}</td>
                    <td>{b.customerName}</td>
                    <td>{b.sourceLoc} → {b.destinationLoc}</td>
                    <td>{formatDate(b.bookingDate)}</td>
                    <td className="mono" style={{ fontWeight: 600 }}>{formatCurrency(b.fare + (b.penaltyAmount || 0))}</td>
                    <td>{b.paymentType || '—'}</td>
                    <td><StatusBadge status={b.bookingStatus} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {upiModal && (
        <div className="modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="upi-qr-title">
          <div className="modal-panel" style={{ textAlign: 'center' }}>
            <h3 id="upi-qr-title">UPI Payment QR</h3>
            <p className="text-sm text-muted">
              Scan to settle <strong className="mono">{formatCurrency(upiModal.fare)}</strong> directly to{' '}
              <span className="mono">{upiModal.upiId}</span>
            </p>
            {upiModal.qrDataUrl && (
              <div className="qr-box">
                <img src={upiModal.qrDataUrl} alt="UPI Payment QR Code" width={200} height={200} />
              </div>
            )}
            <div className="text-xs mono text-muted" style={{ wordBreak: 'break-all', marginTop: 8 }}>
              {upiModal.upiUri}
            </div>
            <div className="modal-actions" style={{ justifyContent: 'center' }}>
              <button type="button" className="btn btn-primary" onClick={() => setUpiModal(null)}>
                Done
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
