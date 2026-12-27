import { Link } from 'react-router-dom';
import { BrandMark } from './BrandMark';

const CURRENT_YEAR = new Date().getFullYear();

export function Footer() {
  return (
    <footer className="footer">
      <div className="container">
        <div className="footer-grid">
          <div className="stack-sm">
            <BrandMark />
            <p className="text-muted text-sm" style={{ maxWidth: 300, lineHeight: 1.65 }}>
              Quiet, reliable electric mobility across India’s busiest cities. Upfront fares, verified
              driver-partners, and instant ride confirmation.
            </p>
          </div>

          <div>
            <h4>Platform</h4>
            <div className="footer-links">
              <a href="/#how-it-works">How it works</a>
              <a href="/#fleet">Ride categories</a>
              <a href="/#safety">Safety standards</a>
              <Link to="/register">Drive with Flash Ride</Link>
            </div>
          </div>

          <div>
            <h4>Riders</h4>
            <div className="footer-links">
              <Link to="/book">Book a ride</Link>
              <Link to="/history">Ride history</Link>
              <Link to="/dashboard">Rider dashboard</Link>
              <Link to="/profile">Account settings</Link>
            </div>
          </div>

          <div>
            <h4>Contact</h4>
            <div className="footer-links">
              <span>support@flashride.in</span>
              <span>Bengaluru · Hyderabad · Mumbai · Delhi</span>
              <span>24/7 Rider Assistance</span>
            </div>
          </div>
        </div>

        <div className="footer-bottom">
          <span>&copy; {CURRENT_YEAR} Flash Ride Mobility. All rights reserved.</span>
          <span>Built on Spring Boot &amp; React</span>
        </div>
      </div>
    </footer>
  );
}
