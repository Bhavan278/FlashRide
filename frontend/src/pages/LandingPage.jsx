import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  ArrowRight,
  Clock,
  ShieldCheck,
  Sparkles,
  Users,
  Wallet,
  Zap,
} from 'lucide-react';
import { vehicleApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { LocationAutocomplete } from '../components/LocationAutocomplete';
import { formatCurrency, getVehicleImage } from '../components/StatusBadge';

export function LandingPage() {
  const { isAuthenticated, role } = useAuth();
  const navigate = useNavigate();
  const [pickup, setPickup] = useState('');
  const [destination, setDestination] = useState('');
  const [categories, setCategories] = useState([]);
  const [fleetLoading, setFleetLoading] = useState(true);

  useEffect(() => {
    let active = true;
    vehicleApi
      .getCategories()
      .then((res) => {
        if (active && Array.isArray(res?.data)) {
          setCategories(res.data);
        }
      })
      .catch(() => {
        if (active) setCategories([]);
      })
      .finally(() => {
        if (active) setFleetLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const handleQuickEstimate = (e) => {
    e.preventDefault();
    const params = new URLSearchParams();
    if (pickup.trim()) params.set('source', pickup.trim());
    if (destination.trim()) params.set('destination', destination.trim());
    const target = `/book${params.toString() ? `?${params.toString()}` : ''}`;
    if (isAuthenticated && role === 'CUSTOMER') {
      navigate(target);
    } else if (isAuthenticated) {
      navigate(role === 'ADMIN' ? '/admin' : '/driver');
    } else {
      navigate('/login', { state: { from: target } });
    }
  };

  const totalVehicles = categories.reduce((sum, c) => sum + (c.totalVehicles || 0), 0);
  const availableCount = categories.reduce((sum, c) => sum + (c.availableCount || 0), 0);
  const cityCount = new Set(categories.flatMap((c) => c.cities || [])).size;

  return (
    <div>
      {/* HERO */}
      <section className="hero">
        <img
          src="/images/hero-car.jpg"
          alt="Flash Ride matte black electric sedan beneath minimalist architectural canopy"
          className="hero-bg"
        />
        <div className="hero-scrim" />
        <div className="container hero-inner">
          <div>
            <div className="hero-eyebrow">Electric Urban Mobility</div>
            <h1>Arrive calmly, right on schedule.</h1>
            <p className="hero-copy">
              Book verified electric sedans, spacious SUVs, compact city EVs, and nimble bikes with
              transparent server-verified fares before you step outside.
            </p>
            <div className="hero-actions">
              <Link
                to={isAuthenticated ? (role === 'CUSTOMER' ? '/book' : role === 'DRIVER' ? '/driver' : '/admin') : '/register'}
                className="btn btn-accent btn-lg"
                id="hero-book-cta"
              >
                Book a ride
                <ArrowRight size={18} />
              </Link>
              <a href="#fleet" className="btn btn-secondary btn-lg" style={{ background: 'rgba(255,255,255,0.08)', color: '#fff', borderColor: 'rgba(255,255,255,0.22)' }}>
                Explore fleet
              </a>
            </div>
            <div className="hero-metrics">
              <div className="hero-metric">
                <strong>{cityCount || '4'} Cities</strong>
                <span>Active service corridors</span>
              </div>
              <div className="hero-metric">
                <strong>{availableCount || totalVehicles || '0'}</strong>
                <span>Vehicles ready now</span>
              </div>
              <div className="hero-metric">
                <strong>Upfront INR</strong>
                <span>Zero surprise fare tampering</span>
              </div>
            </div>
          </div>

          <form className="hero-booking-widget" onSubmit={handleQuickEstimate}>
            <h2>Where are you headed?</h2>
            <p>Search available rides and upfront fares instantly.</p>
            <div className="stack-md">
              <LocationAutocomplete
                id="hero-pickup"
                label="Pickup location"
                value={pickup}
                onChange={setPickup}
                placeholder="e.g., Indiranagar, Bengaluru"
                variant="pickup"
                required
              />
              <LocationAutocomplete
                id="hero-destination"
                label="Destination"
                value={destination}
                onChange={setDestination}
                placeholder="e.g., MG Road, Bengaluru"
                variant="dest"
                required
              />
              <button type="submit" className="btn btn-primary btn-block btn-lg" id="hero-search-submit">
                See available rides
                <ArrowRight size={17} />
              </button>
            </div>
          </form>
        </div>
      </section>

      {/* HOW IT WORKS */}
      <section className="section" id="how-it-works">
        <div className="container">
          <div className="section-header">
            <div className="section-kicker">How it works</div>
            <h2>Three quiet steps from curb to arrival.</h2>
            <p>No phone haggling or opaque surge multipliers. Every ride is calculated server-side and tracked from booking to receipt.</p>
          </div>
          <div className="steps-grid">
            <article className="step-card">
              <div className="step-num">01 / SEARCH</div>
              <h3>Set pickup and destination</h3>
              <p>Pick your exact corridor using autocomplete search. Flash Ride resolves coordinates and estimates travel time immediately.</p>
            </article>
            <article className="step-card">
              <div className="step-num">02 / SELECT</div>
              <h3>Choose your vehicle class</h3>
              <p>Compare live available bikes, compact EVs, sedans, and SUVs by capacity, per-kilometer rate, and verified driver details.</p>
            </article>
            <article className="step-card">
              <div className="step-num">03 / RIDE &amp; PAY</div>
              <h3>Track status &amp; settle effortlessly</h3>
              <p>Follow booking progression from driver acceptance to completion, then pay via Cash or instant UPI QR receipt.</p>
            </article>
          </div>
        </div>
      </section>

      {/* AVAILABLE RIDE CATEGORIES (LIVE FROM BACKEND) */}
      <section className="section section-alt" id="fleet">
        <div className="container">
          <div className="row-between" style={{ marginBottom: 40 }}>
            <div className="section-header" style={{ marginBottom: 0 }}>
              <div className="section-kicker">Fleet categories</div>
              <h2>Vehicles matched to every kind of trip.</h2>
              <p>Loaded directly from the Flash Ride fleet registry.</p>
            </div>
            <Link to={isAuthenticated && role === 'CUSTOMER' ? '/book' : '/register'} className="btn btn-secondary">
              Check city availability
              <ArrowRight size={15} />
            </Link>
          </div>

          {fleetLoading ? (
            <div className="fleet-grid">
              {[1, 2, 3, 4].map((i) => (
                <div key={i} className="fleet-card">
                  <div className="skeleton" style={{ aspectRatio: '4 / 3' }} />
                  <div style={{ padding: 20 }} className="stack-sm">
                    <div className="skeleton" style={{ height: 22, width: '60%' }} />
                    <div className="skeleton" style={{ height: 40 }} />
                  </div>
                </div>
              ))}
            </div>
          ) : categories.length === 0 ? (
            <div className="card empty-state">
              <h3>Fleet registry is currently empty</h3>
              <p>Register as a driver-partner or start the backend in dev profile to populate available categories.</p>
              <Link to="/register" className="btn btn-primary">Register a vehicle</Link>
            </div>
          ) : (
            <div className="fleet-grid">
              {categories.map((cat) => (
                <article key={cat.type} className="fleet-card card-hover">
                  <div className="fleet-img-wrap">
                    <img src={getVehicleImage(cat.type)} alt={`${cat.label} vehicle`} loading="lazy" />
                  </div>
                  <div className="fleet-body">
                    <div className="fleet-top">
                      <h3>{cat.label}</h3>
                      <span className="fleet-price">From {formatCurrency(cat.startingPricePerKm)}/km</span>
                    </div>
                    <p className="fleet-desc">{cat.description}</p>
                    <div className="fleet-meta">
                      <span className="row-gap" style={{ gap: 5 }}>
                        <Users size={14} /> Up to {cat.maxCapacity} {cat.maxCapacity === 1 ? 'seat' : 'seats'}
                      </span>
                      <span className="mono">{cat.availableCount} available</span>
                    </div>
                  </div>
                </article>
              ))}
            </div>
          )}
        </div>
      </section>

      {/* RIDE BENEFITS */}
      <section className="section">
        <div className="container split-feature">
          <div className="split-image">
            <img
              src="/images/city-ride.jpg"
              alt="Passenger boarding a modern electric sedan on a sunlit city boulevard"
              loading="lazy"
            />
          </div>
          <div>
            <div className="section-kicker">Why Flash Ride</div>
            <h2 style={{ fontSize: 'clamp(1.75rem, 3vw, 2.45rem)', marginBottom: 12 }}>
              Built for predictable, trustworthy everyday travel.
            </h2>
            <p className="text-muted">
              Every booking runs through transactional concurrency checks and server-calculated fares
              so the price and car you confirm are guaranteed.
            </p>
            <div className="benefit-list">
              <div className="benefit-item">
                <span className="benefit-icon"><Zap size={18} /></span>
                <div>
                  <h4>All-electric comfort</h4>
                  <p>Quiet cabins, zero tailpipe emissions, and smooth city acceleration across every ride class.</p>
                </div>
              </div>
              <div className="benefit-item">
                <span className="benefit-icon"><Wallet size={18} /></span>
                <div>
                  <h4>Tamper-proof transparent fares</h4>
                  <p>Distances and totals are recalculated on the backend from verified vehicle rates — no hidden client overrides.</p>
                </div>
              </div>
              <div className="benefit-item">
                <span className="benefit-icon"><Clock size={18} /></span>
                <div>
                  <h4>Reliable availability locking</h4>
                  <p>Vehicles are atomically reserved on confirmation so you never lose a ride to a double-booking race.</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* SAFETY */}
      <section className="section section-alt" id="safety">
        <div className="container">
          <div className="section-header">
            <div className="section-kicker">Safety &amp; accountability</div>
            <h2>Protection built into every booking lifecycle.</h2>
            <p>Accountable drivers, role-isolated data access, and clear cancellation standards keep every trip dependable.</p>
          </div>
          <div className="steps-grid">
            <article className="step-card">
              <ShieldCheck size={22} color="var(--accent)" style={{ marginBottom: 14 }} />
              <h3>Verified driver profiles</h3>
              <p>Every driver-partner registers with license credentials, vehicle registration, and verified UPI settlement details.</p>
            </article>
            <article className="step-card">
              <Sparkles size={22} color="var(--accent)" style={{ marginBottom: 14 }} />
              <h3>Reliability enforcement</h3>
              <p>Drivers who cancel 4 bookings in a single day are automatically paused to protect rider trust and wait times.</p>
            </article>
            <article className="step-card">
              <Wallet size={22} color="var(--accent)" style={{ marginBottom: 14 }} />
              <h3>Private, encrypted sessions</h3>
              <p>JWT-protected endpoints ensure riders, drivers, and operations teams can only access their own authorized records.</p>
            </article>
          </div>
        </div>
      </section>

      {/* TESTIMONIALS */}
      <section className="section">
        <div className="container">
          <div className="section-header">
            <div className="section-kicker">Rider perspectives</div>
            <h2>Trusted by daily commuters across cities.</h2>
          </div>
          <div className="testimonials-grid">
            <article className="quote-card">
              <blockquote>
                &ldquo;My morning airport runs from Koramangala are effortless now. Seeing the exact fare and car plate before booking makes all the difference.&rdquo;
              </blockquote>
              <div className="quote-author">
                <strong>Kavya Nair</strong>
                <span>Product Designer · Bengaluru</span>
              </div>
            </article>
            <article className="quote-card">
              <blockquote>
                &ldquo;Switching between Flash Moto for short errands and Flash Sedan for client meetings in HITEC City keeps my commute fast and predictable.&rdquo;
              </blockquote>
              <div className="quote-author">
                <strong>Aditya Rao</strong>
                <span>Engineering Lead · Hyderabad</span>
              </div>
            </article>
            <article className="quote-card">
              <blockquote>
                &ldquo;The driver console is refreshingly clear. Accepting trips, updating city availability, and settling via UPI QR takes seconds.&rdquo;
              </blockquote>
              <div className="quote-author">
                <strong>Sameer Joshi</strong>
                <span>Driver-Partner · Mumbai</span>
              </div>
            </article>
          </div>
        </div>
      </section>

      {/* FINAL CTA */}
      <section className="section" style={{ paddingTop: 12 }}>
        <div className="container">
          <div className="cta-band">
            <div>
              <h2>Ready for your next trip?</h2>
              <p>Create your rider or driver-partner account in under a minute and experience cleaner city mobility.</p>
            </div>
            <div className="row-gap">
              <Link to="/register" className="btn btn-accent btn-lg">
                Create account
                <ArrowRight size={17} />
              </Link>
              <Link to="/login" className="btn btn-secondary btn-lg" style={{ background: 'rgba(255,255,255,0.08)', color: '#fff', borderColor: 'rgba(255,255,255,0.22)' }}>
                Sign in
              </Link>
            </div>
          </div>
        </div>
      </section>
    </div>
  );
}
