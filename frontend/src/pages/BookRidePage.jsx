import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { AlertCircle, ArrowRight, CheckCircle2, Clock, Route, Users } from 'lucide-react';
import { bookingApi, customerApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { LocationAutocomplete } from '../components/LocationAutocomplete';
import { RideMap } from '../components/RideMap';
import { formatCurrency, getVehicleImage } from '../components/StatusBadge';

export function BookRidePage() {
  const { user, refreshUser } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  const [source, setSource] = useState(searchParams.get('source') || user?.currentLoc || 'Indiranagar, Bengaluru');
  const [destination, setDestination] = useState(searchParams.get('destination') || '');
  const [searching, setSearching] = useState(false);
  const [booking, setBooking] = useState(false);
  const [error, setError] = useState('');
  const [quote, setQuote] = useState(null);
  const [selectedVehicleId, setSelectedVehicleId] = useState(null);
  const [categoryFilter, setCategoryFilter] = useState('ALL');

  const runSearch = async (src, dst) => {
    if (!src.trim() || !dst.trim()) return;
    setError('');
    setSearching(true);
    setSelectedVehicleId(null);
    try {
      const res = await customerApi.findAvailableVehicles(src.trim(), dst.trim());
      const data = res?.data;
      setQuote(data);
      if (data?.availableVehicles?.length) {
        setSelectedVehicleId(data.availableVehicles[0].v.id);
      }
    } catch (err) {
      setQuote(null);
      setError(err.message || 'Unable to find available rides for this route.');
    } finally {
      setSearching(false);
    }
  };

  useEffect(() => {
    const src = searchParams.get('source');
    const dst = searchParams.get('destination');
    if (src && dst) {
      runSearch(src, dst);
    }
  }, [searchParams]);

  const vehicles = quote?.availableVehicles || [];
  const categories = ['ALL', ...new Set(vehicles.map((item) => String(item.v?.type || 'SEDAN').toUpperCase()))];
  const filteredVehicles =
    categoryFilter === 'ALL'
      ? vehicles
      : vehicles.filter((item) => String(item.v?.type || '').toUpperCase() === categoryFilter);
  const selected = vehicles.find((item) => item.v.id === selectedVehicleId) || null;

  const handleConfirmBooking = async () => {
    if (!selected || !quote) return;
    setBooking(true);
    setError('');
    try {
      const res = await bookingApi.bookVehicle({
        vehicleid: selected.v.id,
        sourceLoc: quote.sourceLocation,
        destinationLoc: quote.destination,
        sourceLat: quote.sourceLat,
        sourceLon: quote.sourceLon,
        destLat: quote.destLat,
        destLon: quote.destLon,
      });
      const created = res?.data;
      showToast(`Ride #${created?.id} confirmed!`, 'success');
      refreshUser();
      navigate(`/rides/${created.id}`);
    } catch (err) {
      setError(err.message || 'Could not complete booking.');
    } finally {
      setBooking(false);
    }
  };

  return (
    <div className="container page-shell">
      <div className="page-header">
        <div>
          <h1>Book a ride</h1>
          <p>Enter pickup and destination to compare live vehicles, routes, and server-calculated fares.</p>
        </div>
      </div>

      <div className="booking-workspace">
        <div className="stack-md">
          <form
            className="card stack-md"
            onSubmit={(e) => {
              e.preventDefault();
              runSearch(source, destination);
            }}
          >
            <LocationAutocomplete
              id="book-source"
              label="Pickup location"
              value={source}
              onChange={setSource}
              placeholder="e.g., Indiranagar, Bengaluru"
              variant="pickup"
              required
            />
            <LocationAutocomplete
              id="book-dest"
              label="Destination"
              value={destination}
              onChange={setDestination}
              placeholder="e.g., MG Road, Bengaluru"
              variant="dest"
              required
            />
            <button id="book-search-btn" type="submit" className="btn btn-primary btn-block" disabled={searching}>
              {searching && <span className="spinner" />}
              {searching ? 'Finding available vehicles...' : 'Search available rides'}
            </button>
          </form>

          {error && (
            <div className="alert alert-danger" role="alert">
              <AlertCircle size={17} style={{ flexShrink: 0, marginTop: 2 }} />
              <span>{error}</span>
            </div>
          )}

          {quote && (
            <div className="card stack-md">
              <div className="row-between">
                <div>
                  <div className="text-xs text-muted">Route estimate</div>
                  <strong className="mono" style={{ fontSize: '1.15rem' }}>
                    {Number(quote.distance).toFixed(1)} km · ~{quote.durationMinutes} mins
                  </strong>
                </div>
                {quote.estimatedDistance && (
                  <span className="badge badge-neutral">Road-factor est.</span>
                )}
              </div>

              {categories.length > 2 && (
                <div className="chip-row">
                  {categories.map((cat) => (
                    <button
                      key={cat}
                      type="button"
                      className={`chip${categoryFilter === cat ? ' active' : ''}`}
                      onClick={() => setCategoryFilter(cat)}
                    >
                      {cat}
                    </button>
                  ))}
                </div>
              )}

              {filteredVehicles.length === 0 ? (
                <div className="empty-state" style={{ padding: '24px 8px' }}>
                  <h3>No available vehicles here right now</h3>
                  <p>Try a nearby city with active vehicles such as Bengaluru, Hyderabad, Mumbai, or Delhi.</p>
                </div>
              ) : (
                <div className="stack-sm">
                  {filteredVehicles.map((item) => {
                    const v = item.v;
                    const isSelected = v.id === selectedVehicleId;
                    return (
                      <div
                        key={v.id}
                        role="button"
                        tabIndex={0}
                        className={`vehicle-option${isSelected ? ' selected' : ''}`}
                        onClick={() => setSelectedVehicleId(v.id)}
                        onKeyDown={(e) => {
                          if (e.key === 'Enter' || e.key === ' ') {
                            e.preventDefault();
                            setSelectedVehicleId(v.id);
                          }
                        }}
                      >
                        <img src={getVehicleImage(v.type)} alt={v.name} />
                        <div>
                          <strong style={{ display: 'block', fontSize: '0.96rem' }}>{v.name}</strong>
                          <span className="text-xs text-muted" style={{ display: 'block' }}>
                            {v.model} · <span className="mono">{v.vehicleNo}</span>
                          </span>
                          <div className="row-gap text-xs text-muted" style={{ marginTop: 6, gap: 10 }}>
                            <span className="row-gap" style={{ gap: 3 }}><Users size={12} /> {v.capacity}</span>
                            <span className="row-gap" style={{ gap: 3 }}><Clock size={12} /> {item.estimatedTime} min</span>
                            <span>{formatCurrency(v.pricePerKM)}/km</span>
                          </div>
                        </div>
                        <div className="vehicle-option-price" style={{ textAlign: 'right' }}>
                          <strong className="mono" style={{ fontSize: '1.08rem', display: 'block' }}>
                            {formatCurrency(item.fare)}
                          </strong>
                          {isSelected && (
                            <span className="text-xs" style={{ color: 'var(--accent)', fontWeight: 700, display: 'inline-flex', alignItems: 'center', gap: 3 }}>
                              <CheckCircle2 size={12} /> Selected
                            </span>
                          )}
                        </div>
                      </div>
                    );
                  })}
                </div>
              )}

              {selected && (
                <div style={{ paddingTop: 12, borderTop: '1px solid var(--border)' }} className="stack-sm">
                  <div className="detail-row">
                    <span>Driver</span>
                    <strong>{selected.v.driver?.name || 'Assigned Partner'}</strong>
                  </div>
                  <div className="detail-row">
                    <span>Final fare (re-verified on server)</span>
                    <strong className="mono" style={{ fontSize: '1.1rem' }}>{formatCurrency(selected.fare)}</strong>
                  </div>
                  <button
                    id="confirm-booking-btn"
                    type="button"
                    className="btn btn-primary btn-block btn-lg"
                    disabled={booking}
                    onClick={handleConfirmBooking}
                  >
                    {booking && <span className="spinner" />}
                    Confirm booking · {formatCurrency(selected.fare)}
                    <ArrowRight size={17} />
                  </button>
                </div>
              )}
            </div>
          )}
        </div>

        <div className="stack-md">
          <div className="card">
            <div className="row-between" style={{ marginBottom: 14 }}>
              <div className="row-gap" style={{ gap: 8 }}>
                <Route size={18} color="var(--accent)" />
                <h2 style={{ fontSize: '1.12rem' }}>Route preview</h2>
              </div>
              {quote && (
                <span className="text-xs text-muted">
                  {quote.sourceLocation.split(',')[0]} → {quote.destination.split(',')[0]}
                </span>
              )}
            </div>
            <RideMap
              sourceLat={quote?.sourceLat}
              sourceLon={quote?.sourceLon}
              destLat={quote?.destLat}
              destLon={quote?.destLon}
              sourceLabel={quote?.sourceLocation}
              destLabel={quote?.destination}
              estimated={Boolean(quote?.estimatedDistance)}
              height={440}
            />
          </div>

          <div className="card-subtle text-sm text-muted">
            <strong style={{ color: 'var(--ink)', display: 'block', marginBottom: 4 }}>Transparent fare guarantee</strong>
            When you confirm, Flash Ride locks your vehicle atomically and recalculates distance and fare
            on the server. Cancellation penalties: 0% first time, 10% second, 20% thereafter.
          </div>
        </div>
      </div>
    </div>
  );
}
