import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import axiosClient from '../../api/axiosClient';
import { getApiErrorMessage } from '../../api/errorMessage';
import {
  Stethoscope,
  Users,
  AlertTriangle,
  ChevronRight,
  ShieldCheck,
  Search,
  Activity,
  Heart
} from 'lucide-react';

const DoctorDashboard = () => {
  const [doctor, setDoctor] = useState(null);
  const [patients, setPatients] = useState([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [loading, setLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState('');

  useEffect(() => {
    fetchDoctorData();
  }, []);

  const fetchDoctorData = async () => {
    try {
      setLoading(true);
      const [docRes, patRes] = await Promise.all([
        axiosClient.get('/doctor/me'),
        axiosClient.get('/doctor/patients'),
      ]);
      setDoctor(docRes.data);
      setPatients(patRes.data || []);
      setErrorMsg('');
    } catch (err) {
      setErrorMsg(getApiErrorMessage(err, 'Unable to load the doctor dashboard.'));
    } finally {
      setLoading(false);
    }
  };

  const filteredPatients = patients.filter(
    (p) =>
      p.fullName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      p.email?.toLowerCase().includes(searchTerm.toLowerCase())
  );

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[60vh]">
        <div className="w-8 h-8 border-4 border-blue-500 border-t-transparent rounded-full animate-spin" />
      </div>
    );
  }

  if (errorMsg) {
    return (
      <div className="rounded-3xl border border-rose-200 bg-rose-50 p-6 text-sm text-rose-700">
        {errorMsg}
        <button type="button" onClick={fetchDoctorData} className="ml-3 font-bold underline">Retry</button>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Doctor Profile Banner */}
      <div className="bg-gradient-to-r from-blue-700 via-indigo-800 to-slate-900 rounded-3xl p-6 sm:p-8 text-white shadow-lg flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
        <div className="space-y-2">
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-blue-500/20 text-blue-200 text-xs font-semibold border border-blue-400/30">
            <Stethoscope className="w-3.5 h-3.5" /> Clinical Workspace
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight">
            {doctor?.fullName || 'Physician'}
          </h1>
          <p className="text-blue-200 text-xs sm:text-sm">
            {doctor?.specialization} &bull; {doctor?.hospitalAffiliation} &bull; Lic: {doctor?.licenseNumber}
          </p>
        </div>

        <div className="flex gap-4">
          <div className="bg-white/10 px-4 py-3 rounded-2xl border border-white/15 text-center">
            <span className="text-2xl font-black block">{patients.length}</span>
            <span className="text-[11px] text-blue-200 uppercase font-semibold">Authorized Patients</span>
          </div>
        </div>
      </div>

      {/* Patient Directory */}
      <div className="bg-white p-6 sm:p-7 rounded-3xl border border-slate-200/80 shadow-sm space-y-4">
        <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
          <div>
            <h3 className="text-base font-bold text-slate-900 flex items-center gap-2">
              <Users className="w-5 h-5 text-blue-600" /> Authorized Patient Records
            </h3>
            <p className="text-xs text-slate-400">
              Only patients explicitly mapped to your clinical authorization roster are accessible
            </p>
          </div>

          <div className="relative w-full sm:w-64">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-3" />
            <input
              type="text"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              placeholder="Search patients..."
              className="w-full pl-9 pr-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:border-blue-500"
            />
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-slate-100 text-slate-400 font-semibold uppercase tracking-wider">
                <th className="pb-3">Patient Name</th>
                <th className="pb-3">Demographics</th>
                <th className="pb-3">Contact</th>
                <th className="pb-3">Blood Group</th>
                <th className="pb-3">Medical History</th>
                <th className="pb-3 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {filteredPatients.map((p) => (
                <tr key={p.id} className="text-slate-700 hover:bg-slate-50/60 transition-colors">
                  <td className="py-3.5">
                    <span className="font-bold text-slate-900 text-sm block">{p.fullName}</span>
                    <span className="text-slate-400 text-[11px]">{p.email}</span>
                  </td>
                  <td className="py-3.5">
                    {p.age ? `${p.age} yrs` : '--'} &bull; {p.gender || '--'}
                  </td>
                  <td className="py-3.5 font-mono text-[11px]">{p.phoneNumber || '--'}</td>
                  <td className="py-3.5 font-bold text-slate-800">{p.bloodGroup || '--'}</td>
                  <td className="py-3.5 text-slate-500 max-w-xs truncate">
                    {p.medicalHistory && p.medicalHistory.length > 0
                      ? p.medicalHistory.join(', ')
                      : 'None recorded'}
                  </td>
                  <td className="py-3.5 text-right">
                    <Link
                      to={`/doctor/patient/${p.id}`}
                      className="inline-flex items-center gap-1 px-3 py-1.5 rounded-xl bg-blue-50 hover:bg-blue-100 text-blue-700 font-bold text-xs transition-colors"
                    >
                      <Activity className="w-3.5 h-3.5" /> Review Digital Twin <ChevronRight className="w-3 h-3" />
                    </Link>
                  </td>
                </tr>
              ))}
              {filteredPatients.length === 0 && (
                <tr>
                  <td colSpan={6} className="py-8 text-center text-slate-400">
                    No authorized patients found matching your search.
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

export default DoctorDashboard;
