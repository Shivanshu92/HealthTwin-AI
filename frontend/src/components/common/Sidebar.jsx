import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  LayoutDashboard,
  Activity,
  LineChart,
  Brain,
  Bell,
  Users,
  ShieldCheck,
  Stethoscope,
  ChevronRight
} from 'lucide-react';

const Sidebar = () => {
  const { isPatient, isDoctor, isAdmin } = useAuth();

  const patientLinks = [
    { name: 'Dashboard', path: '/patient/dashboard', icon: LayoutDashboard },
    { name: 'Digital Twin', path: '/patient/digital-twin', icon: Activity },
    { name: 'Vitals & Monitoring', path: '/patient/monitoring', icon: LineChart },
    { name: 'AI Disease Prediction', path: '/patient/prediction', icon: Brain },
    { name: 'Health Alerts', path: '/patient/alerts', icon: Bell },
  ];

  const doctorLinks = [
    { name: 'Doctor Dashboard', path: '/doctor/dashboard', icon: LayoutDashboard },
    { name: 'Authorized Patients', path: '/doctor/patients', icon: Users },
  ];

  const adminLinks = [
    { name: 'Platform Analytics', path: '/admin/dashboard', icon: LayoutDashboard },
    { name: 'User Management', path: '/admin/users', icon: Users },
    { name: 'Audit Logs', path: '/admin/audit-logs', icon: ShieldCheck },
  ];

  let links = [];
  let roleTitle = 'Navigation';

  if (isPatient) {
    links = patientLinks;
    roleTitle = 'Patient Portal';
  } else if (isDoctor) {
    links = doctorLinks;
    roleTitle = 'Clinical Workspace';
  } else if (isAdmin) {
    links = adminLinks;
    roleTitle = 'Administration';
  }

  return (
    <aside className="w-64 bg-white border-r border-slate-200 min-h-[calc(100vh-4rem)] p-4 flex flex-col justify-between shadow-sm">
      <div className="space-y-6">
        <div>
          <span className="text-xs font-semibold uppercase tracking-wider text-slate-400 px-3">
            {roleTitle}
          </span>
          <div className="mt-3 space-y-1">
            {links.map((link) => {
              const Icon = link.icon;
              return (
                <NavLink
                  key={link.path}
                  to={link.path}
                  className={({ isActive }) =>
                    `flex items-center justify-between px-3 py-2.5 rounded-xl font-medium text-sm transition-all duration-150 ${
                      isActive
                        ? 'bg-teal-50 text-teal-700 font-semibold shadow-sm border border-teal-100'
                        : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900'
                    }`
                  }
                >
                  <div className="flex items-center space-x-3">
                    <Icon className="w-4 h-4 flex-shrink-0" />
                    <span>{link.name}</span>
                  </div>
                  <ChevronRight className="w-3.5 h-3.5 opacity-40" />
                </NavLink>
              );
            })}
          </div>
        </div>
      </div>

      <div className="pt-4 border-t border-slate-100 text-center">
        <p className="text-xs text-slate-400 font-mono">
          HealthTwin AI v1.0.0
        </p>
      </div>
    </aside>
  );
};

export default Sidebar;
