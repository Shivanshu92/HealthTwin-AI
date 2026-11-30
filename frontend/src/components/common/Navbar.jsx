import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { Activity, ShieldCheck, UserCheck, Stethoscope, LogOut, User } from 'lucide-react';

const Navbar = () => {
  const { user, isAuthenticated, isPatient, isDoctor, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const getRoleBadge = () => {
    if (isAdmin) {
      return (
        <span className="inline-flex items-center gap-1 bg-purple-100 text-purple-700 text-xs px-2.5 py-0.5 rounded-full font-medium border border-purple-200">
          <ShieldCheck className="w-3 h-3" /> Admin
        </span>
      );
    }
    if (isDoctor) {
      return (
        <span className="inline-flex items-center gap-1 bg-blue-100 text-blue-700 text-xs px-2.5 py-0.5 rounded-full font-medium border border-blue-200">
          <Stethoscope className="w-3 h-3" /> Doctor
        </span>
      );
    }
    return (
      <span className="inline-flex items-center gap-1 bg-teal-100 text-teal-800 text-xs px-2.5 py-0.5 rounded-full font-medium border border-teal-200">
        <UserCheck className="w-3 h-3" /> Patient
      </span>
    );
  };

  return (
    <nav className="bg-white border-b border-slate-200 sticky top-0 z-40 shadow-sm">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between h-16">
          <div className="flex items-center">
            <Link to="/" className="flex items-center space-x-2">
              <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-teal-600 to-cyan-500 flex items-center justify-center text-white shadow-md shadow-teal-500/20">
                <Activity className="w-6 h-6" />
              </div>
              <div>
                <span className="text-xl font-bold bg-gradient-to-r from-teal-700 to-cyan-600 bg-clip-text text-transparent">
                  HealthTwin AI
                </span>
                <span className="hidden sm:inline-block ml-2 text-xs bg-slate-100 text-slate-600 font-mono px-2 py-0.5 rounded border border-slate-200">
                  Digital Twin v1.0
                </span>
              </div>
            </Link>
          </div>

          <div className="flex items-center space-x-4">
            {isAuthenticated ? (
              <div className="flex items-center space-x-3">
                <div className="hidden sm:flex flex-col items-end">
                  <span className="text-sm font-semibold text-slate-800">{user.fullName}</span>
                  <div className="flex items-center gap-1 mt-0.5">{getRoleBadge()}</div>
                </div>
                <div className="w-9 h-9 rounded-full bg-slate-100 border border-slate-200 flex items-center justify-center text-slate-600 font-bold">
                  {user.fullName ? user.fullName.charAt(0).toUpperCase() : <User className="w-4 h-4" />}
                </div>
                <button
                  onClick={handleLogout}
                  className="inline-flex items-center gap-1 text-sm text-slate-500 hover:text-rose-600 p-2 rounded-lg hover:bg-rose-50 transition-colors"
                  title="Sign out"
                >
                  <LogOut className="w-4 h-4" />
                  <span className="hidden sm:inline">Sign out</span>
                </button>
              </div>
            ) : (
              <div className="flex items-center space-x-3">
                <Link
                  to="/about"
                  className="text-sm font-medium text-slate-600 hover:text-teal-700 px-3 py-2 rounded-lg transition-colors"
                >
                  About
                </Link>
                <Link
                  to="/login"
                  className="text-sm font-medium text-slate-700 hover:text-teal-700 px-3 py-2 rounded-lg transition-colors"
                >
                  Sign In
                </Link>
                <Link
                  to="/register"
                  className="text-sm font-medium bg-teal-600 hover:bg-teal-700 text-white px-4 py-2 rounded-lg shadow-sm shadow-teal-600/30 transition-all hover:shadow"
                >
                  Register
                </Link>
              </div>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
