import React, { useEffect, useState } from 'react';
import axiosClient from '../../api/axiosClient';
import { getApiErrorMessage } from '../../api/errorMessage';
import {
  ShieldCheck,
  Users,
  Activity,
  Brain,
  AlertTriangle,
  Lock,
  Unlock,
  CheckCircle,
  FileText,
  Clock,
  Filter
} from 'lucide-react';

const AdminDashboard = () => {
  const [stats, setStats] = useState(null);
  const [users, setUsers] = useState([]);
  const [auditLogs, setAuditLogs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [actionMsg, setActionMsg] = useState('');
  const [errorMsg, setErrorMsg] = useState('');
  const [patients, setPatients] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [roleSelections, setRoleSelections] = useState({});
  const [roleUpdatingUserId, setRoleUpdatingUserId] = useState(null);
  const [assignmentDoctorId, setAssignmentDoctorId] = useState('');
  const [assignmentPatientId, setAssignmentPatientId] = useState('');
  const [assignmentLoading, setAssignmentLoading] = useState(false);
  const [doctorForm, setDoctorForm] = useState({
    fullName: '',
    email: '',
    password: '',
    specialization: '',
    licenseNumber: '',
    hospitalAffiliation: '',
  });
  const [doctorLoading, setDoctorLoading] = useState(false);

  useEffect(() => {
    fetchAdminData();
  }, []);

  const fetchAdminData = async () => {
    try {
      setLoading(true);
      const [statsRes, usersRes, logsRes, patientsRes, doctorsRes] = await Promise.all([
        axiosClient.get('/admin/stats'),
        axiosClient.get('/admin/users'),
        axiosClient.get('/admin/audit-logs'),
        axiosClient.get('/admin/patients'),
        axiosClient.get('/admin/doctors'),
      ]);
      setStats(statsRes.data);
      setUsers(usersRes.data || []);
      setAuditLogs(logsRes.data || []);
      setPatients(patientsRes.data || []);
      setDoctors(doctorsRes.data || []);
      setErrorMsg('');
    } catch (err) {
      setErrorMsg(getApiErrorMessage(err, 'Unable to load administrator data.'));
    } finally {
      setLoading(false);
    }
  };

  const handleToggleUser = async (userId, currentEnabled) => {
    try {
      await axiosClient.patch(`/admin/users/${userId}/status?enabled=${!currentEnabled}`);
      setActionMsg(`User status updated to ${!currentEnabled ? 'ACTIVE' : 'DEACTIVATED'}`);
      const updatedUsers = await axiosClient.get('/admin/users');
      setUsers(updatedUsers.data || []);
      const updatedLogs = await axiosClient.get('/admin/audit-logs');
      setAuditLogs(updatedLogs.data || []);
    } catch (err) {
      setErrorMsg(getApiErrorMessage(err, 'Unable to update the user status.'));
    }
  };

  const handleUpdateUserRole = async (userId, currentRole) => {
    const selectedRole = roleSelections[userId] || currentRole;
    if (selectedRole === currentRole) return;

    try {
      setRoleUpdatingUserId(userId);
      await axiosClient.patch(`/admin/users/${userId}/role`, null, {
        params: { role: selectedRole },
      });
      setRoleSelections((current) => {
        const next = { ...current };
        delete next[userId];
        return next;
      });
      setActionMsg(`User role updated to ${selectedRole.replace('ROLE_', '')}.`);
      setErrorMsg('');
      await fetchAdminData();
    } catch (err) {
      setErrorMsg(getApiErrorMessage(err, 'Unable to update the user role.'));
    } finally {
      setRoleUpdatingUserId(null);
    }
  };

  const handleAssign = async (event) => {
    event.preventDefault();
    if (!assignmentDoctorId || !assignmentPatientId) return;
    try {
      setAssignmentLoading(true);
      await axiosClient.post('/admin/assign', null, {
        params: { doctorId: assignmentDoctorId, patientId: assignmentPatientId },
      });
      setActionMsg('Patient assigned to doctor successfully.');
      setErrorMsg('');
    } catch (err) {
      setErrorMsg(getApiErrorMessage(err, 'Unable to assign patient.'));
    } finally {
      setAssignmentLoading(false);
    }
  };

  const handleDoctorProvision = async (event) => {
    event.preventDefault();
    try {
      setDoctorLoading(true);
      await axiosClient.post('/admin/doctors/register', {
        role: 'ROLE_DOCTOR',
        fullName: doctorForm.fullName,
        email: doctorForm.email,
        password: doctorForm.password,
        specialization: doctorForm.specialization,
        licenseNumber: doctorForm.licenseNumber,
        hospitalAffiliation: doctorForm.hospitalAffiliation,
      });
      setActionMsg('Doctor account provisioned successfully.');
      setDoctorForm({ fullName: '', email: '', password: '', specialization: '', licenseNumber: '', hospitalAffiliation: '' });
      setErrorMsg('');
      await fetchAdminData();
    } catch (err) {
      setErrorMsg(getApiErrorMessage(err, 'Unable to provision doctor account.'));
    } finally {
      setDoctorLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[60vh]">
        <div className="w-8 h-8 border-4 border-purple-500 border-t-transparent rounded-full animate-spin" />
      </div>
    );
  }

  if (errorMsg && !stats) {
    return (
      <div className="rounded-3xl border border-rose-200 bg-rose-50 p-6 text-sm text-rose-700">
        {errorMsg}
        <button type="button" onClick={fetchAdminData} className="ml-3 font-bold underline">Retry</button>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="bg-gradient-to-r from-purple-800 via-indigo-900 to-slate-950 rounded-3xl p-6 sm:p-8 text-white shadow-lg flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
        <div>
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-purple-500/20 text-purple-200 text-xs font-semibold border border-purple-400/30 mb-2">
            <ShieldCheck className="w-3.5 h-3.5" /> System Governance &amp; Analytics
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight">
            Administrator Console
          </h1>
          <p className="text-purple-200 text-xs sm:text-sm mt-1">
            Platform telemetry, account lifecycle control, and immutable audit inspection
          </p>
        </div>
      </div>

      {actionMsg && (
        <div className="p-3 rounded-2xl bg-emerald-50 border border-emerald-200 text-emerald-800 text-xs flex items-center gap-2">
          <CheckCircle className="w-4 h-4 text-emerald-600 flex-shrink-0" />
          <span>{actionMsg}</span>
        </div>
      )}

      {errorMsg && (
        <div className="p-3 rounded-2xl bg-rose-50 border border-rose-200 text-rose-800 text-xs">
          {errorMsg}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <form onSubmit={handleAssign} className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm space-y-4">
          <h3 className="text-base font-bold text-slate-900">Patient-Doctor Assignment</h3>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
            <select
              required
              value={assignmentDoctorId}
              onChange={(event) => setAssignmentDoctorId(event.target.value)}
              className="px-3 py-2.5 bg-slate-50 border border-slate-200 rounded-xl"
            >
              <option value="">Select doctor</option>
              {doctors.map((doctor) => (
                <option key={doctor.id} value={doctor.id}>{doctor.fullName}</option>
              ))}
            </select>
            <select
              required
              value={assignmentPatientId}
              onChange={(event) => setAssignmentPatientId(event.target.value)}
              className="px-3 py-2.5 bg-slate-50 border border-slate-200 rounded-xl"
            >
              <option value="">Select patient</option>
              {patients.map((patient) => (
                <option key={patient.id} value={patient.id}>{patient.fullName}</option>
              ))}
            </select>
          </div>
          <button type="submit" disabled={assignmentLoading} className="px-4 py-2 rounded-xl bg-purple-600 text-white text-xs font-bold disabled:opacity-50">
            {assignmentLoading ? 'Assigning...' : 'Assign Patient'}
          </button>
        </form>

        <form onSubmit={handleDoctorProvision} className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm space-y-3">
          <h3 className="text-base font-bold text-slate-900">Provision Doctor Account</h3>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
            {[
              ['fullName', 'Full name'],
              ['email', 'Email'],
              ['password', 'Password'],
              ['specialization', 'Specialization'],
              ['licenseNumber', 'License number'],
              ['hospitalAffiliation', 'Hospital / clinic'],
            ].map(([key, label]) => (
              <input
                key={key}
                required
                type={key === 'email' ? 'email' : key === 'password' ? 'password' : 'text'}
                minLength={key === 'password' ? 8 : undefined}
                value={doctorForm[key]}
                onChange={(event) => setDoctorForm((current) => ({ ...current, [key]: event.target.value }))}
                placeholder={label}
                className="px-3 py-2.5 bg-slate-50 border border-slate-200 rounded-xl"
              />
            ))}
          </div>
          <button type="submit" disabled={doctorLoading} className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-bold disabled:opacity-50">
            {doctorLoading ? 'Provisioning...' : 'Create Doctor'}
          </button>
        </form>
      </div>

      {/* Real Statistics Grid */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm text-center">
          <span className="text-xs text-slate-400 font-medium block">Total Users</span>
          <span className="text-3xl font-black text-slate-800">{stats?.totalUsers || 0}</span>
          <span className="text-[11px] text-purple-600 font-semibold block mt-1">
            {stats?.userCountByRole?.PATIENTS || 0} Patients / {stats?.userCountByRole?.DOCTORS || 0} Doctors
          </span>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm text-center">
          <span className="text-xs text-slate-400 font-medium block">Digital Twins Active</span>
          <span className="text-3xl font-black text-teal-600">{stats?.totalDigitalTwins || 0}</span>
          <span className="text-[11px] text-slate-400 block mt-1">Synchronized state models</span>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm text-center">
          <span className="text-xs text-slate-400 font-medium block">Health Observations</span>
          <span className="text-3xl font-black text-blue-600">{stats?.totalObservations || 0}</span>
          <span className="text-[11px] text-slate-400 block mt-1">Vitals entries recorded</span>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm text-center">
          <span className="text-xs text-slate-400 font-medium block">ML Predictions Run</span>
          <span className="text-3xl font-black text-indigo-600">{stats?.totalPredictions || 0}</span>
          <span className="text-[11px] text-slate-400 block mt-1">Inferences served</span>
        </div>
      </div>

      {/* User Management Table */}
      <div className="bg-white p-6 sm:p-7 rounded-3xl border border-slate-200/80 shadow-sm space-y-4">
        <h3 className="text-base font-bold text-slate-900 flex items-center gap-2">
          <Users className="w-5 h-5 text-purple-600" /> Platform User Directory
        </h3>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-slate-100 text-slate-400 font-semibold uppercase tracking-wider">
                <th className="pb-3">User</th>
                <th className="pb-3">Role</th>
                <th className="pb-3">Account Status</th>
                <th className="pb-3">Registration Date</th>
                <th className="pb-3 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {users.map((u) => (
                <tr key={u.id} className="text-slate-700 hover:bg-slate-50/60 transition-colors">
                  <td className="py-3">
                    <span className="font-bold text-slate-900 block">{u.fullName}</span>
                    <span className="text-slate-400 text-[11px] font-mono">{u.email}</span>
                  </td>
                  <td className="py-3 font-semibold">
                    <span
                      className={`px-2 py-0.5 rounded-full text-[10px] uppercase font-bold ${
                        u.role === 'ROLE_ADMIN'
                          ? 'bg-purple-100 text-purple-800'
                          : u.role === 'ROLE_DOCTOR'
                          ? 'bg-blue-100 text-blue-800'
                          : 'bg-teal-100 text-teal-800'
                      }`}
                    >
                      {u.role.replace('ROLE_', '')}
                    </span>
                  </td>
                  <td className="py-3">
                    <span
                      className={`inline-flex items-center gap-1 text-[11px] font-bold ${
                        u.enabled ? 'text-emerald-700' : 'text-rose-700'
                      }`}
                    >
                      {u.enabled ? 'Active' : 'Deactivated'}
                    </span>
                  </td>
                  <td className="py-3 text-slate-500">
                    {new Date(u.createdAt).toLocaleDateString()}
                  </td>
                  <td className="py-3 text-right">
                    <div className="flex flex-wrap items-center justify-end gap-2">
                      <select
                        aria-label={`Role for ${u.fullName}`}
                        value={roleSelections[u.id] || u.role}
                        onChange={(event) => setRoleSelections((current) => ({
                          ...current,
                          [u.id]: event.target.value,
                        }))}
                        className="px-2 py-1.5 rounded-xl border border-slate-200 bg-white text-xs"
                      >
                        <option value="ROLE_PATIENT">Patient</option>
                        <option value="ROLE_DOCTOR">Doctor</option>
                        <option value="ROLE_ADMIN">Administrator</option>
                      </select>
                      <button
                        type="button"
                        onClick={() => handleUpdateUserRole(u.id, u.role)}
                        disabled={(roleSelections[u.id] || u.role) === u.role || roleUpdatingUserId === u.id}
                        className="px-3 py-1.5 rounded-xl bg-indigo-50 text-indigo-700 hover:bg-indigo-100 font-bold text-xs disabled:opacity-50 disabled:cursor-not-allowed"
                      >
                        {roleUpdatingUserId === u.id ? 'Updating...' : 'Update Role'}
                      </button>
                      {u.role !== 'ROLE_ADMIN' && (
                        <button
                          onClick={() => handleToggleUser(u.id, u.enabled)}
                          className={`px-3 py-1.5 rounded-xl font-bold text-xs inline-flex items-center gap-1 transition-all ${
                            u.enabled
                              ? 'bg-rose-50 text-rose-700 hover:bg-rose-100'
                              : 'bg-emerald-50 text-emerald-700 hover:bg-emerald-100'
                          }`}
                        >
                          {u.enabled ? (
                            <>
                              <Lock className="w-3 h-3" /> Deactivate
                            </>
                          ) : (
                            <>
                              <Unlock className="w-3 h-3" /> Activate
                            </>
                          )}
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Audit Logs Trail */}
      <div className="bg-white p-6 sm:p-7 rounded-3xl border border-slate-200/80 shadow-sm space-y-4">
        <h3 className="text-base font-bold text-slate-900 flex items-center gap-2">
          <FileText className="w-5 h-5 text-purple-600" /> Immutable Security Audit Logs
        </h3>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-slate-100 text-slate-400 font-semibold uppercase tracking-wider">
                <th className="pb-3">Timestamp</th>
                <th className="pb-3">Actor Role</th>
                <th className="pb-3">Action</th>
                <th className="pb-3">Target Entity</th>
                <th className="pb-3">Details</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 font-mono">
              {auditLogs.slice(0, 10).map((log) => (
                <tr key={log.id} className="text-slate-700 hover:bg-slate-50/50">
                  <td className="py-2.5 text-slate-500">
                    {new Date(log.timestamp).toLocaleDateString()}{' '}
                    {new Date(log.timestamp).toLocaleTimeString()}
                  </td>
                  <td className="py-2.5 font-bold text-purple-700">{log.actorRole || 'SYSTEM'}</td>
                  <td className="py-2.5 font-bold text-slate-900">{log.action}</td>
                  <td className="py-2.5 text-slate-600">{log.targetEntity}</td>
                  <td className="py-2.5 text-slate-500 font-sans max-w-sm truncate">{log.details}</td>
                </tr>
              ))}
              {auditLogs.length === 0 && (
                <tr>
                  <td colSpan={5} className="py-4 text-center text-slate-400 font-sans">
                    No audit logs recorded yet.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;
