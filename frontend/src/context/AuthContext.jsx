import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import {
  authApi,
  clearStoredSession,
  getStoredToken,
  getStoredUser,
  onUnauthorized,
  setStoredSession,
} from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => getStoredUser());
  const [token, setToken] = useState(() => getStoredToken());
  const [loading, setLoading] = useState(() => Boolean(getStoredToken()));

  const logout = useCallback(() => {
    clearStoredSession();
    setToken(null);
    setUser(null);
  }, []);

  const refreshUser = useCallback(async () => {
    if (!getStoredToken()) {
      setLoading(false);
      return null;
    }
    try {
      const res = await authApi.me();
      const me = res?.data;
      if (me) {
        setUser(me);
        setStoredSession(getStoredToken(), me);
      }
      return me;
    } catch {
      logout();
      return null;
    } finally {
      setLoading(false);
    }
  }, [logout]);

  useEffect(() => {
    onUnauthorized(() => {
      setToken(null);
      setUser(null);
    });
    if (getStoredToken()) {
      refreshUser();
    } else {
      setLoading(false);
    }
  }, [refreshUser]);

  const login = useCallback(async (mobileNo, password) => {
    const res = await authApi.login(mobileNo, password);
    const data = res?.data;
    if (!data?.token) {
      throw new Error('Authentication succeeded without a valid token.');
    }
    setStoredSession(data.token, data);
    setToken(data.token);
    setUser(data);
    try {
      const meRes = await authApi.me();
      if (meRes?.data) {
        setUser(meRes.data);
        setStoredSession(data.token, meRes.data);
        return meRes.data;
      }
    } catch {
      // Fall back to login payload if /auth/me fails transiently
    }
    return data;
  }, []);

  const registerCustomer = useCallback(async (payload) => {
    return authApi.registerCustomer(payload);
  }, []);

  const registerDriver = useCallback(async (payload) => {
    return authApi.registerDriver(payload);
  }, []);

  const value = {
    user,
    token,
    loading,
    isAuthenticated: Boolean(token && user),
    role: user?.role?.toUpperCase() || null,
    login,
    logout,
    refreshUser,
    registerCustomer,
    registerDriver,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
