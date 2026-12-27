import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { AlertCircle, CheckCircle2, Lock, Shield, Trash2, User } from 'lucide-react';
import { authApi, customerApi, driverApi } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { StatusBadge } from '../components/StatusBadge';

export function ProfilePage() {
  const { user, role, refreshUser, logout } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    name: '',
    age: 25,
    gender: 'Female',
    email: '',
    currentLoc: '',
    upiid: '',
    pricePerKM: '',
  });
  const [saving, setSaving] = useState(false);
  const [pwForm, setPwForm] = useState({ currentPassword: '', newPassword: '', confirmPassword: '' });
  const [pwSaving, setPwSaving] = useState(false);
  const [error, setError] = useState('');
  const [pwError, setPwError] = useState('');

  useEffect(() => {
    if (!user) return;
    setForm({
      name: user.name || '',
      age: user.age || 25,
      gender: user.gender || 'Female',
      email: user.email || '',
      currentLoc: user.currentLoc || user.vehicle?.currentCity || '',
      upiid: user.upiId || '',
      pricePerKM: user.vehicle?.pricePerKM || '',
    });
  }, [user]);

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    setError('');
    setSaving(true);
    try {
      if (role === 'CUSTOMER') {
        await customerApi.updateProfile({
          name: form.name,
          age: Number(form.age),
          gender: form.gender,
          emailId: form.email,
          currentLoc: form.currentLoc,
        });
      } else if (role === 'DRIVER') {
        await driverApi.updateProfile({
          name: form.name,
          age: Number(form.age),
          gender: form.gender,
          mailid: form.email,
          upiid: form.upiid,
          currentCity: form.currentLoc,
          pricePerKM: form.pricePerKM ? Number(form.pricePerKM) : null,
        });
      }
      await refreshUser();
      showToast('Profile updated successfully', 'success');
    } catch (err) {
      setError(err.message || 'Unable to update profile.');
    } finally {
      setSaving(false);
    }
  };

  const handleChangePassword = async (e) => {
    e.preventDefault();
    setPwError('');
    if (pwForm.newPassword !== pwForm.confirmPassword) {
      setPwError('New password and confirmation do not match.');
      return;
    }
    setPwSaving(true);
    try {
      await authApi.changePassword(pwForm.currentPassword, pwForm.newPassword);
      setPwForm({ currentPassword: '', newPassword: '', confirmPassword: '' });
      showToast('Password updated successfully', 'success');
    } catch (err) {
      setPwError(err.message || 'Unable to change password.');
    } finally {
      setPwSaving(false);
    }
  };

  const handleDeleteAccount = async () => {
    if (!window.confirm('Permanently delete your Flash Ride account? Accounts with ride history cannot be removed.')) {
      return;
    }
    try {
      if (role === 'CUSTOMER') await customerApi.deleteAccount();
      else if (role === 'DRIVER') await driverApi.deleteAccount();
      showToast('Account deleted', 'info');
      logout();
      navigate('/');
    } catch (err) {
      showToast(err.message || 'Account could not be deleted.', 'error');
    }
  };

  return (
    <div className="container page-shell">
      <div className="page-header">
        <div>
          <h1>Account &amp; profile</h1>
          <p>Manage your personal details, password, and account preferences.</p>
        </div>
        <div className="row-gap">
          <span className="role-tag">{role}</span>
          {user?.status && <StatusBadge status={user.status} />}
        </div>
      </div>

      <div className="dashboard-grid">
        <div className="stack-lg">
          {role !== 'ADMIN' ? (
            <form className="card stack-md" onSubmit={handleSaveProfile}>
              <div className="row-gap">
                <User size={18} color="var(--accent)" />
                <h2 style={{ fontSize: '1.2rem' }}>Personal details</h2>
              </div>
              {error && (
                <div className="alert alert-danger"><AlertCircle size={16} /><span>{error}</span></div>
              )}
              <div className="form-grid-2">
                <div className="field">
                  <label htmlFor="prof-name" className="field-label">Full name</label>
                  <input id="prof-name" className="input" required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
                </div>
                <div className="field">
                  <label htmlFor="prof-mobile" className="field-label">Mobile (login ID)</label>
                  <input id="prof-mobile" className="input mono" value={user?.mobileNo || ''} disabled />
                </div>
              </div>
              <div className="form-grid-2">
                <div className="field">
                  <label htmlFor="prof-email" className="field-label">Email address</label>
                  <input id="prof-email" type="email" className="input" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
                </div>
                <div className="field">
                  <label htmlFor="prof-city" className="field-label">{role === 'DRIVER' ? 'Operating city' : 'Default city'}</label>
                  <input id="prof-city" className="input" required value={form.currentLoc} onChange={(e) => setForm({ ...form, currentLoc: e.target.value })} />
                </div>
              </div>
              <div className="form-grid-2">
                <div className="field">
                  <label htmlFor="prof-age" className="field-label">Age</label>
                  <input id="prof-age" type="number" min="13" max="120" className="input" required value={form.age} onChange={(e) => setForm({ ...form, age: e.target.value })} />
                </div>
                <div className="field">
                  <label htmlFor="prof-gender" className="field-label">Gender</label>
                  <select id="prof-gender" className="select" value={form.gender} onChange={(e) => setForm({ ...form, gender: e.target.value })}>
                    <option>Female</option>
                    <option>Male</option>
                    <option>Other</option>
                  </select>
                </div>
              </div>
              {role === 'DRIVER' && (
                <div className="form-grid-2">
                  <div className="field">
                    <label htmlFor="prof-upi" className="field-label">UPI settlement ID</label>
                    <input id="prof-upi" className="input mono" required value={form.upiid} onChange={(e) => setForm({ ...form, upiid: e.target.value })} />
                  </div>
                  <div className="field">
                    <label htmlFor="prof-rate" className="field-label">Rate per km (INR)</label>
                    <input id="prof-rate" type="number" min="5" className="input" value={form.pricePerKM} onChange={(e) => setForm({ ...form, pricePerKM: e.target.value })} />
                  </div>
                </div>
              )}
              <div>
                <button type="submit" className="btn btn-primary" disabled={saving}>
                  {saving ? <span className="spinner" /> : <CheckCircle2 size={16} />}
                  Save changes
                </button>
              </div>
            </form>
          ) : (
            <div className="card">
              <div className="row-gap" style={{ marginBottom: 12 }}>
                <Shield size={18} color="var(--accent)" />
                <h2 style={{ fontSize: '1.2rem' }}>Administrator account</h2>
              </div>
              <div className="detail-row"><span>Role</span><strong>ADMIN</strong></div>
              <div className="detail-row"><span>Mobile ID</span><span className="mono">{user?.mobileNo}</span></div>
            </div>
          )}

          <form className="card stack-md" onSubmit={handleChangePassword}>
            <div className="row-gap">
              <Lock size={18} color="var(--accent)" />
              <h2 style={{ fontSize: '1.2rem' }}>Change password</h2>
            </div>
            {pwError && (
              <div className="alert alert-danger"><AlertCircle size={16} /><span>{pwError}</span></div>
            )}
            <div className="field">
              <label htmlFor="pw-current" className="field-label">Current password</label>
              <input id="pw-current" type="password" className="input" required value={pwForm.currentPassword} onChange={(e) => setPwForm({ ...pwForm, currentPassword: e.target.value })} />
            </div>
            <div className="form-grid-2">
              <div className="field">
                <label htmlFor="pw-new" className="field-label">New password</label>
                <input id="pw-new" type="password" minLength={6} className="input" required value={pwForm.newPassword} onChange={(e) => setPwForm({ ...pwForm, newPassword: e.target.value })} />
              </div>
              <div className="field">
                <label htmlFor="pw-confirm" className="field-label">Confirm new password</label>
                <input id="pw-confirm" type="password" minLength={6} className="input" required value={pwForm.confirmPassword} onChange={(e) => setPwForm({ ...pwForm, confirmPassword: e.target.value })} />
              </div>
            </div>
            <div>
              <button type="submit" className="btn btn-secondary" disabled={pwSaving}>
                {pwSaving && <span className="spinner" />}
                Update password
              </button>
            </div>
          </form>
        </div>

        <aside className="stack-lg">
          {role === 'DRIVER' && user?.vehicle && (
            <section className="card">
              <h2 style={{ fontSize: '1.15rem', marginBottom: 12 }}>Registered vehicle</h2>
              <div className="detail-row"><span>Name</span><strong>{user.vehicle.name}</strong></div>
              <div className="detail-row"><span>Model</span><span>{user.vehicle.model}</span></div>
              <div className="detail-row"><span>Plate</span><span className="mono">{user.vehicle.vehicleNo}</span></div>
              <div className="detail-row"><span>Category</span><span>{user.vehicle.type}</span></div>
              <div className="detail-row"><span>Seats</span><span>{user.vehicle.capacity}</span></div>
              <div className="detail-row"><span>Status</span><StatusBadge status={user.vehicle.availableStatus} /></div>
            </section>
          )}

          {role !== 'ADMIN' && (
            <section className="card" style={{ borderColor: 'rgba(180,35,24,0.22)' }}>
              <h2 style={{ fontSize: '1.1rem', color: 'var(--danger)', marginBottom: 8 }}>Danger zone</h2>
              <p className="text-sm text-muted" style={{ marginBottom: 16 }}>
                Permanently remove this account. Accounts with active or past ride records are retained for billing integrity.
              </p>
              <button type="button" className="btn btn-danger-outline btn-sm" onClick={handleDeleteAccount}>
                <Trash2 size={15} /> Delete account
              </button>
            </section>
          )}
        </aside>
      </div>
    </div>
  );
}
