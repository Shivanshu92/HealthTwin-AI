import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import AcademicDisclaimerBanner from './components/common/AcademicDisclaimerBanner';
import Navbar from './components/common/Navbar';
import Sidebar from './components/common/Sidebar';

// Public Pages
import LandingPage from './pages/LandingPage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import AboutPage from './pages/AboutPage';

// Patient Pages
import PatientDashboard from './pages/patient/PatientDashboard';
import DigitalTwinPage from './pages/patient/DigitalTwinPage';
import HealthMonitoringPage from './pages/patient/HealthMonitoringPage';
import DiseasePredictionPage from './pages/patient/DiseasePredictionPage';
import AlertsPage from './pages/patient/AlertsPage';

// Doctor Pages
import DoctorDashboard from './pages/doctor/DoctorDashboard';
import PatientDetailView from './pages/doctor/PatientDetailView';

// Admin Pages
import AdminDashboard from './pages/admin/AdminDashboard';

// Protected Route Wrapper
const ProtectedRoute = ({ children, allowedRoles }) => {
  const { user, isAuthenticated, loading } = useAuth();

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[60vh]">
        <div className="w-8 h-8 border-4 border-teal-500 border-t-transparent rounded-full animate-spin" />
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    // Redirect according to actual role
    if (user.role === 'ROLE_PATIENT') return <Navigate to="/patient/dashboard" replace />;
    if (user.role === 'ROLE_DOCTOR') return <Navigate to="/doctor/dashboard" replace />;
    if (user.role === 'ROLE_ADMIN') return <Navigate to="/admin/dashboard" replace />;
    return <Navigate to="/" replace />;
  }

  return children;
};

// Main App Layout
const AppLayout = ({ children, showSidebar = true }) => {
  const { isAuthenticated } = useAuth();

  return (
    <div className="min-h-screen flex flex-col bg-slate-50">
      <AcademicDisclaimerBanner />
      <Navbar />
      <div className="flex-1 flex">
        {isAuthenticated && showSidebar && <Sidebar />}
        <main className={`flex-1 p-4 sm:p-6 lg:p-8 ${isAuthenticated && showSidebar ? 'max-w-7xl' : ''}`}>
          {children}
        </main>
      </div>
    </div>
  );
};

function App() {
  return (
    <AuthProvider>
      <Router>
        <Routes>
          {/* Public Routes */}
          <Route
            path="/"
            element={
              <AppLayout showSidebar={false}>
                <LandingPage />
              </AppLayout>
            }
          />
          <Route
            path="/login"
            element={
              <AppLayout showSidebar={false}>
                <LoginPage />
              </AppLayout>
            }
          />
          <Route
            path="/register"
            element={
              <AppLayout showSidebar={false}>
                <RegisterPage />
              </AppLayout>
            }
          />
          <Route
            path="/about"
            element={
              <AppLayout showSidebar={false}>
                <AboutPage />
              </AppLayout>
            }
          />

          {/* Patient Routes */}
          <Route
            path="/patient/dashboard"
            element={
              <ProtectedRoute allowedRoles={['ROLE_PATIENT']}>
                <AppLayout>
                  <PatientDashboard />
                </AppLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/patient/digital-twin"
            element={
              <ProtectedRoute allowedRoles={['ROLE_PATIENT']}>
                <AppLayout>
                  <DigitalTwinPage />
                </AppLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/patient/monitoring"
            element={
              <ProtectedRoute allowedRoles={['ROLE_PATIENT']}>
                <AppLayout>
                  <HealthMonitoringPage />
                </AppLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/patient/prediction"
            element={
              <ProtectedRoute allowedRoles={['ROLE_PATIENT']}>
                <AppLayout>
                  <DiseasePredictionPage />
                </AppLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/patient/alerts"
            element={
              <ProtectedRoute allowedRoles={['ROLE_PATIENT']}>
                <AppLayout>
                  <AlertsPage />
                </AppLayout>
              </ProtectedRoute>
            }
          />

          {/* Doctor Routes */}
          <Route
            path="/doctor/dashboard"
            element={
              <ProtectedRoute allowedRoles={['ROLE_DOCTOR', 'ROLE_ADMIN']}>
                <AppLayout>
                  <DoctorDashboard />
                </AppLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/doctor/patients"
            element={
              <ProtectedRoute allowedRoles={['ROLE_DOCTOR', 'ROLE_ADMIN']}>
                <AppLayout>
                  <DoctorDashboard />
                </AppLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/doctor/patient/:id"
            element={
              <ProtectedRoute allowedRoles={['ROLE_DOCTOR', 'ROLE_ADMIN']}>
                <AppLayout>
                  <PatientDetailView />
                </AppLayout>
              </ProtectedRoute>
            }
          />

          {/* Admin Routes */}
          <Route
            path="/admin/dashboard"
            element={
              <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
                <AppLayout>
                  <AdminDashboard />
                </AppLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/users"
            element={
              <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
                <AppLayout>
                  <AdminDashboard />
                </AppLayout>
              </ProtectedRoute>
            }
          />
          <Route
            path="/admin/audit-logs"
            element={
              <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
                <AppLayout>
                  <AdminDashboard />
                </AppLayout>
              </ProtectedRoute>
            }
          />

          {/* Fallback Catch-all */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </Router>
    </AuthProvider>
  );
}

export default App;
