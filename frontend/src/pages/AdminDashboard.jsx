import { useCallback, useEffect, useState } from 'react';
import {
  Area,
  AreaChart,
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { Car, CreditCard, RefreshCw, Route, Users } from 'lucide-react';
import { adminApi } from '../api/client';
import { useToast } from '../context/ToastContext';
import { StatusBadge, formatCurrency, formatDate } from '../components/StatusBadge';

const TABS = ['overview', 'drivers', 'customers', 'vehicles', 'bookings', 'payments', 'users'];
const PIE_COLORS = ['#f0ab1c', '#0f141a', '#137a52', '#1d5fa7', '#b42318'];

export function AdminDashboard() {
  const { showToast } = useToast();
  const [tab, setTab] = useState('overview');
  const [loading, setLoading] = useState(true);
  const [stats, setStats] = useState(null);
  const [drivers, setDrivers] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [vehicles, setVehicles] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [payments, setPayments] = useState([]);
  const [users, setUsers] = useState([]);

  const loadAll = useCallback(async () => {
    setLoading(true);
    const [s, d, c, v, b, p, u] = await Promise.allSettled([
      adminApi.getStats(),
      adminApi.getDrivers(),
      adminApi.getCustomers(),
      adminApi.getVehicles(),
      adminApi.getBookings(),
      adminApi.getPayments(),
      adminApi.getUsers(),
    ]);
    if (s.status === 'fulfilled') setStats(s.value?.data || null);
    if (d.status === 'fulfilled') setDrivers(d.value?.data || []);
    if (c.status === 'fulfilled') setCustomers(c.value?.data || []);
    if (v.status === 'fulfilled') setVehicles(v.value?.data || []);
    if (b.status === 'fulfilled') setBookings(b.value?.data || []);
    if (p.status === 'fulfilled') setPayments(p.value?.data || []);
    if (u.status === 'fulfilled') setUsers(u.value?.data || []);
    setLoading(false);
  }, []);

  useEffect(() => {
    loadAll();
  }, [loadAll]);

  const handleDriverStatus = async (driverId, status) => {
    try {
      await adminApi.updateDriverStatus(driverId, status);
      showToast(`Driver #${driverId} marked ${status}`, 'success');
      await loadAll();
    } catch (err) {
      showToast(err.message || 'Unable to update driver status', 'error');
    }
  };

  const statusChartData = stats?.bookingsByStatus
    ? Object.entries(stats.bookingsByStatus).map(([name, value]) => ({
        name: name.replace(/_/g, ' '),
        value,
      }))
    : [];

  const paymentChartData = stats?.revenueByPaymentType
    ? Object.entries(stats.revenueByPaymentType).map(([name, value]) => ({ name, value }))
    : [];

  const vehicleTypeData = stats?.ridesByVehicleType
    ? Object.entries(stats.ridesByVehicleType).map(([name, value]) => ({ name, value }))
    : [];

  return (
    <div className="container page-shell">
      <div className="page-header">
        <div>
          <h1>Operations dashboard</h1>
          <p>Live platform metrics, fleet controls, and transaction records from the Flash Ride database.</p>
        </div>
        <button type="button" className="btn btn-secondary btn-sm" onClick={loadAll}>
          <RefreshCw size={15} /> Refresh data
        </button>
      </div>

      <div className="kpi-grid">
        <div className="kpi-card">
          <div className="kpi-label"><span>Total revenue</span><CreditCard size={16} /></div>
          <div className="kpi-value">{loading ? '—' : formatCurrency(stats?.totalRevenue)}</div>
          <div className="kpi-meta">{formatCurrency(stats?.totalPenalties)} cancellation penalties</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label"><span>Total rides</span><Route size={16} /></div>
          <div className="kpi-value">{loading ? '—' : stats?.totalBookings ?? 0}</div>
          <div className="kpi-meta">{stats?.completedBookings || 0} completed · {stats?.activeBookings || 0} active</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label"><span>Registered users</span><Users size={16} /></div>
          <div className="kpi-value">{loading ? '—' : stats?.totalUsers ?? 0}</div>
          <div className="kpi-meta">{stats?.totalCustomers || 0} riders · {stats?.totalDrivers || 0} drivers</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label"><span>Fleet availability</span><Car size={16} /></div>
          <div className="kpi-value">{loading ? '—' : `${stats?.availableVehicles || 0}/${stats?.totalVehicles || 0}`}</div>
          <div className="kpi-meta">{stats?.blockedDrivers || 0} blocked driver(s)</div>
        </div>
      </div>

      <div className="tabs" role="tablist">
        {TABS.map((t) => (
          <button
            key={t}
            type="button"
            role="tab"
            aria-selected={tab === t}
            className={`tab-btn${tab === t ? ' active' : ''}`}
            onClick={() => setTab(t)}
          >
            {t.charAt(0).toUpperCase() + t.slice(1)}
          </button>
        ))}
      </div>

      {tab === 'overview' && (
        <div className="stack-lg">
          <div className="charts-grid">
            <section className="card">
              <h2 style={{ fontSize: '1.1rem', marginBottom: 16 }}>Revenue trend</h2>
              <div style={{ width: '100%', height: 260 }}>
                <ResponsiveContainer>
                  <AreaChart data={stats?.revenueTrend || []}>
                    <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
                    <XAxis dataKey="date" tick={{ fill: 'var(--ink-muted)', fontSize: 12 }} />
                    <YAxis tick={{ fill: 'var(--ink-muted)', fontSize: 12 }} />
                    <Tooltip
                      contentStyle={{ background: 'var(--surface)', border: '1px solid var(--border-strong)', borderRadius: 10 }}
                    />
                    <Area type="monotone" dataKey="revenue" stroke="#c87f00" fill="rgba(240,171,28,0.22)" strokeWidth={2.5} />
                  </AreaChart>
                </ResponsiveContainer>
              </div>
            </section>

            <section className="card">
              <h2 style={{ fontSize: '1.1rem', marginBottom: 16 }}>Bookings by status</h2>
              <div style={{ width: '100%', height: 260 }}>
                <ResponsiveContainer>
                  <BarChart data={statusChartData}>
                    <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
                    <XAxis dataKey="name" tick={{ fill: 'var(--ink-muted)', fontSize: 11 }} />
                    <YAxis allowDecimals={false} tick={{ fill: 'var(--ink-muted)', fontSize: 12 }} />
                    <Tooltip
                      contentStyle={{ background: 'var(--surface)', border: '1px solid var(--border-strong)', borderRadius: 10 }}
                    />
                    <Bar dataKey="value" fill="#f0ab1c" radius={[6, 6, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </section>
          </div>

          <div className="charts-grid">
            <section className="card">
              <h2 style={{ fontSize: '1.1rem', marginBottom: 16 }}>Revenue by payment method</h2>
              <div style={{ width: '100%', height: 240 }}>
                <ResponsiveContainer>
                  <PieChart>
                    <Pie data={paymentChartData} dataKey="value" nameKey="name" cx="50%" cy="50%" innerRadius={55} outerRadius={90} paddingAngle={3}>
                      {paymentChartData.map((_, i) => (
                        <Cell key={i} fill={PIE_COLORS[i % PIE_COLORS.length]} />
                      ))}
                    </Pie>
                    <Tooltip
                      formatter={(val) => formatCurrency(val)}
                      contentStyle={{ background: 'var(--surface)', border: '1px solid var(--border-strong)', borderRadius: 10 }}
                    />
                    <Legend
                      formatter={(value) => {
                        const entry = paymentChartData.find((p) => p.name === value);
                        return `${value} (${formatCurrency(entry?.value || 0)})`;
                      }}
                    />
                  </PieChart>
                </ResponsiveContainer>
              </div>
            </section>

            <section className="card">
              <h2 style={{ fontSize: '1.1rem', marginBottom: 16 }}>Rides by vehicle class</h2>
              <div style={{ width: '100%', height: 240 }}>
                <ResponsiveContainer>
                  <BarChart data={vehicleTypeData} layout="vertical">
                    <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
                    <XAxis type="number" allowDecimals={false} tick={{ fill: 'var(--ink-muted)', fontSize: 12 }} />
                    <YAxis dataKey="name" type="category" width={72} tick={{ fill: 'var(--ink-muted)', fontSize: 12 }} />
                    <Tooltip contentStyle={{ background: 'var(--surface)', border: '1px solid var(--border-strong)', borderRadius: 10 }} />
                    <Bar dataKey="value" fill="#137a52" radius={[0, 6, 6, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </section>
          </div>
        </div>
      )}

      {tab === 'drivers' && (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th>Driver</th>
                <th>Mobile</th>
                <th>Vehicle</th>
                <th>City</th>
                <th>Rate</th>
                <th>Status</th>
                <th>Controls</th>
              </tr>
            </thead>
            <tbody>
              {drivers.map((d) => (
                <tr key={d.id}>
                  <td>
                    <strong style={{ color: 'var(--ink)' }}>{d.name}</strong>
                    <div className="text-xs text-muted">{d.email}</div>
                  </td>
                  <td className="mono">{d.mobileNo}</td>
                  <td>
                    <div>{d.vehicleName || '—'}</div>
                    <span className="mono text-xs text-muted">{d.vehicleNo} · {d.vehicleType}</span>
                  </td>
                  <td>{d.vehicleCity || '—'}</td>
                  <td className="mono">{d.pricePerKM ? formatCurrency(d.pricePerKM) + '/km' : '—'}</td>
                  <td><StatusBadge status={d.status} /></td>
                  <td>
                    <div className="row-gap" style={{ gap: 6 }}>
                      {String(d.status).toUpperCase() !== 'AVAILABLE' && (
                        <button type="button" className="btn btn-secondary btn-sm" onClick={() => handleDriverStatus(d.id, 'AVAILABLE')}>
                          Activate
                        </button>
                      )}
                      {String(d.status).toUpperCase() !== 'BLOCKED' && (
                        <button type="button" className="btn btn-danger-outline btn-sm" onClick={() => handleDriverStatus(d.id, 'BLOCKED')}>
                          Block
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'customers' && (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr><th>ID</th><th>Name</th><th>Mobile</th><th>Email</th><th>City</th><th>Penalties</th><th>Active Ride</th></tr>
            </thead>
            <tbody>
              {customers.map((c) => (
                <tr key={c.id}>
                  <td className="mono">#{c.id}</td>
                  <td><strong style={{ color: 'var(--ink)' }}>{c.name}</strong></td>
                  <td className="mono">{c.mobileNo}</td>
                  <td>{c.emailId}</td>
                  <td>{c.currentLoc}</td>
                  <td className="mono">{c.penaltyCount || 0}</td>
                  <td><StatusBadge status={c.bookingflag ? 'BOOKED' : 'AVAILABLE'} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'vehicles' && (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr><th>Plate</th><th>Name</th><th>Type</th><th>Model</th><th>City</th><th>Rate</th><th>Status</th></tr>
            </thead>
            <tbody>
              {vehicles.map((v) => (
                <tr key={v.id}>
                  <td className="mono" style={{ fontWeight: 600 }}>{v.vehicleNo}</td>
                  <td>{v.name}</td>
                  <td>{v.type}</td>
                  <td>{v.model}</td>
                  <td>{v.currentCity}</td>
                  <td className="mono">{formatCurrency(v.pricePerKM)}/km</td>
                  <td><StatusBadge status={v.availableStatus} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'bookings' && (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr><th>ID</th><th>Customer</th><th>Driver</th><th>Route</th><th>Date</th><th>Fare</th><th>Status</th><th>Payment</th></tr>
            </thead>
            <tbody>
              {bookings.map((b) => (
                <tr key={b.id}>
                  <td className="mono">#{b.id}</td>
                  <td>{b.customerName}</td>
                  <td>{b.driverName || '—'}</td>
                  <td>{b.sourceLoc} → {b.destinationLoc}</td>
                  <td>{formatDate(b.bookingDate)}</td>
                  <td className="mono">{formatCurrency(b.fare)}</td>
                  <td><StatusBadge status={b.bookingStatus} /></td>
                  <td><StatusBadge status={b.paymentStatus} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'payments' && (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr><th>Receipt</th><th>Booking</th><th>Customer</th><th>Driver</th><th>Method</th><th>Amount</th><th>Penalty</th><th>Date</th></tr>
            </thead>
            <tbody>
              {payments.map((p) => (
                <tr key={p.id}>
                  <td className="mono">#{p.id}</td>
                  <td className="mono">#{p.bookingId}</td>
                  <td>{p.customerName}</td>
                  <td>{p.driverName || '—'}</td>
                  <td>{p.paymentType}</td>
                  <td className="mono" style={{ fontWeight: 600 }}>{formatCurrency(p.amount)}</td>
                  <td className="mono">{formatCurrency(p.penaltyAmount)}</td>
                  <td>{formatDate(p.paymentDate)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'users' && (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr><th>ID</th><th>Mobile No</th><th>Role</th></tr>
            </thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id}>
                  <td className="mono">#{u.id}</td>
                  <td className="mono">{u.mobileNo}</td>
                  <td><span className="role-tag">{u.role}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
