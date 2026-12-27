import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export function ProtectedRoute({ children, roles = null }) {
  const { isAuthenticated, role, loading } = useAuth();
  const location = useLocation();

  if (loading) {
    return (
      <div className="container page-shell">
        <div className="card" style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
          <span className="spinner" />
          <span className="text-muted">Checking your session...</span>
        </div>
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location.pathname }} replace />;
  }

  if (roles && !roles.includes(role)) {
    const fallback =
      role === 'ADMIN' ? '/admin' : role === 'DRIVER' ? '/driver' : '/dashboard';
    return <Navigate to={fallback} replace />;
  }

  return children;
}
