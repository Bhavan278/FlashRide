import { useCallback, useEffect, useRef, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import {
  AlertCircle,
  ArrowLeft,
  Car,
  CreditCard,
  Phone,
  RefreshCw,
  User,
} from 'lucide-react';
import { bookingApi, customerApi, driverApi, paymentApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { RideMap } from '../components/RideMap';
import { StatusBadge, formatCurrency, formatDate, getVehicleImage } from '../components/StatusBadge';

const STEPS = ['BOOKED', 'ACCEPTED', 'IN_PROGRESS', 'COMPLETED'];

export function RideTrackingPage() {
  const { id } = useParams();
  const { role, user, refreshUser } = useAuth();
  const { showToast } = useToast();

  const [booking, setBooking] = useState(null);
  const [receipt, setReceipt] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [cancelOpen, setCancelOpen] = useState(false);
  const [acting, setActing] = useState(false);

  const loadBooking = useCallback(async () => {
    setError('');
    try {
      const res = await bookingApi.getById(id);
      const b = res?.data;
      setBooking(b);
      if (b && String(b.paymentStatus).toUpperCase() === 'PAID') {
        try {
          const pRes = await paymentApi.getByBooking(id);
          setReceipt(pRes?.data || null);
        } catch {
          setReceipt(null);
        }
      }
    } catch (err) {
      setError(err.message || 'Unable to load booking details.');
    } finally {
      setLoading(false);
    }
  }, [id]);

  const statusRef = useRef('');

  useEffect(() => {
    statusRef.current = String(booking?.bookingStatus || '').toUpperCase();
  }, [booking]);

  useEffect(() => {
    loadBooking();
    const interval = window.setInterval(() => {
      if (['BOOKED', 'PENDING', 'ACCEPTED', 'IN_PROGRESS'].includes(statusRef.current)) {
        loadBooking();
      }
    }, 15000);
    return () => window.clearInterval(interval);
  }, [loadBooking]);

  const handleCancel = async () => {
    setActing(true);
    try {
      if (role === 'DRIVER') {
        const res = await driverApi.cancelBooking(booking.id);
        showToast(res?.message || 'Booking cancelled', 'info');
      } else {
        const res = await customerApi.cancelBooking(booking.id);
        showToast(res?.message || 'Booking cancelled', 'info');
      }
      setCancelOpen(false);
      await loadBooking();
      refreshUser();
    } catch (err) {
      showToast(err.message || 'Cancellation failed', 'error');
    } finally {
      setActing(false);
    }
  };

  if (loading) {
    return (
      <div className="container page-shell">
        <div className="card" style={{ display: 'flex', gap: 12, alignItems: 'center' }}>
          <span className="spinner" />
          <span className="text-muted">Loading ride details...</span>
        </div>
      </div>
    );
  }

  if (error || !booking) {
    return (
      <div className="container page-shell">
        <div className="alert alert-danger" style={{ marginBottom: 16 }}>
          <AlertCircle size={18} />
          <span>{error || 'Booking not found.'}</span>
        </div>
        <Link to={role === 'DRIVER' ? '/driver' : role === 'ADMIN' ? '/admin' : '/history'} className="btn btn-secondary">
          <ArrowLeft size={16} /> Back
        </Link>
      </div>
    );
  }

  const status = String(booking.bookingStatus || '').toUpperCase();
  const isActive = ['BOOKED', 'PENDING', 'ACCEPTED', 'IN_PROGRESS'].includes(status);
  const isCancelled = status.startsWith('CANCELLED');
  const currentStepIdx = Math.max(0, STEPS.indexOf(status === 'PENDING' ? 'BOOKED' : status));

  const penaltyPreview =
    (user?.penaltyCount || 0) === 1
      ? Math.floor((booking.fare * 10) / 100)
      : (user?.penaltyCount || 0) >= 2
        ? Math.floor((booking.fare * 20) / 100)
        : 0;

  return (
    <div className="container page-shell">
      <div className="page-header">
        <div>
          <Link
            to={role === 'DRIVER' ? '/driver' : role === 'ADMIN' ? '/admin' : '/history'}
            className="text-sm text-muted"
            style={{ display: 'inline-flex', alignItems: 'center', gap: 5, marginBottom: 8 }}
          >
            <ArrowLeft size={14} /> Back to rides
          </Link>
          <div className="row-gap">
            <h1>Ride <span className="mono">#{booking.id}</span></h1>
            <StatusBadge status={booking.bookingStatus} />
          </div>
          <p>{booking.sourceLoc} → {booking.destinationLoc}</p>
        </div>

        <div className="row-gap">
          <button type="button" className="btn btn-secondary btn-sm" onClick={loadBooking}>
            <RefreshCw size={15} /> Refresh status
          </button>
          {isActive && (role === 'CUSTOMER' || role === 'DRIVER') && (
            <button
              id="cancel-ride-btn"
              type="button"
              className="btn btn-danger-outline btn-sm"
              onClick={() => setCancelOpen(true)}
            >
              Cancel ride
            </button>
          )}
        </div>
      </div>

      {!isCancelled && (
        <div className="trip-stepper" aria-label="Ride progress">
          {STEPS.map((step, idx) => {
            const cls =
              idx < currentStepIdx || status === 'COMPLETED'
                ? 'trip-step done'
                : idx === currentStepIdx
                  ? 'trip-step current'
                  : 'trip-step';
            return (
              <div key={step} className={cls}>
                <div className="mono text-xs">0{idx + 1}</div>
                {step.replace('_', ' ')}
              </div>
            );
          })}
        </div>
      )}

      {isCancelled && (
        <div className="alert alert-danger" style={{ marginBottom: 22 }}>
          <AlertCircle size={18} />
          <span>
            This booking was{' '}
            {status === 'CANCELLED_BY_CUSTOMER'
              ? 'cancelled by the rider'
              : status === 'CANCELLED_BY_DRIVER'
                ? 'cancelled by the driver'
                : 'cancelled'}
            .{booking.penaltyAmount > 0 ? ` Penalty recorded: ${formatCurrency(booking.penaltyAmount)}.` : ''}
          </span>
        </div>
      )}

      <div className="dashboard-grid">
        <div className="card">
          <div className="row-between" style={{ marginBottom: 14 }}>
            <h2 style={{ fontSize: '1.15rem' }}>Route map</h2>
            {isActive && (
              <span className="text-xs text-muted">Status auto-refreshes every 15s while active</span>
            )}
          </div>
          <RideMap
            sourceLat={booking.sourceLat}
            sourceLon={booking.sourceLon}
            destLat={booking.destLat}
            destLon={booking.destLon}
            sourceLabel={booking.sourceLoc}
            destLabel={booking.destinationLoc}
            height={410}
          />
        </div>

        <div className="stack-md">
          <section className="card">
            <h2 style={{ fontSize: '1.15rem', marginBottom: 14 }}>Driver &amp; vehicle</h2>
            <div className="row-gap" style={{ marginBottom: 16 }}>
              <img
                src={getVehicleImage(booking.vehicleType)}
                alt={booking.vehicleName || 'Assigned vehicle'}
                style={{ width: 96, height: 68, borderRadius: 'var(--radius-sm)', objectFit: 'cover' }}
              />
              <div>
                <strong style={{ display: 'block', fontSize: '1.02rem' }}>{booking.vehicleName || 'Flash Ride'}</strong>
                <span className="text-sm text-muted">{booking.vehicleModel}</span>
                <div className="mono text-xs" style={{ marginTop: 3 }}>{booking.vehicleNo}</div>
              </div>
            </div>
            <div className="detail-row">
              <span className="row-gap" style={{ gap: 6 }}><User size={14} /> Driver</span>
              <strong>{booking.driverName || '—'}</strong>
            </div>
            {booking.driverMobile && (
              <div className="detail-row">
                <span className="row-gap" style={{ gap: 6 }}><Phone size={14} /> Contact</span>
                <span className="mono">{booking.driverMobile}</span>
              </div>
            )}
            <div className="detail-row">
              <span className="row-gap" style={{ gap: 6 }}><Car size={14} /> Category</span>
              <span>{booking.vehicleType} ({booking.vehicleCapacity} seats)</span>
            </div>
          </section>

          <section className="card">
            <div className="row-between" style={{ marginBottom: 10 }}>
              <h2 style={{ fontSize: '1.15rem' }}>Fare summary</h2>
              <StatusBadge status={booking.paymentStatus} />
            </div>
            <div className="detail-row"><span>Booked date</span><span>{formatDate(booking.bookingDate)}</span></div>
            <div className="detail-row"><span>Distance</span><span className="mono">{booking.distanceTravelled} km</span></div>
            <div className="detail-row"><span>Estimated duration</span><span className="mono">~{booking.estimatedTime} mins</span></div>
            <div className="detail-row"><span>Base fare</span><strong className="mono">{formatCurrency(booking.fare)}</strong></div>
            {(booking.penaltyAmount || 0) > 0 && (
              <div className="detail-row"><span>Cancellation penalty</span><span className="mono">{formatCurrency(booking.penaltyAmount)}</span></div>
            )}
            <div className="detail-row">
              <span className="row-gap" style={{ gap: 6 }}><CreditCard size={14} /> Payment method</span>
              <strong>{receipt?.paymentType || booking.paymentType || 'Pending'}</strong>
            </div>
            {receipt && (
              <div className="detail-row">
                <span>Total paid (Receipt #{receipt.id})</span>
                <strong className="mono" style={{ fontSize: '1.12rem', color: 'var(--success)' }}>
                  {formatCurrency(receipt.amount)}
                </strong>
              </div>
            )}
          </section>
        </div>
      </div>

      {cancelOpen && (
        <div className="modal-backdrop" role="dialog" aria-modal="true" aria-labelledby="cancel-modal-title">
          <div className="modal-panel">
            <h3 id="cancel-modal-title">Cancel ride #{booking.id}?</h3>
            <p className="text-muted text-sm" style={{ lineHeight: 1.6 }}>
              {role === 'CUSTOMER'
                ? penaltyPreview > 0
                  ? `Because you have prior cancellations on record, cancelling this booking applies an estimated fee of ${formatCurrency(penaltyPreview)}.`
                  : 'This cancellation will incur no penalty fee. The assigned vehicle will be released immediately.'
                : 'Cancelling counts toward the daily driver limit of 4 cancellations before automatic account pause.'}
            </p>
            <div className="modal-actions">
              <button type="button" className="btn btn-secondary" onClick={() => setCancelOpen(false)} disabled={acting}>
                Keep ride
              </button>
              <button id="confirm-cancel-btn" type="button" className="btn btn-danger" onClick={handleCancel} disabled={acting}>
                {acting && <span className="spinner" />}
                Confirm cancellation
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
