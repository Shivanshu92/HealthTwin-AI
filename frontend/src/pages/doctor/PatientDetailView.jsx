import React, { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import axiosClient from '../../api/axiosClient';
import { getApiErrorMessage } from '../../api/errorMessage';
import VitalsCard from '../../components/common/VitalsCard';
import RiskGauge from '../../components/common/RiskGauge';
import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
} from 'recharts';
import {
  ArrowLeft,
  Activity,
  AlertTriangle,
  CheckCircle,
  Clock,
  Brain,
  MessageSquare,
  FileCheck2
} from 'lucide-react';

const PatientDetailView = () => {
  const { id: patientId } = useParams();
  const [patient, setPatient] = useState(null);
  const [twin, setTwin] = useState(null);
  const [observations, setObservations] = useState([]);
  const [alerts, setAlerts] = useState([]);
  const [predictions, setPredictions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState('');
  const [reviewError, setReviewError] = useState('');

  // Alert Review Modal State
  const [selectedAlert, setSelectedAlert] = useState(null);
  const [doctorNotes, setDoctorNotes] = useState('');
  const [reviewStatus, setReviewStatus] = useState('REVIEWED');
  const [reviewing, setReviewing] = useState(false);
  const [reviewMsg, setReviewMsg] = useState('');

  useEffect(() => {
    fetchPatientData();
  }, [patientId]);

  const fetchPatientData = async () => {
    try {
      setLoading(true);
      const [patRes, twinRes, obsRes, alertsRes, predRes] = await Promise.all([
        axiosClient.get(`/patients/${patientId}`),
        axiosClient.get(`/digital-twins/${patientId}`),
        axiosClient.get(`/observations/${patientId}?ascending=true`),
        axiosClient.get(`/alerts/${patientId}`),
        axiosClient.get(`/predictions/${patientId}`),
      ]);

      setPatient(patRes.data);
      setTwin(twinRes.data);
      setObservations(obsRes.data || []);
      setAlerts(alertsRes.data || []);
      setPredictions(predRes.data || []);
      setErrorMsg('');
      setReviewError('');
    } catch (err) {
      setErrorMsg(getApiErrorMessage(err, 'Unable to load the patient record.'));
    } finally {
      setLoading(false);
    }
  };

  const handleReviewSubmit = async (e) => {
    e.preventDefault();
    if (!selectedAlert) return;
    try {
      setReviewing(true);
      await axiosClient.patch(`/alerts/${selectedAlert.id}/review`, {
        status: reviewStatus,
        doctorNotes,
      });
      setReviewMsg('Clinical alert reviewed successfully!');
      setSelectedAlert(null);
      setDoctorNotes('');
      // refresh alerts
      const updatedAlerts = await axiosClient.get(`/alerts/${patientId}`);
      setAlerts(updatedAlerts.data || []);
    } catch (err) {
      setReviewError(getApiErrorMessage(err, 'Unable to review the alert.'));
    } finally {
      setReviewing(false);
    }
  };

  const chartData = observations.map((obs) => {
    const d = new Date(obs.recordedAt);
    return {
      date: `${d.getMonth() + 1}/${d.getDate()} ${d.getHours()}:${String(d.getMinutes()).padStart(2, '0')}`,
      systolic: obs.systolicBp,
      diastolic: obs.diastolicBp,
      heartRate: obs.heartRate,
      glucose: obs.bloodGlucose,
    };
  });
  const getVitalStatus = (parameterName, value) => {
    if (value === null || value === undefined || !twin?.latestObservationId) return 'UNKNOWN';
    const matchingAlerts = alerts.filter(
      (alert) => alert.observationId === twin.latestObservationId
        && alert.parameterName === parameterName
        && alert.severity !== 'INFO'
    );
    if (matchingAlerts.some((alert) => alert.severity === 'CRITICAL')) return 'CRITICAL';
    if (matchingAlerts.some((alert) => alert.severity === 'WARNING')) return 'WARNING';
    return 'NORMAL';
  };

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
        <button type="button" onClick={fetchPatientData} className="ml-3 font-bold underline">Retry</button>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Back button and Patient header */}
      <div className="flex items-center justify-between">
        <Link
          to="/doctor/dashboard"
          className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-500 hover:text-slate-800 transition-colors"
        >
          <ArrowLeft className="w-4 h-4" /> Back to Patient Roster
        </Link>
        <span className="text-xs font-mono text-slate-400">Patient ID: {patientId}</span>
      </div>

      {reviewMsg && (
        <div className="p-3 rounded-2xl bg-emerald-50 border border-emerald-200 text-emerald-800 text-xs flex items-center gap-2">
          <CheckCircle className="w-4 h-4 text-emerald-600 flex-shrink-0" />
          <span>{reviewMsg}</span>
        </div>
      )}

      {/* Patient Profile Card */}
      <div className="bg-white p-6 sm:p-7 rounded-3xl border border-slate-200/80 shadow-sm flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
        <div className="space-y-1">
          <span className="text-xs font-bold text-blue-600 uppercase tracking-wider">
            Clinical Patient Chart
          </span>
          <h1 className="text-2xl font-black text-slate-900 tracking-tight">
            {patient?.fullName}
          </h1>
          <p className="text-xs text-slate-500">
            {patient?.age || '--'} yrs &bull; {patient?.gender || '--'} &bull; Blood Group: {patient?.bloodGroup || '--'} &bull; Contact: {patient?.phoneNumber || '--'}
          </p>
          <p className="text-xs text-slate-600 italic pt-1">
            Medical History: {patient?.medicalHistory?.join(', ') || 'No known chronic conditions'}
          </p>
        </div>

        <div className="flex items-center gap-3">
          <div className="bg-slate-50 p-3 rounded-2xl border border-slate-100 text-center">
            <span className="text-xs text-slate-400 block">Digital Twin Status</span>
            <span className="font-bold text-slate-800">{twin?.healthStatus || 'NO_DATA'}</span>
          </div>
          <div className="bg-slate-50 p-3 rounded-2xl border border-slate-100 text-center">
            <span className="text-xs text-slate-400 block">BMI Index</span>
            <span className="font-bold text-slate-800">{twin?.bmi || '--'} ({twin?.bmiCategory || '--'})</span>
          </div>
        </div>
      </div>

      {/* Vitals Cards */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
        <VitalsCard
          title="Blood Pressure"
          value={twin?.systolicBp != null && twin?.diastolicBp != null ? `${twin.systolicBp}/${twin.diastolicBp}` : null}
          unit="mmHg"
          iconType="bloodPressure"
          status={getVitalStatus('BLOOD_PRESSURE', twin?.systolicBp != null && twin?.diastolicBp != null ? twin.systolicBp : null)}
        />
        <VitalsCard
          title="Resting Heart Rate"
          value={twin?.heartRate}
          unit="bpm"
          iconType="heart"
          status={getVitalStatus('HEART_RATE', twin?.heartRate)}
        />
        <VitalsCard
          title="Blood Glucose"
          value={twin?.bloodGlucose}
          unit="mg/dL"
          iconType="glucose"
          status={getVitalStatus('BLOOD_GLUCOSE', twin?.bloodGlucose)}
        />
        <VitalsCard
          title="Oxygen SpO2"
          value={twin?.oxygenSaturation}
          unit="%"
          iconType="spo2"
          status={getVitalStatus('OXYGEN_SATURATION', twin?.oxygenSaturation)}
        />
      </div>

      {/* Clinical Alerts with Doctor Review Action */}
      <div className="bg-white p-6 sm:p-7 rounded-3xl border border-slate-200/80 shadow-sm space-y-4">
        <div className="flex items-center justify-between">
          <h3 className="text-base font-bold text-slate-900 flex items-center gap-2">
            <AlertTriangle className="w-5 h-5 text-amber-500" /> Clinical Alerts &amp; Physician Review
          </h3>
          <span className="text-xs text-slate-400">{alerts.length} total alerts</span>
        </div>

        <div className="space-y-3">
          {alerts.map((alert) => (
            <div
              key={alert.id}
              className={`p-4 rounded-2xl border flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 ${
                alert.severity === 'CRITICAL'
                  ? 'bg-rose-50/70 border-rose-200'
                  : 'bg-amber-50/70 border-amber-200'
              }`}
            >
              <div className="space-y-1">
                <div className="flex items-center gap-2">
                  <span
                    className={`px-2 py-0.5 rounded-full text-[10px] font-bold uppercase ${
                      alert.severity === 'CRITICAL' ? 'bg-rose-200 text-rose-900' : 'bg-amber-200 text-amber-900'
                    }`}
                  >
                    {alert.severity}
                  </span>
                  <span className="font-bold text-slate-900 text-xs">
                    {alert.parameterName}: {alert.observedValue}
                  </span>
                </div>
                <p className="text-xs font-semibold text-slate-800">{alert.message}</p>
                {alert.doctorNotes && (
                  <p className="text-xs text-slate-600 italic bg-white/70 p-2 rounded-xl mt-1">
                    Physician Note: {alert.doctorNotes}
                  </p>
                )}
              </div>

              <div className="flex items-center gap-2 flex-shrink-0">
                <span
                  className={`text-[10px] font-bold px-2 py-0.5 rounded-full uppercase ${
                    alert.status === 'REVIEWED' ? 'bg-blue-100 text-blue-700' : 'bg-amber-100 text-amber-800'
                  }`}
                >
                  {alert.status}
                </span>
                <button
                  onClick={() => {
                    setSelectedAlert(alert);
                    setDoctorNotes(alert.doctorNotes || '');
                  }}
                  className="px-3 py-1.5 rounded-xl bg-white hover:bg-slate-50 border border-slate-200 text-slate-700 font-bold text-xs flex items-center gap-1 shadow-sm"
                >
                  <MessageSquare className="w-3.5 h-3.5" /> Review Alert
                </button>
              </div>
            </div>
          ))}
          {alerts.length === 0 && (
            <p className="text-xs text-slate-400 py-3">No alerts generated for this patient.</p>
          )}
        </div>
      </div>

      {/* Review Modal */}
      {selectedAlert && (
        <div className="fixed inset-0 bg-slate-900/40 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl p-6 sm:p-7 max-w-lg w-full space-y-4 shadow-2xl">
            <h3 className="text-base font-bold text-slate-900 flex items-center gap-2">
              <FileCheck2 className="w-5 h-5 text-blue-600" /> Physician Clinical Review
            </h3>
            <p className="text-xs text-slate-500">
              Reviewing {selectedAlert.parameterName} Alert ({selectedAlert.observedValue})
            </p>

            <form onSubmit={handleReviewSubmit} className="space-y-4">
              {reviewError && (
                <div className="rounded-xl border border-rose-200 bg-rose-50 p-3 text-xs text-rose-700">
                  {reviewError}
                </div>
              )}
              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1">
                  Status Resolution
                </label>
                <select
                  value={reviewStatus}
                  onChange={(e) => setReviewStatus(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs"
                >
                  <option value="REVIEWED">REVIEWED (Clinical assessment noted)</option>
                  <option value="RESOLVED">RESOLVED (Vitals stabilized / intervention made)</option>
                  <option value="PENDING">PENDING (Further observation needed)</option>
                </select>
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1">
                  Physician Clinical Notes
                </label>
                <textarea
                  rows={3}
                  required
                  value={doctorNotes}
                  onChange={(e) => setDoctorNotes(e.target.value)}
                  placeholder="e.g. Advised 24-hr ambulatory blood pressure monitoring and salt reduction..."
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:border-blue-500"
                />
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setSelectedAlert(null)}
                  className="px-4 py-2 rounded-xl text-xs text-slate-600 hover:bg-slate-100 font-semibold"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={reviewing}
                  className="px-5 py-2 rounded-xl bg-blue-600 hover:bg-blue-700 text-white font-bold text-xs shadow-sm disabled:opacity-50"
                >
                  {reviewing ? 'Saving Review...' : 'Save Clinical Assessment'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Trajectory Charts */}
      <div className="bg-white p-6 sm:p-7 rounded-3xl border border-slate-200/80 shadow-sm space-y-3">
        <h3 className="text-sm font-bold text-slate-800">
          Patient Physiological Trends (BP &amp; Blood Glucose)
        </h3>

        <div className="h-64 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={chartData} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
              <XAxis dataKey="date" tick={{ fontSize: 10, fill: '#94a3b8' }} />
              <YAxis tick={{ fontSize: 10, fill: '#94a3b8' }} />
              <Tooltip
                contentStyle={{ backgroundColor: '#0f172a', borderRadius: '12px', border: 'none', color: '#fff', fontSize: '11px' }}
              />
              <Legend wrapperStyle={{ fontSize: '11px' }} />
              <Line type="monotone" dataKey="systolic" name="Systolic BP" stroke="#0284c7" strokeWidth={2} />
              <Line type="monotone" dataKey="diastolic" name="Diastolic BP" stroke="#0d9488" strokeWidth={2} />
              <Line type="monotone" dataKey="glucose" name="Glucose" stroke="#d97706" strokeWidth={2} />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
};

export default PatientDetailView;
