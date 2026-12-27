import { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { LogOut, Menu, Moon, Sun, X } from 'lucide-react';
import { BrandMark } from './BrandMark';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';

export function Navbar() {
  const { isAuthenticated, user, role, logout } = useAuth();
  const { theme, toggleTheme } = useTheme();
  const [menuOpen, setMenuOpen] = useState(false);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    setMenuOpen(false);
    navigate('/');
  };

  const navItems = !isAuthenticated
    ? [
        { to: '/', label: 'Home' },
        { to: '/#how-it-works', label: 'How it works', hash: true },
        { to: '/#fleet', label: 'Fleet', hash: true },
        { to: '/#safety', label: 'Safety', hash: true },
      ]
    : role === 'ADMIN'
      ? [
          { to: '/admin', label: 'Operations' },
          { to: '/profile', label: 'Account' },
        ]
      : role === 'DRIVER'
        ? [
            { to: '/driver', label: 'Driver Console' },
            { to: '/profile', label: 'Profile' },
          ]
        : [
            { to: '/dashboard', label: 'Dashboard' },
            { to: '/book', label: 'Book a Ride' },
            { to: '/history', label: 'Ride History' },
            { to: '/profile', label: 'Profile' },
          ];

  const renderLink = (item) =>
    item.hash ? (
      <a
        key={item.to}
        href={item.to}
        className="nav-link"
        onClick={() => setMenuOpen(false)}
      >
        {item.label}
      </a>
    ) : (
      <NavLink
        key={item.to}
        to={item.to}
        end={item.to === '/'}
        className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
        onClick={() => setMenuOpen(false)}
      >
        {item.label}
      </NavLink>
    );

  const initials = (user?.name || 'FR')
    .split(' ')
    .map((p) => p[0])
    .join('')
    .slice(0, 2)
    .toUpperCase();

  return (
    <header className="navbar">
      <div className="container navbar-inner">
        <Link to={isAuthenticated ? (role === 'ADMIN' ? '/admin' : role === 'DRIVER' ? '/driver' : '/dashboard') : '/'}>
          <BrandMark />
        </Link>

        <nav className="nav-links" aria-label="Primary navigation">
          {navItems.map(renderLink)}
        </nav>

        <div className="nav-actions">
          <button
            id="theme-toggle-btn"
            type="button"
            className="btn btn-icon"
            onClick={toggleTheme}
            aria-label={`Switch to ${theme === 'dark' ? 'light' : 'dark'} theme`}
            title={`Switch to ${theme === 'dark' ? 'light' : 'dark'} theme`}
          >
            {theme === 'dark' ? <Sun size={17} /> : <Moon size={17} />}
          </button>

          {!isAuthenticated ? (
            <div className="row-gap nav-user-desktop">
              <Link to="/login" className="btn btn-ghost" id="nav-login-link">
                Log in
              </Link>
              <Link to="/register" className="btn btn-primary btn-sm" id="nav-register-link">
                Get started
              </Link>
            </div>
          ) : (
            <div className="row-gap nav-user-desktop">
              <div className="nav-user-pill">
                <span className="nav-avatar">{initials}</span>
                <span>{user?.name?.split(' ')[0] || 'Account'}</span>
                <span className="role-tag">{role}</span>
              </div>
              <button
                id="nav-logout-btn"
                type="button"
                className="btn btn-secondary btn-sm"
                onClick={handleLogout}
              >
                <LogOut size={15} />
                Log out
              </button>
            </div>
          )}

          <button
            type="button"
            className="btn btn-icon mobile-menu-btn"
            aria-label="Toggle navigation menu"
            aria-expanded={menuOpen}
            onClick={() => setMenuOpen((o) => !o)}
          >
            {menuOpen ? <X size={19} /> : <Menu size={19} />}
          </button>
        </div>
      </div>

      {menuOpen && (
        <div className="mobile-drawer">
          {navItems.map(renderLink)}
          <div style={{ borderTop: '1px solid var(--border)', marginTop: 8, paddingTop: 12 }}>
            {!isAuthenticated ? (
              <div className="stack-sm">
                <Link to="/login" className="btn btn-secondary btn-block" onClick={() => setMenuOpen(false)}>
                  Log in
                </Link>
                <Link to="/register" className="btn btn-primary btn-block" onClick={() => setMenuOpen(false)}>
                  Create account
                </Link>
              </div>
            ) : (
              <div className="stack-sm">
                <div className="row-between text-sm" style={{ padding: '0 4px' }}>
                  <strong>{user?.name}</strong>
                  <span className="role-tag">{role}</span>
                </div>
                <button type="button" className="btn btn-secondary btn-block" onClick={handleLogout}>
                  <LogOut size={15} />
                  Log out
                </button>
              </div>
            )}
          </div>
        </div>
      )}
    </header>
  );
}
