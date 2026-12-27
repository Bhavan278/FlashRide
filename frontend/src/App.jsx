import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { ThemeProvider } from './context/ThemeContext';
import { ToastProvider } from './context/ToastContext';
import { Navbar } from './components/Navbar';
import { Footer } from './components/Footer';
import { ProtectedRoute } from './components/ProtectedRoute';
import { LandingPage } from './pages/LandingPage';
import { AuthPage } from './pages/AuthPage';
import { CustomerDashboard } from './pages/CustomerDashboard';
import { BookRidePage } from './pages/BookRidePage';
import { RideTrackingPage } from './pages/RideTrackingPage';
import { RideHistoryPage } from './pages/RideHistoryPage';
import { ProfilePage } from './pages/ProfilePage';
import { DriverDashboard } from './pages/DriverDashboard';
import { AdminDashboard } from './pages/AdminDashboard';
import { NotFoundPage } from './pages/NotFoundPage';

export default function App() {
  return (
    <ThemeProvider>
      <ToastProvider>
        <AuthProvider>
          <BrowserRouter>
            <div className="app-shell">
              <Navbar />
              <main className="app-main">
                <Routes>
                  <Route path="/" element={<LandingPage />} />
                  <Route path="/login" element={<AuthPage key="login" initialMode="login" />} />
                  <Route path="/register" element={<AuthPage key="register" initialMode="register" />} />

                  <Route
                    path="/dashboard"
                    element={
                      <ProtectedRoute roles={['CUSTOMER']}>
                        <CustomerDashboard />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/book"
                    element={
                      <ProtectedRoute roles={['CUSTOMER']}>
                        <BookRidePage />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/history"
                    element={
                      <ProtectedRoute roles={['CUSTOMER']}>
                        <RideHistoryPage />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/rides/:id"
                    element={
                      <ProtectedRoute roles={['CUSTOMER', 'DRIVER', 'ADMIN']}>
                        <RideTrackingPage />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/driver"
                    element={
                      <ProtectedRoute roles={['DRIVER']}>
                        <DriverDashboard />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/admin"
                    element={
                      <ProtectedRoute roles={['ADMIN']}>
                        <AdminDashboard />
                      </ProtectedRoute>
                    }
                  />
                  <Route
                    path="/profile"
                    element={
                      <ProtectedRoute roles={['CUSTOMER', 'DRIVER', 'ADMIN']}>
                        <ProfilePage />
                      </ProtectedRoute>
                    }
                  />
                  <Route path="*" element={<NotFoundPage />} />
                </Routes>
              </main>
              <Footer />
            </div>
          </BrowserRouter>
        </AuthProvider>
      </ToastProvider>
    </ThemeProvider>
  );
}
