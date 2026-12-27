const API_BASE = (import.meta.env.VITE_API_BASE_URL || '/api').replace(/\/$/, '');
const TOKEN_KEY = 'flashride_token';
const USER_KEY = 'flashride_user';

export function getStoredToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function setStoredSession(token, user) {
  if (token) localStorage.setItem(TOKEN_KEY, token);
  if (user) localStorage.setItem(USER_KEY, JSON.stringify(user));
}

export function clearStoredSession() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

export function getStoredUser() {
  try {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

let unauthorizedHandler = null;
export function onUnauthorized(cb) {
  unauthorizedHandler = cb;
}

export class ApiError extends Error {
  constructor(message, status, fieldErrors = null) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function request(path, options = {}) {
  const token = getStoredToken();
  const headers = {
    Accept: 'application/json',
    ...(options.body ? { 'Content-Type': 'application/json' } : {}),
    ...(options.headers || {}),
  };

  if (token && !options.skipAuth) {
    headers.Authorization = `Bearer ${token}`;
  }

  let response;
  try {
    response = await fetch(`${API_BASE}${path}`, {
      ...options,
      headers,
      body: options.body ? JSON.stringify(options.body) : undefined,
    });
  } catch {
    throw new ApiError('Unable to reach Flash Ride server. Check that the backend is running.', 0);
  }

  let payload = null;
  const contentType = response.headers.get('content-type') || '';
  if (contentType.includes('application/json')) {
    try {
      payload = await response.json();
    } catch {
      payload = null;
    }
  }

  if (response.status === 401 && !options.skipAuth && !path.startsWith('/auth/login')) {
    clearStoredSession();
    if (unauthorizedHandler) unauthorizedHandler();
  }

  if (!response.ok) {
    const message =
      payload?.message ||
      (response.status === 401
        ? 'Your session has expired. Please sign in again.'
        : response.status === 403
          ? 'You do not have permission to perform this action.'
          : `Request failed (${response.status})`);
    const fieldErrors =
      payload?.data && typeof payload.data === 'object' && !Array.isArray(payload.data)
        ? payload.data
        : null;
    throw new ApiError(message, response.status, fieldErrors);
  }

  return payload;
}

export const authApi = {
  login: (mobileNo, password) =>
    request('/auth/login', {
      method: 'POST',
      skipAuth: true,
      body: { mobileNo: Number(mobileNo), password },
    }),
  registerCustomer: (data) =>
    request('/auth/register/customer', {
      method: 'POST',
      skipAuth: true,
      body: data,
    }),
  registerDriver: (data) =>
    request('/auth/register/driver', {
      method: 'POST',
      skipAuth: true,
      body: data,
    }),
  me: () => request('/auth/me'),
  changePassword: (currentPassword, newPassword) =>
    request('/auth/change-password', {
      method: 'PUT',
      body: { currentPassword, newPassword },
    }),
};

export const customerApi = {
  getProfile: () => request('/customer/profile'),
  updateProfile: (data) => request('/customer/profile', { method: 'PUT', body: data }),
  deleteAccount: () => request('/customer/deletecustomer', { method: 'DELETE' }),
  findAvailableVehicles: (source, destination) => {
    const params = new URLSearchParams({ destination });
    if (source) params.set('source', source);
    return request(`/customer/seeavailableVehicles?${params.toString()}`);
  },
  getActiveBooking: () => request('/customer/active-booking'),
  getBookings: () => request('/customer/bookings'),
  cancelBooking: (bookingId) =>
    request(`/customer/bookings/${bookingId}/cancel`, { method: 'POST' }),
};

export const bookingApi = {
  bookVehicle: (payload) => request('/bookVehicle', { method: 'POST', body: payload }),
  getById: (id) => request(`/bookings/${id}`),
};

export const driverApi = {
  getProfile: () => request('/driver/profile'),
  updateProfile: (data) => request('/driver/profile', { method: 'PUT', body: data }),
  updateStatus: (status) =>
    request(`/driver/status?status=${encodeURIComponent(status)}`, { method: 'PUT' }),
  updateLocation: (latitude, longitude) =>
    request(
      `/driver/updatedrivervehicleloc?latitude=${encodeURIComponent(latitude)}&longitude=${encodeURIComponent(longitude)}`,
      { method: 'PUT' }
    ),
  getBookings: () => request('/driver/bookings'),
  getEarnings: () => request('/driver/earnings'),
  acceptRide: (bookingId) =>
    request(`/driver/bookings/${bookingId}/accept`, { method: 'PUT' }),
  startRide: (bookingId) =>
    request(`/driver/bookings/${bookingId}/start`, { method: 'PUT' }),
  completeRide: (bookingId, paymentType) =>
    request(
      `/driver/completeride?bookingId=${encodeURIComponent(bookingId)}&paymentType=${encodeURIComponent(paymentType)}`,
      { method: 'PUT' }
    ),
  cancelBooking: (bookingId) =>
    request(`/driver/bookings/${bookingId}/cancel`, { method: 'POST' }),
  deleteAccount: () => request('/driver/deletedriver', { method: 'DELETE' }),
};

export const paymentApi = {
  getMyPayments: () => request('/payments/my'),
  getByBooking: (bookingId) => request(`/payments/booking/${bookingId}`),
};

export const vehicleApi = {
  getCategories: () => request('/vehicles/categories', { skipAuth: true }),
  getPublicFleet: (city = '') =>
    request(`/vehicles/public${city ? `?city=${encodeURIComponent(city)}` : ''}`, {
      skipAuth: true,
    }),
};

export const locationApi = {
  search: (query) =>
    request(`/locations/search?q=${encodeURIComponent(query || '')}`, { skipAuth: true }),
  health: () => request('/health', { skipAuth: true }),
};

export const adminApi = {
  getStats: () => request('/admin/stats'),
  getUsers: () => request('/admin/users'),
  getCustomers: () => request('/admin/customers'),
  getDrivers: () => request('/admin/drivers'),
  updateDriverStatus: (driverId, status) =>
    request(`/admin/drivers/${driverId}/status?status=${encodeURIComponent(status)}`, {
      method: 'PUT',
    }),
  getVehicles: () => request('/admin/vehicles'),
  getBookings: () => request('/admin/bookings'),
  getPayments: () => request('/admin/payments'),
};
