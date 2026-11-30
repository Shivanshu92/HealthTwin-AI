import React, { useEffect, useState } from 'react';
import axiosClient from '../../api/axiosClient';
import { getApiErrorMessage } from '../../api/errorMessage';
import ObservationStatusBadge from '../../components/common/ObservationStatusBadge';
import { getLatestObservationId } from '../../utils/observationStatus';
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
  LineChart as ChartIcon,
  PlusCircle,
  Clock,
  Activity,
  CheckCircle,
  AlertCircle,
  Filter
} from 'lucide-react';

const HealthMonitoringPage = () => {
  const [observations, setObservations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [successMsg, setSuccessMsg] = useState('');
  const [errorMsg, setErrorMsg] = useState('');

  // Form State
  const [systolicBp, setSystolicBp] = useState('');
  const [diastolicBp, setDiastolicBp] = useState('');
  const [heartRate, setHeartRate] = useState('');
  const [bloodGlucose, setBloodGlucose] = useState('');
  const [oxygenSaturation, setOxygenSaturation] = useState('');
  const [bodyTemperature, setBodyTemperature] = useState('');
  const [weight, setWeight] = useState('');
  const [height, setHeight] = useState('');
  const [symptoms, setSymptoms] = useState('');
  const [notes, setNotes] = useState('');

  const latestObservationId = getLatestObservationId(observations);

  useEffect(() => {
    fetchObservations();
  }, []);

  const fetchObservations = async () => {
    try {
      setLoading(true);
      const res = await axiosClient.get('/observations/me?ascending=true');
      setObservations(res.data || []);
    } catch (err) {
      setErrorMsg(getApiErrorMessage(err, 'Unable to load health observations.'));
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setErrorMsg('');
    setSuccessMsg('');

    const symptomList = symptoms
      ? symptoms.split(',').map((s) => s.trim()).filter((s) => s.length > 0)
      : [];

    const hasMeasurement = [
      systolicBp, diastolicBp, heartRate, bloodGlucose,
      oxygenSaturation, bodyTemperature, weight, height,
    ].some((value) => value !== '');
    if (!hasMeasurement) {
      setErrorMsg('Enter at least one measurement before saving an observation.');
      setSubmitting(false);
      return;
    }

    const payload = {
      systolicBp: systolicBp ? parseInt(systolicBp) : null,
      diastolicBp: diastolicBp ? parseInt(diastolicBp) : null,
      heartRate: heartRate ? parseInt(heartRate) : null,
      bloodGlucose: bloodGlucose ? parseFloat(bloodGlucose) : null,
      oxygenSaturation: oxygenSaturation ? parseFloat(oxygenSaturation) : null,
      bodyTemperature: bodyTemperature ? parseFloat(bodyTemperature) : null,
      weight: weight ? parseFloat(weight) : null,
      height: height ? parseFloat(height) : null,
      symptoms: symptomList,
      notes,
      source: 'MANUAL',
    };

    try {
      const response = await axiosClient.post('/observations', payload);
      setObservations((current) => [...current, response.data]
        .sort((left, right) => new Date(left.recordedAt) - new Date(right.recordedAt)));
      setSuccessMsg(response.data?.outOfOrder
        ? 'Outdated reading saved to history. It was not applied to the current Digital Twin or alerts.'
        : 'Observation saved and used for the current Digital Twin and alert evaluation; missing values remain unrecorded.');
      setShowForm(false);
      // Reset form
      setSystolicBp('');
      setDiastolicBp('');
      setHeartRate('');
      setBloodGlucose('');
      setOxygenSaturation('');
      setBodyTemperature('');
      setWeight('');
      setHeight('');
      setNotes('');
      setSymptoms('');
      fetchObservations();
    } catch (err) {
      setErrorMsg(getApiErrorMessage(err, 'Failed to submit observation.'));
    } finally {
      setSubmitting(false);
    }
  };

  // Format chart data
  const chartData = observations.map((obs) => {
    const d = new Date(obs.recordedAt);
    return {
      date: `${d.getMonth() + 1}/${d.getDate()} ${d.getHours()}:${String(d.getMinutes()).padStart(2, '0')}`,
      systolic: obs.systolicBp,
      diastolic: obs.diastolicBp,
      heartRate: obs.heartRate,
      glucose: obs.bloodGlucose,
      spo2: obs.oxygenSaturation,
      temp: obs.bodyTemperature,
    };
  });

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 pb-4 border-b border-slate-200">
        <div>
          <h1 className="text-2xl font-extrabold text-slate-900 tracking-tight flex items-center gap-2">
            <ChartIcon className="w-6 h-6 text-teal-600" /> Longitudinal Health Monitoring
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Recorded vital trends, physiological curves, and patient-submitted observation records
          </p>
        </div>

        <button
          onClick={() => setShowForm(!showForm)}
          className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-teal-600 hover:bg-teal-700 text-white font-semibold text-xs shadow-md shadow-teal-600/20 transition-all"
        >
          <PlusCircle className="w-4 h-4" />
          {showForm ? 'Cancel Observation' : 'Log New Observation'}
        </button>
      </div>

      {successMsg && (
        <div className="p-4 rounded-2xl bg-emerald-50 border border-emerald-200 text-emerald-800 text-xs flex items-center gap-2">
          <CheckCircle className="w-4 h-4 text-emerald-600 flex-shrink-0" />
          <span>{successMsg}</span>
        </div>
      )}

      {errorMsg && (
        <div className="p-4 rounded-2xl bg-rose-50 border border-rose-200 text-rose-800 text-xs flex items-center gap-2">
          <AlertCircle className="w-4 h-4 text-rose-600 flex-shrink-0" />
          <span>{errorMsg}</span>
        </div>
      )}

      {/* Observation Form Modal/Card */}
      {showForm && (
        <div className="bg-white p-6 sm:p-8 rounded-3xl border border-teal-200 shadow-lg shadow-teal-500/5 space-y-4">
          <h3 className="text-base font-bold text-slate-900 flex items-center gap-2">
            <Activity className="w-5 h-5 text-teal-600" /> Enter Patient Health Observation
          </h3>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1">
                  Systolic BP (mmHg)
                </label>
                <input
                  type="number"
                  min="40"
                  max="260"
                  value={systolicBp}
                  onChange={(e) => setSystolicBp(e.target.value)}
                  placeholder="120"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1">
                  Diastolic BP (mmHg)
                </label>
                <input
                  type="number"
                  min="30"
                  max="180"
                  value={diastolicBp}
                  onChange={(e) => setDiastolicBp(e.target.value)}
                  placeholder="80"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1">
                  Heart Rate (bpm)
                </label>
                <input
                  type="number"
                  min="30"
                  max="240"
                  value={heartRate}
                  onChange={(e) => setHeartRate(e.target.value)}
                  placeholder="72"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1">
                  Blood Glucose (mg/dL)
                </label>
                <input
                  type="number"
                  step="0.1"
                  min="20"
                  max="600"
                  value={bloodGlucose}
                  onChange={(e) => setBloodGlucose(e.target.value)}
                  placeholder="110.0"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1">
                  Oxygen SpO2 (%)
                </label>
                <input
                  type="number"
                  step="0.1"
                  min="50"
                  max="100"
                  value={oxygenSaturation}
                  onChange={(e) => setOxygenSaturation(e.target.value)}
                  placeholder="98.0"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1">
                  Temperature (°C)
                </label>
                <input
                  type="number"
                  step="0.1"
                  min="30"
                  max="45"
                  value={bodyTemperature}
                  onChange={(e) => setBodyTemperature(e.target.value)}
                  placeholder="36.8"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1">
                  Weight (kg)
                </label>
                <input
                  type="number"
                  step="0.1"
                  min="10"
                  max="300"
                  value={weight}
                  onChange={(e) => setWeight(e.target.value)}
                  placeholder="75.0"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1">
                  Height (cm)
                </label>
                <input
                  type="number"
                  step="0.1"
                  min="50"
                  max="260"
                  value={height}
                  onChange={(e) => setHeight(e.target.value)}
                  placeholder="175.0"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:border-teal-500"
                />
              </div>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1">
                  Symptoms (comma-separated)
                </label>
                <input
                  type="text"
                  value={symptoms}
                  onChange={(e) => setSymptoms(e.target.value)}
                  placeholder="Mild headache, Fatigue, Dizziness"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:border-teal-500"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-600 mb-1">
                  Clinical Notes
                </label>
                <input
                  type="text"
                  value={notes}
                  onChange={(e) => setNotes(e.target.value)}
                  placeholder="Fasting morning reading after light jog"
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none focus:border-teal-500"
                />
              </div>
            </div>

            <div className="flex justify-end gap-3 pt-2">
              <button
                type="button"
                onClick={() => setShowForm(false)}
                className="px-4 py-2 rounded-xl text-xs text-slate-600 hover:bg-slate-100 font-semibold"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={submitting}
                className="px-5 py-2 rounded-xl bg-teal-600 hover:bg-teal-700 text-white font-bold text-xs shadow-sm disabled:opacity-50"
              >
                {submitting ? 'Updating Digital Twin...' : 'Record Observation'}
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Interactive Charts Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Blood Pressure Trends */}
        <div className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="text-sm font-bold text-slate-800">
              Blood Pressure Trajectory (mmHg)
            </h3>
            <span className="text-[11px] text-slate-400">See threshold alerts for configured rules</span>
          </div>

          <div className="h-64 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={chartData} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="date" tick={{ fontSize: 10, fill: '#94a3b8' }} />
                <YAxis domain={['auto', 'auto']} tick={{ fontSize: 10, fill: '#94a3b8' }} />
                <Tooltip
                  contentStyle={{ backgroundColor: '#0f172a', borderRadius: '12px', border: 'none', color: '#fff', fontSize: '11px' }}
                />
                <Legend wrapperStyle={{ fontSize: '11px', paddingTop: '10px' }} />
                <Line type="monotone" dataKey="systolic" name="Systolic BP" stroke="#0284c7" strokeWidth={2.5} dot={{ r: 4 }} activeDot={{ r: 6 }} />
                <Line type="monotone" dataKey="diastolic" name="Diastolic BP" stroke="#0d9488" strokeWidth={2.5} dot={{ r: 4 }} activeDot={{ r: 6 }} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Blood Glucose Trends */}
        <div className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="text-sm font-bold text-slate-800">
              Blood Glucose Curve (mg/dL)
            </h3>
            <span className="text-[11px] text-slate-400">See threshold alerts for configured rules</span>
          </div>

          <div className="h-64 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={chartData} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="date" tick={{ fontSize: 10, fill: '#94a3b8' }} />
                <YAxis domain={['auto', 'auto']} tick={{ fontSize: 10, fill: '#94a3b8' }} />
                <Tooltip
                  contentStyle={{ backgroundColor: '#0f172a', borderRadius: '12px', border: 'none', color: '#fff', fontSize: '11px' }}
                />
                <Legend wrapperStyle={{ fontSize: '11px', paddingTop: '10px' }} />
                <Line type="monotone" dataKey="glucose" name="Plasma Glucose" stroke="#d97706" strokeWidth={2.5} dot={{ r: 4 }} activeDot={{ r: 6 }} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Heart Rate Tracking */}
        <div className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="text-sm font-bold text-slate-800">
              Heart Rate Measurements (bpm)
            </h3>
            <span className="text-[11px] text-slate-400">See threshold alerts for configured rules</span>
          </div>

          <div className="h-64 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={chartData} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="date" tick={{ fontSize: 10, fill: '#94a3b8' }} />
                <YAxis domain={['auto', 'auto']} tick={{ fontSize: 10, fill: '#94a3b8' }} />
                <Tooltip
                  contentStyle={{ backgroundColor: '#0f172a', borderRadius: '12px', border: 'none', color: '#fff', fontSize: '11px' }}
                />
                <Legend wrapperStyle={{ fontSize: '11px', paddingTop: '10px' }} />
                <Line type="monotone" dataKey="heartRate" name="Heart Rate (bpm)" stroke="#e11d48" strokeWidth={2.5} dot={{ r: 4 }} activeDot={{ r: 6 }} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* SpO2 Saturation Tracking */}
        <div className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm space-y-3">
          <div className="flex items-center justify-between">
            <h3 className="text-sm font-bold text-slate-800">
              Oxygen Saturation SpO2 (%)
            </h3>
            <span className="text-[11px] text-slate-400">See threshold alerts for configured rules</span>
          </div>

          <div className="h-64 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={chartData} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="date" tick={{ fontSize: 10, fill: '#94a3b8' }} />
                <YAxis domain={['auto', 'auto']} tick={{ fontSize: 10, fill: '#94a3b8' }} />
                <Tooltip
                  contentStyle={{ backgroundColor: '#0f172a', borderRadius: '12px', border: 'none', color: '#fff', fontSize: '11px' }}
                />
                <Legend wrapperStyle={{ fontSize: '11px', paddingTop: '10px' }} />
                <Line type="monotone" dataKey="spo2" name="SpO2 Saturation" stroke="#06b6d4" strokeWidth={2.5} dot={{ r: 4 }} activeDot={{ r: 6 }} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Observations Historical Log Table */}
      <div className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm space-y-4">
        <h3 className="text-sm font-bold text-slate-800">Historical Observation Log</h3>
        <p className="text-[11px] text-slate-500">
          Current readings are reflected by the Digital Twin; historical readings remain valid history, while outdated readings were not applied to the current state.
        </p>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-slate-100 text-slate-400 font-semibold uppercase tracking-wider">
                <th className="pb-3">Observation Time</th>
                <th className="pb-3">BP (mmHg)</th>
                <th className="pb-3">Heart Rate</th>
                <th className="pb-3">Blood Glucose</th>
                <th className="pb-3">SpO2</th>
                <th className="pb-3">Temp</th>
                <th className="pb-3">Symptoms</th>
                <th className="pb-3">Notes</th>
                <th className="pb-3">Source</th>
                <th className="pb-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {observations.slice().reverse().map((obs) => (
                <tr key={obs.id} className="text-slate-700 hover:bg-slate-50/50">
                  <td className="py-3 font-semibold text-slate-900">
                    {new Date(obs.recordedAt).toLocaleString()}
                  </td>
                  <td className="py-3">
                    {obs.systolicBp && obs.diastolicBp ? `${obs.systolicBp}/${obs.diastolicBp}` : '--'}
                  </td>
                  <td className="py-3">{obs.heartRate ? `${obs.heartRate} bpm` : '--'}</td>
                  <td className="py-3">{obs.bloodGlucose ? `${obs.bloodGlucose} mg/dL` : '--'}</td>
                  <td className="py-3">{obs.oxygenSaturation ? `${obs.oxygenSaturation}%` : '--'}</td>
                  <td className="py-3">{obs.bodyTemperature ? `${obs.bodyTemperature}°C` : '--'}</td>
                  <td className="py-3">
                    {obs.symptoms && obs.symptoms.length > 0 ? (
                      <span className="text-[11px] text-amber-700">{obs.symptoms.join(', ')}</span>
                    ) : (
                      'None'
                    )}
                  </td>
                  <td className="py-3 text-slate-500 max-w-xs truncate">{obs.notes || '--'}</td>
                  <td className="py-3">
                    <span className="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-slate-100 text-slate-600">
                      {obs.source}
                    </span>
                  </td>
                  <td className="py-3">
                    <ObservationStatusBadge
                      observation={obs}
                      latestObservationId={latestObservationId}
                    />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default HealthMonitoringPage;
