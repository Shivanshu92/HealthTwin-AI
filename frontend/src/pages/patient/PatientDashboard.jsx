import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import axiosClient from '../../api/axiosClient';
import { getApiErrorMessage } from '../../api/errorMessage';
import VitalsCard from '../../components/common/VitalsCard';
import RiskGauge from '../../components/common/RiskGauge';
import ObservationStatusBadge from '../../components/common/ObservationStatusBadge';
import {
  Activity,
  PlusCircle,
  Brain,
  AlertTriangle,
  Clock,
  ShieldCheck,
  ChevronRight,
  TrendingUp,
  UserCheck
} from 'lucide-react';

const PatientDashboard = () => {
  const { user } = useAuth();
  const [twin, setTwin] = useState(null);
  const [alerts, setAlerts] = useState([]);
  const [recentObs, setRecentObs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState('');

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      setLoading(true);
      const [twinRes, alertsRes, obsRes] = await Promise.all([
        axiosClient.get('/digital-twins/me'),
        axiosClient.get('/alerts/me'),
        axiosClient.get('/observations/me?ascending=false'),
      ]);

      setTwin(twinRes.data);
      setAlerts(alertsRes.data || []);
      setRecentObs(obsRes.data || []);
      setErrorMsg('');
    } catch (err) {
      setErrorMsg(getApiErrorMessage(err, 'Unable to load the patient dashboard.'));
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[60vh]">
        <div className="flex flex-col items-center gap-3">
          <div className="w-8 h-8 border-4 border-teal-500 border-t-transparent rounded-full animate-spin" />
          <span className="text-sm text-slate-500 font-medium">Synchronizing Digital Twin...</span>
        </div>
      </div>
    );
  }

  if (errorMsg) {
    return (
      <div className="rounded-3xl border border-rose-200 bg-rose-50 p-6 text-sm text-rose-700">
        {errorMsg}
        <button type="button" onClick={fetchDashboardData} className="ml-3 font-bold underline">
          Retry
        </button>
      </div>
    );
  }

  const bpValue =
    twin?.systolicBp && twin?.diastolicBp
      ? `${twin.systolicBp}/${twin.diastolicBp}`
      : null;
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

  return (
    <div className="space-y-6">
      {/* Welcome & Digital Twin Health State Banner */}
      <div className="bg-gradient-to-r from-teal-700 via-teal-800 to-slate-900 rounded-3xl p-6 sm:p-8 text-white shadow-lg shadow-teal-900/10 flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
        <div className="space-y-2">
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-teal-500/20 text-teal-200 text-xs font-semibold border border-teal-400/30">
            <Activity className="w-3.5 h-3.5" /> Latest Observation Snapshot
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight">
            Welcome, {user?.fullName || 'Patient'}
          </h1>
          <p className="text-slate-300 text-xs sm:text-sm max-w-xl">
            The twin reflects the latest recorded observation. Missing measurements are shown as not recorded; threshold alerts are educational and are not a diagnosis.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <Link
            to="/patient/monitoring"
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-teal-500 hover:bg-teal-400 text-slate-950 font-bold text-xs shadow-md transition-all"
          >
            <PlusCircle className="w-4 h-4" /> Log Observation
          </Link>
          <Link
            to="/patient/prediction"
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-white/10 hover:bg-white/20 text-white font-medium text-xs border border-white/20 transition-all"
          >
            <Brain className="w-4 h-4" /> AI Disease Prediction
          </Link>
        </div>
      </div>

      {/* Physiological Parameters (Vitals Row) */}
      <div>
        <div className="flex items-center justify-between mb-3">
          <h2 className="text-base font-bold text-slate-800">
            Latest Recorded Measurements
          </h2>
          <span className="text-xs text-slate-400">
            Observation Time:{' '}
            {twin?.latestObservationTime
              ? new Date(twin.latestObservationTime).toLocaleString()
              : 'N/A'}
          </span>
        </div>

        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-4">
          <VitalsCard
            title="Blood Pressure"
            value={bpValue}
            unit="mmHg"
            iconType="bloodPressure"
            status={getVitalStatus('BLOOD_PRESSURE', bpValue)}
          />
          <VitalsCard
            title="Heart Rate"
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
            title="Oxygen (SpO2)"
            value={twin?.oxygenSaturation}
            unit="%"
            iconType="spo2"
            status={getVitalStatus('OXYGEN_SATURATION', twin?.oxygenSaturation)}
          />
          <VitalsCard
            title="Temperature"
            value={twin?.bodyTemperature}
            unit="°C"
            iconType="temperature"
            status={getVitalStatus('BODY_TEMPERATURE', twin?.bodyTemperature)}
          />
          <VitalsCard
            title="BMI"
            value={twin?.bmi}
            unit={twin?.bmiCategory || ''}
            iconType="bmi"
            status={twin?.bmi !== null && twin?.bmi !== undefined ? 'RECORDED' : 'UNKNOWN'}
          />
        </div>
      </div>

      {/* Two-column Layout: Alerts + ML Risk Summary */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left: Active Alerts & Timeline */}
        <div className="lg:col-span-2 space-y-6">
          {/* Active Alerts */}
          <div className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm">
            <div className="flex items-center justify-between mb-4">
              <div className="flex items-center gap-2">
                <AlertTriangle className="w-5 h-5 text-amber-500" />
                <h3 className="font-bold text-slate-900 text-sm">
                  Threshold Health Alerts ({alerts.filter((a) => a.status === 'PENDING').length} Active)
                </h3>
              </div>
              <Link
                to="/patient/alerts"
                className="text-xs font-semibold text-teal-600 hover:text-teal-700 flex items-center gap-1"
              >
                View All <ChevronRight className="w-3.5 h-3.5" />
              </Link>
            </div>

            {alerts.length === 0 ? (
              <div className="py-6 text-center text-xs text-slate-400 bg-slate-50 rounded-2xl border border-dashed border-slate-200">
                <ShieldCheck className="w-6 h-6 text-slate-400 mx-auto mb-1" />
                {twin?.totalObservationsCount
                  ? 'No threshold alerts are recorded for this observation history. This does not establish that all measures are normal.'
                  : 'No observations have been recorded yet.'}
              </div>
            ) : (
              <div className="space-y-2.5">
                {alerts.slice(0, 3).map((alert) => (
                  <div
                    key={alert.id}
                    className={`p-3.5 rounded-2xl border flex items-start justify-between text-xs transition-all ${
                      alert.severity === 'CRITICAL'
                        ? 'bg-rose-50/70 border-rose-200 text-rose-900'
                        : 'bg-amber-50/70 border-amber-200 text-amber-900'
                    }`}
                  >
                    <div>
                      <span className="font-bold uppercase tracking-wider text-[10px] block mb-0.5">
                        {alert.parameterName} &bull; {alert.observedValue}
                      </span>
                      <p className="font-medium">{alert.message}</p>
                      {alert.doctorNotes && (
                        <p className="mt-1 text-slate-600 italic text-[11px]">
                          Doctor Remark: {alert.doctorNotes}
                        </p>
                      )}
                    </div>
                    <span
                      className={`text-[10px] font-bold px-2 py-0.5 rounded-full uppercase ${
                        alert.status === 'REVIEWED'
                          ? 'bg-blue-100 text-blue-700'
                          : 'bg-amber-200 text-amber-800'
                      }`}
                    >
                      {alert.status}
                    </span>
                  </div>
                ))}
              </div>
            )}
          </div>

          {/* Recent Observations Snapshot */}
          <div className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm">
            <div className="flex items-center justify-between mb-4">
              <div className="flex items-center gap-2">
                <Clock className="w-5 h-5 text-teal-600" />
                <h3 className="font-bold text-slate-900 text-sm">Recent Observations</h3>
              </div>
              <Link
                to="/patient/monitoring"
                className="text-xs font-semibold text-teal-600 hover:text-teal-700 flex items-center gap-1"
              >
                Detailed Trends <ChevronRight className="w-3.5 h-3.5" />
              </Link>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead>
                  <tr className="border-b border-slate-100 text-slate-400 font-semibold uppercase tracking-wider">
                    <th className="pb-2">Timestamp</th>
                    <th className="pb-2">BP (mmHg)</th>
                    <th className="pb-2">Pulse (bpm)</th>
                    <th className="pb-2">Glucose</th>
                    <th className="pb-2">SpO2</th>
                    <th className="pb-2">Source</th>
                    <th className="pb-2">Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {recentObs.slice(0, 4).map((obs) => (
                    <tr key={obs.id} className="text-slate-700 hover:bg-slate-50/50">
                      <td className="py-2.5 font-medium">
                        {new Date(obs.recordedAt).toLocaleDateString()}{' '}
                        {new Date(obs.recordedAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                      </td>
                      <td className="py-2.5">
                        {obs.systolicBp && obs.diastolicBp ? `${obs.systolicBp}/${obs.diastolicBp}` : '--'}
                      </td>
                      <td className="py-2.5">{obs.heartRate || '--'}</td>
                      <td className="py-2.5">{obs.bloodGlucose ? `${obs.bloodGlucose} mg/dL` : '--'}</td>
                      <td className="py-2.5">{obs.oxygenSaturation ? `${obs.oxygenSaturation}%` : '--'}</td>
                      <td className="py-2.5">
                        <span className="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-slate-100 text-slate-600">
                          {obs.source}
                        </span>
                      </td>
                      <td className="py-2.5">
                        <ObservationStatusBadge
                          observation={obs}
                          latestObservationId={twin?.latestObservationId}
                        />
                      </td>
                    </tr>
                  ))}
                  {recentObs.length === 0 && (
                    <tr>
                      <td colSpan={7} className="py-4 text-center text-slate-400">
                        No health observations recorded yet.
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>

        {/* Right: AI Prediction Snapshot & Digital Twin Info */}
        <div className="space-y-6">
          <div className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm space-y-4">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <Brain className="w-5 h-5 text-purple-600" />
                <h3 className="font-bold text-slate-900 text-sm">ML Disease Risk Estimates</h3>
              </div>
            </div>

            {twin?.lastDiabetesRiskScore !== null && twin?.lastDiabetesRiskScore !== undefined ? (
              <RiskGauge
                score={twin.lastDiabetesRiskScore}
                level={twin.lastDiabetesRiskLevel || 'LOW'}
                title="Diabetes Estimated Risk"
              />
            ) : (
              <div className="p-4 rounded-2xl bg-slate-50 border border-slate-200 text-center text-xs text-slate-500">
                <Brain className="w-8 h-8 text-slate-300 mx-auto mb-2" />
                No diabetes risk evaluation run yet.
              </div>
            )}

            {twin?.lastHeartRiskScore !== null && twin?.lastHeartRiskScore !== undefined ? (
              <RiskGauge
                score={twin.lastHeartRiskScore}
                level={twin.lastHeartRiskLevel || 'LOW'}
                title="Heart Disease Estimated Risk"
              />
            ) : null}

            <Link
              to="/patient/prediction"
              className="w-full inline-flex items-center justify-center gap-1.5 py-2.5 rounded-xl bg-purple-600 hover:bg-purple-700 text-white font-semibold text-xs shadow-sm transition-all"
            >
              Open Prediction Console <ChevronRight className="w-3.5 h-3.5" />
            </Link>
          </div>

          {/* Quick Profile Summary */}
          <div className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm text-xs space-y-3">
            <h4 className="font-bold text-slate-800 uppercase tracking-wider text-[11px]">
              Digital Twin Baseline
            </h4>
            <div className="grid grid-cols-2 gap-2 text-slate-600">
              <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-100">
                <span className="text-slate-400 block text-[10px]">Age / Gender</span>
                <span className="font-bold text-slate-800">
                  {twin?.age || '--'} yrs &bull; {twin?.gender || '--'}
                </span>
              </div>
              <div className="p-2.5 rounded-xl bg-slate-50 border border-slate-100">
                <span className="text-slate-400 block text-[10px]">Height / Weight</span>
                <span className="font-bold text-slate-800">
                  {twin?.height ? `${twin.height} cm` : '--'} &bull; {twin?.weight ? `${twin.weight} kg` : '--'}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default PatientDashboard;
