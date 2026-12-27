import { Link } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';

export function NotFoundPage() {
  return (
    <div className="container page-shell">
      <div className="card empty-state" style={{ padding: '72px 24px' }}>
        <div className="mono text-sm" style={{ color: 'var(--accent)', marginBottom: 8 }}>404</div>
        <h1 style={{ fontSize: '2rem', marginBottom: 8 }}>Page not found</h1>
        <p>The page you’re looking for doesn’t exist or may have moved.</p>
        <Link to="/" className="btn btn-primary">
          <ArrowLeft size={16} /> Return home
        </Link>
      </div>
    </div>
  );
}
