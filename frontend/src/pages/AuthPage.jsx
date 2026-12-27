import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { AlertCircle, Eye, EyeOff, Lock, Phone } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { LocationAutocomplete } from '../components/LocationAutocomplete';

const DEV_ACCOUNTS = [
  { label: 'Rider', mobile: '9876543210', pass: 'Customer@123' },
  { label: 'Driver', mobile: '9123456780', pass: 'Driver@123' },
  { label: 'Admin', mobile: '9000000001', pass: 'Admin@123' },
];

export function AuthPage({ initialMode = 'login' }) {
  const [mode, setMode] = useState(initialMode);
  const [regRole, setRegRole] = useState('CUSTOMER');
  const [showPassword, setShowPassword] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});

  // Login fields
  const [loginMobile, setLoginMobile] = useState('');
  const [loginPassword, setLoginPassword] = useState('');

  // Customer fields
  const [custForm, setCustForm] = useState({
    name: '',
    age: '26',
    gender: 'Female',
    mobileNo: '',
    emailId: '',
    city: 'Bengaluru',
    password: '',
  });

  // Driver fields
  const [drvForm, setDrvForm] = useState({
    driverName: '',
    age: '30',
    gender: 'Male',
    mobileNo: '',
    mailId: '',
    licenseNo: '',
    upiID: '',
    vehicleName: 'Flash Sedan Prime',
    vehicleNo: '',
    vehicleType: 'SEDAN',
    model: '',
    vehicleCapacity: '4',
    city: 'Bengaluru',
    pricePerKM: '18',
    averageSpeed: '32',
    password: '',
  });

  const { login, registerCustomer, registerDriver } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const location = useLocation();

  const redirectAfterLogin = (role) => {
    const requested = location.state?.from;
    if (requested && role === 'CUSTOMER' && !requested.startsWith('/admin') && !requested.startsWith('/driver')) {
      navigate(requested, { replace: true });
      return;
    }
    if (role === 'ADMIN') navigate('/admin', { replace: true });
    else if (role === 'DRIVER') navigate('/driver', { replace: true });
    else navigate('/dashboard', { replace: true });
  };

  const handleLogin = async (e) => {
    e.preventDefault();
    setError('');
    setFieldErrors({});
    if (!/^\d{10,12}$/.test(loginMobile.trim())) {
      setFieldErrors({ mobileNo: 'Enter a valid 10-digit mobile number' });
      return;
    }
    setSubmitting(true);
    try {
      const user = await login(loginMobile.trim(), loginPassword);
      showToast(`Welcome back, ${user?.name || 'rider'}`, 'success');
      redirectAfterLogin(user?.role?.toUpperCase());
    } catch (err) {
      setError(err.message || 'Sign in failed');
      if (err.fieldErrors) setFieldErrors(err.fieldErrors);
    } finally {
      setSubmitting(false);
    }
  };

  const handleRegisterCustomer = async (e) => {
    e.preventDefault();
    setError('');
    setFieldErrors({});
    setSubmitting(true);
    try {
      await registerCustomer({
        ...custForm,
        age: Number(custForm.age),
        mobileNo: Number(custForm.mobileNo),
      });
      showToast('Account created! Signing you in...', 'success');
      const user = await login(custForm.mobileNo, custForm.password);
      redirectAfterLogin(user?.role?.toUpperCase());
    } catch (err) {
      setError(err.message || 'Registration failed');
      if (err.fieldErrors) setFieldErrors(err.fieldErrors);
    } finally {
      setSubmitting(false);
    }
  };

  const handleRegisterDriver = async (e) => {
    e.preventDefault();
    setError('');
    setFieldErrors({});
    setSubmitting(true);
    try {
      await registerDriver({
        ...drvForm,
        licenseNo: Number(drvForm.licenseNo),
        age: Number(drvForm.age),
        mobileNo: Number(drvForm.mobileNo),
        vehicleCapacity: Number(drvForm.vehicleCapacity),
        pricePerKM: Number(drvForm.pricePerKM),
        averageSpeed: Number(drvForm.averageSpeed),
      });
      showToast('Driver & vehicle registered! Signing you in...', 'success');
      const user = await login(drvForm.mobileNo, drvForm.password);
      redirectAfterLogin(user?.role?.toUpperCase());
    } catch (err) {
      setError(err.message || 'Driver registration failed');
      if (err.fieldErrors) setFieldErrors(err.fieldErrors);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-page">
      <aside className="auth-visual">
        <img
          src="/images/fleet-sedan.jpg"
          alt="Flash Ride electric sedan parked inside minimalist studio"
        />
        <div className="auth-visual-content">
          <h2>Precision mobility, built around your schedule.</h2>
          <p>
            One secure account gives riders instant booking and history, drivers real-time trip
            management, and operators full fleet oversight.
          </p>
        </div>
      </aside>

      <section className="auth-form-pane">
        <div className="auth-card">
          <h1>{mode === 'login' ? 'Sign in to Flash Ride' : 'Create your account'}</h1>
          <p className="auth-subtitle">
            {mode === 'login'
              ? 'Use your registered mobile number and password.'
              : 'Join as a rider or register your vehicle as a driver-partner.'}
          </p>

          <div className="segmented" role="tablist">
            <button
              type="button"
              role="tab"
              aria-selected={mode === 'login'}
              className={mode === 'login' ? 'active' : ''}
              onClick={() => { setMode('login'); setError(''); setFieldErrors({}); }}
            >
              Sign in
            </button>
            <button
              type="button"
              role="tab"
              aria-selected={mode === 'register'}
              className={mode === 'register' ? 'active' : ''}
              onClick={() => { setMode('register'); setError(''); setFieldErrors({}); }}
            >
              Create account
            </button>
          </div>

          {error && (
            <div className="alert alert-danger" style={{ marginBottom: 18 }} role="alert">
              <AlertCircle size={17} style={{ flexShrink: 0, marginTop: 2 }} />
              <span>{error}</span>
            </div>
          )}

          {mode === 'login' ? (
            <form onSubmit={handleLogin} className="stack-md">
              <div className="field">
                <label htmlFor="login-mobile" className="field-label">Mobile number</label>
                <div className="input-with-icon">
                  <span className="input-icon-left"><Phone size={16} /></span>
                  <input
                    id="login-mobile"
                    type="tel"
                    inputMode="numeric"
                    className="input"
                    placeholder="9876543210"
                    value={loginMobile}
                    onChange={(e) => setLoginMobile(e.target.value)}
                    required
                  />
                </div>
                {fieldErrors.mobileNo && <span className="field-error">{fieldErrors.mobileNo}</span>}
              </div>

              <div className="field">
                <label htmlFor="login-password" className="field-label">Password</label>
                <div className="input-with-icon">
                  <span className="input-icon-left"><Lock size={16} /></span>
                  <input
                    id="login-password"
                    type={showPassword ? 'text' : 'password'}
                    className="input"
                    style={{ paddingRight: 44 }}
                    placeholder="Enter your password"
                    value={loginPassword}
                    onChange={(e) => setLoginPassword(e.target.value)}
                    required
                  />
                  <span className="input-icon-right">
                    <button
                      type="button"
                      className="btn btn-ghost btn-sm"
                      aria-label={showPassword ? 'Hide password' : 'Show password'}
                      onClick={() => setShowPassword((s) => !s)}
                    >
                      {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
                    </button>
                  </span>
                </div>
                {fieldErrors.password && <span className="field-error">{fieldErrors.password}</span>}
              </div>

              <button id="login-submit-btn" type="submit" className="btn btn-primary btn-block btn-lg" disabled={submitting}>
                {submitting && <span className="spinner" />}
                Sign in
              </button>

              <p className="text-sm text-muted" style={{ textAlign: 'center', marginTop: 6 }}>
                New to Flash Ride?{' '}
                <Link to="/register" onClick={(e) => { e.preventDefault(); setMode('register'); }} style={{ color: 'var(--accent)', fontWeight: 600 }}>
                  Create an account
                </Link>
              </p>

              {import.meta.env.DEV && (
                <div className="dev-helper">
                  <div className="text-xs text-muted" style={{ fontWeight: 600 }}>
                    Local dev profile quick-fill (requires seeded dev backend)
                  </div>
                  <div className="dev-helper-btns">
                    {DEV_ACCOUNTS.map((acc) => (
                      <button
                        key={acc.label}
                        type="button"
                        className="btn btn-secondary btn-sm"
                        onClick={() => {
                          setLoginMobile(acc.mobile);
                          setLoginPassword(acc.pass);
                          setError('');
                        }}
                      >
                        {acc.label}
                      </button>
                    ))}
                  </div>
                </div>
              )}
            </form>
          ) : (
            <div>
              <div className="chip-row" style={{ marginBottom: 18 }}>
                <button
                  type="button"
                  className={`chip${regRole === 'CUSTOMER' ? ' active' : ''}`}
                  onClick={() => { setRegRole('CUSTOMER'); setFieldErrors({}); setError(''); }}
                >
                  Rider account
                </button>
                <button
                  type="button"
                  className={`chip${regRole === 'DRIVER' ? ' active' : ''}`}
                  onClick={() => { setRegRole('DRIVER'); setFieldErrors({}); setError(''); }}
                >
                  Driver &amp; vehicle
                </button>
              </div>

              {regRole === 'CUSTOMER' ? (
                <form onSubmit={handleRegisterCustomer} className="stack-md">
                  <div className="field">
                    <label htmlFor="cust-name" className="field-label">Full name</label>
                    <input id="cust-name" className="input" required value={custForm.name} onChange={(e) => setCustForm({ ...custForm, name: e.target.value })} placeholder="e.g., Priya Sharma" />
                    {fieldErrors.name && <span className="field-error">{fieldErrors.name}</span>}
                  </div>
                  <div className="form-grid-2">
                    <div className="field">
                      <label htmlFor="cust-mobile" className="field-label">Mobile number</label>
                      <input id="cust-mobile" type="tel" className="input" required value={custForm.mobileNo} onChange={(e) => setCustForm({ ...custForm, mobileNo: e.target.value })} placeholder="10-digit number" />
                      {fieldErrors.mobileNo && <span className="field-error">{fieldErrors.mobileNo}</span>}
                    </div>
                    <div className="field">
                      <label htmlFor="cust-email" className="field-label">Email</label>
                      <input id="cust-email" type="email" className="input" required value={custForm.emailId} onChange={(e) => setCustForm({ ...custForm, emailId: e.target.value })} placeholder="you@example.com" />
                      {fieldErrors.emailId && <span className="field-error">{fieldErrors.emailId}</span>}
                    </div>
                  </div>
                  <div className="form-grid-2">
                    <div className="field">
                      <label htmlFor="cust-age" className="field-label">Age</label>
                      <input id="cust-age" type="number" min="13" max="120" className="input" required value={custForm.age} onChange={(e) => setCustForm({ ...custForm, age: e.target.value })} />
                    </div>
                    <div className="field">
                      <label htmlFor="cust-gender" className="field-label">Gender</label>
                      <select id="cust-gender" className="select" value={custForm.gender} onChange={(e) => setCustForm({ ...custForm, gender: e.target.value })}>
                        <option>Female</option>
                        <option>Male</option>
                        <option>Other</option>
                      </select>
                    </div>
                  </div>
                  <LocationAutocomplete
                    id="cust-city"
                    label="Default city"
                    value={custForm.city}
                    onChange={(val) => setCustForm({ ...custForm, city: val })}
                    onSelect={(item) => setCustForm((prev) => ({ ...prev, city: item.city || item.displayName }))}
                    placeholder="Bengaluru"
                    required
                  />
                  <div className="field">
                    <label htmlFor="cust-password" className="field-label">Password</label>
                    <div className="input-with-icon">
                      <span className="input-icon-left"><Lock size={16} /></span>
                      <input
                        id="cust-password"
                        type={showPassword ? 'text' : 'password'}
                        className="input"
                        style={{ paddingRight: 44 }}
                        minLength={6}
                        required
                        placeholder="At least 6 characters"
                        value={custForm.password}
                        onChange={(e) => setCustForm({ ...custForm, password: e.target.value })}
                      />
                      <span className="input-icon-right">
                        <button type="button" className="btn btn-ghost btn-sm" onClick={() => setShowPassword((s) => !s)} aria-label="Toggle password visibility">
                          {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
                        </button>
                      </span>
                    </div>
                    {fieldErrors.password && <span className="field-error">{fieldErrors.password}</span>}
                  </div>
                  <button id="register-customer-btn" type="submit" className="btn btn-primary btn-block btn-lg" disabled={submitting}>
                    {submitting && <span className="spinner" />}
                    Create rider account
                  </button>
                </form>
              ) : (
                <form onSubmit={handleRegisterDriver} className="stack-md">
                  <div className="form-grid-2">
                    <div className="field">
                      <label htmlFor="drv-name" className="field-label">Driver name</label>
                      <input id="drv-name" className="input" required value={drvForm.driverName} onChange={(e) => setDrvForm({ ...drvForm, driverName: e.target.value })} />
                    </div>
                    <div className="field">
                      <label htmlFor="drv-mobile" className="field-label">Mobile number</label>
                      <input id="drv-mobile" type="tel" className="input" required value={drvForm.mobileNo} onChange={(e) => setDrvForm({ ...drvForm, mobileNo: e.target.value })} />
                    </div>
                  </div>
                  <div className="form-grid-2">
                    <div className="field">
                      <label htmlFor="drv-email" className="field-label">Email</label>
                      <input id="drv-email" type="email" className="input" required value={drvForm.mailId} onChange={(e) => setDrvForm({ ...drvForm, mailId: e.target.value })} />
                    </div>
                    <div className="field">
                      <label htmlFor="drv-license" className="field-label">License number</label>
                      <input id="drv-license" type="number" className="input" required value={drvForm.licenseNo} onChange={(e) => setDrvForm({ ...drvForm, licenseNo: e.target.value })} />
                    </div>
                  </div>
                  <div className="form-grid-2">
                    <div className="field">
                      <label htmlFor="drv-upi" className="field-label">UPI ID</label>
                      <input id="drv-upi" className="input" required placeholder="name@upi" value={drvForm.upiID} onChange={(e) => setDrvForm({ ...drvForm, upiID: e.target.value })} />
                    </div>
                    <div className="field">
                      <label htmlFor="drv-age" className="field-label">Age</label>
                      <input id="drv-age" type="number" min="18" max="80" className="input" required value={drvForm.age} onChange={(e) => setDrvForm({ ...drvForm, age: e.target.value })} />
                    </div>
                  </div>
                  <div className="form-grid-2">
                    <div className="field">
                      <label htmlFor="drv-vtype" className="field-label">Category</label>
                      <select id="drv-vtype" className="select" value={drvForm.vehicleType} onChange={(e) => setDrvForm({ ...drvForm, vehicleType: e.target.value })}>
                        <option value="BIKE">Bike / Moto</option>
                        <option value="MINI">Mini EV</option>
                        <option value="SEDAN">Sedan</option>
                        <option value="SUV">SUV / XL</option>
                        <option value="AUTO">Auto</option>
                      </select>
                    </div>
                    <div className="field">
                      <label htmlFor="drv-vno" className="field-label">Registration plate</label>
                      <input id="drv-vno" className="input mono" required placeholder="KA-01-FR-2040" value={drvForm.vehicleNo} onChange={(e) => setDrvForm({ ...drvForm, vehicleNo: e.target.value })} />
                    </div>
                  </div>
                  <div className="form-grid-2">
                    <div className="field">
                      <label htmlFor="drv-model" className="field-label">Vehicle model</label>
                      <input id="drv-model" className="input" required placeholder="Tata Nexon EV" value={drvForm.model} onChange={(e) => setDrvForm({ ...drvForm, model: e.target.value })} />
                    </div>
                    <div className="field">
                      <label htmlFor="drv-price" className="field-label">Rate (INR / km)</label>
                      <input id="drv-price" type="number" min="5" className="input" required value={drvForm.pricePerKM} onChange={(e) => setDrvForm({ ...drvForm, pricePerKM: e.target.value })} />
                    </div>
                  </div>
                  <div className="form-grid-2">
                    <div className="field">
                      <label htmlFor="drv-cap" className="field-label">Seats</label>
                      <input id="drv-cap" type="number" min="1" max="12" className="input" required value={drvForm.vehicleCapacity} onChange={(e) => setDrvForm({ ...drvForm, vehicleCapacity: e.target.value })} />
                    </div>
                    <div className="field">
                      <label htmlFor="drv-city" className="field-label">Operating city</label>
                      <input id="drv-city" className="input" required value={drvForm.city} onChange={(e) => setDrvForm({ ...drvForm, city: e.target.value })} />
                    </div>
                  </div>
                  <div className="field">
                    <label htmlFor="drv-password" className="field-label">Password</label>
                    <input id="drv-password" type={showPassword ? 'text' : 'password'} minLength={6} className="input" required value={drvForm.password} onChange={(e) => setDrvForm({ ...drvForm, password: e.target.value })} />
                  </div>
                  <button id="register-driver-btn" type="submit" className="btn btn-primary btn-block btn-lg" disabled={submitting}>
                    {submitting && <span className="spinner" />}
                    Register driver &amp; vehicle
                  </button>
                </form>
              )}
            </div>
          )}
        </div>
      </section>
    </div>
  );
}
