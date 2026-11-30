import React, { useEffect, useState } from 'react';
import axiosClient from '../../api/axiosClient';
import { getApiErrorMessage } from '../../api/errorMessage';
import {
  Activity,
  Heart,
  Droplets,
  Wind,
  Thermometer,
  Scale,
  ShieldCheck,
  AlertCircle,
  Clock,
  Sparkles,
  Info
} from 'lucide-react';

const DigitalTwinPage = () => {
  const [twin, setTwin] = useState(null);
  const [loading, setLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState('');

  useEffect(() => {
    fetchTwin();
  }, []);

  const fetchTwin = async () => {
    try {
      setLoading(true);
      const res = await axiosClient.get('/digital-twins/me');
      setTwin(res.data);
      setErrorMsg('');
    } catch (err) {
      setErrorMsg(getApiErrorMessage(err, 'Unable to load the digital twin.'));
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[60vh]">
        <div className="w-8 h-8 border-4 border-teal-500 border-t-transparent rounded-full animate-spin" />
      </div>
    );
  }

  if (errorMsg) {
    return (
      <div className="rounded-3xl border border-rose-200 bg-rose-50 p-6 text-sm text-rose-700">
        {errorMsg}
        <button type="button" onClick={fetchTwin} className="ml-3 font-bold underline">Retry</button>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 pb-4 border-b border-slate-200">
        <div>
          <h1 className="text-2xl font-extrabold text-slate-900 tracking-tight flex items-center gap-2">
            <Activity className="w-6 h-6 text-teal-600" /> Patient Digital Twin Model
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Latest recorded patient observations &bull; ID: {twin?.id || 'TWIN-ACTIVE'}
          </p>
        </div>
        <div className="flex items-center gap-2">
          <span className="text-xs font-semibold px-3 py-1 rounded-full bg-teal-50 text-teal-700 border border-teal-200">
            Twin Status: {twin?.healthStatus || 'NO_DATA'}
          </span>
          <span className="text-xs font-mono text-slate-400">
            Observations Synced: {twin?.totalObservationsCount || 0}
          </span>
          <span className="text-xs text-slate-400">
            Latest observation: {twin?.latestObservationTime ? new Date(twin.latestObservationTime).toLocaleString() : 'None'}
          </span>
        </div>
      </div>

      {/* Main Digital Twin Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left: Avatar Representation & Core Parameters */}
        <div className="bg-gradient-to-b from-slate-900 via-slate-800 to-slate-950 text-white p-7 rounded-3xl shadow-xl flex flex-col items-center text-center relative overflow-hidden">
          <div className="absolute top-4 left-4 inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-teal-500/10 border border-teal-500/20 text-[11px] font-semibold text-teal-300">
            <Sparkles className="w-3 h-3 text-teal-400" /> Digital Twin Mesh
          </div>

          {/* Futuristic Anatomical Model Representation */}
          <div className="my-8 relative w-48 h-64 flex items-center justify-center">
            <div className="absolute inset-0 bg-teal-500/10 rounded-full blur-2xl" />
            <svg
              className="w-full h-full text-teal-400 drop-shadow-[0_0_15px_rgba(45,212,191,0.4)] transition-all duration-500"
              viewBox="0 0 100 160"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
            >
              {/* Head */}
              <circle cx="50" cy="20" r="14" className="stroke-teal-300" fill="#0f172a" />
              {/* Torso */}
              <path d="M35 38 L65 38 L60 85 L40 85 Z" className="stroke-teal-400" fill="#134e4a" fillOpacity="0.3" />
              {/* Heart indicator node */}
              <circle cx="46" cy="52" r="4" className="fill-rose-500 stroke-rose-300 animate-pulse" />
              {/* Arms */}
              <path d="M35 38 L18 70 L22 100" className="stroke-teal-300/80" />
              <path d="M65 38 L82 70 L78 100" className="stroke-teal-300/80" />
              {/* Legs */}
              <path d="M42 85 L40 145 L35 155" className="stroke-teal-400/80" />
              <path d="M58 85 L60 145 L65 155" className="stroke-teal-400/80" />
            </svg>
          </div>

          <div className="w-full space-y-2 text-xs">
            <div className="flex justify-between py-1.5 border-b border-slate-700/60">
              <span className="text-slate-400">Demographics</span>
              <span className="font-semibold text-teal-200">
                {twin?.age || '--'} yrs, {twin?.gender || '--'}
              </span>
            </div>
            <div className="flex justify-between py-1.5 border-b border-slate-700/60">
              <span className="text-slate-400">Profile Height / Weight</span>
              <span className="font-semibold text-teal-200">
                {twin?.height || '--'} cm / {twin?.weight || '--'} kg
              </span>
            </div>
            <div className="flex justify-between py-1.5 border-b border-slate-700/60">
              <span className="text-slate-400">Profile BMI</span>
              <span className="font-semibold text-teal-200">
                {twin?.bmi || '--'} ({twin?.bmiCategory || '--'})
              </span>
            </div>
            <div className="flex justify-between py-1.5">
              <span className="text-slate-400">Active Alert Count</span>
              <span className="font-bold text-amber-400">
                {twin?.activeAlertCount || 0} alerts
              </span>
            </div>
          </div>
        </div>

        {/* Right 2 Columns: Physiological Organ Systems Breakdown */}
        <div className="lg:col-span-2 space-y-5">
          {/* Cardiovascular System Card */}
          <div className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm space-y-3">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2.5">
                <div className="w-9 h-9 rounded-xl bg-rose-50 text-rose-600 flex items-center justify-center">
                  <Heart className="w-5 h-5" />
                </div>
                <div>
                  <h3 className="text-sm font-bold text-slate-800">Cardiovascular Organ System</h3>
                  <p className="text-[11px] text-slate-400">Recorded blood pressure and pulse measurements</p>
                </div>
              </div>
              <span
                className={`text-[11px] font-bold px-2.5 py-0.5 rounded-full ${
                  twin?.systolicBp == null && twin?.heartRate == null
                    ? 'bg-slate-100 text-slate-600'
                    : 'bg-slate-100 text-slate-700'
                }`}
              >
                {twin?.systolicBp == null && twin?.heartRate == null ? 'Not recorded' : 'Measurements recorded'}
              </span>
            </div>

            <div className="grid grid-cols-2 sm:grid-cols-3 gap-3 pt-2">
              <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100 text-xs">
                <span className="text-slate-400 block text-[10px]">Systolic Pressure</span>
                <span className="text-lg font-bold text-slate-800">{twin?.systolicBp || '--'}</span>
                <span className="text-slate-400 text-[10px] ml-1">mmHg</span>
              </div>
              <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100 text-xs">
                <span className="text-slate-400 block text-[10px]">Diastolic Pressure</span>
                <span className="text-lg font-bold text-slate-800">{twin?.diastolicBp || '--'}</span>
                <span className="text-slate-400 text-[10px] ml-1">mmHg</span>
              </div>
              <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100 text-xs">
                <span className="text-slate-400 block text-[10px]">Resting Pulse Rate</span>
                <span className="text-lg font-bold text-slate-800">{twin?.heartRate || '--'}</span>
                <span className="text-slate-400 text-[10px] ml-1">bpm</span>
              </div>
            </div>
          </div>

          {/* Metabolic & Endocrine System Card */}
          <div className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm space-y-3">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2.5">
                <div className="w-9 h-9 rounded-xl bg-amber-50 text-amber-600 flex items-center justify-center">
                  <Droplets className="w-5 h-5" />
                </div>
                <div>
                  <h3 className="text-sm font-bold text-slate-800">Metabolic &amp; Endocrine Status</h3>
                  <p className="text-[11px] text-slate-400">Recorded glucose and anthropometric measurements</p>
                </div>
              </div>
              <span
                className={`text-[11px] font-bold px-2.5 py-0.5 rounded-full ${
                  twin?.bloodGlucose == null
                    ? 'bg-slate-100 text-slate-600'
                    : 'bg-slate-100 text-slate-700'
                }`}
              >
                {twin?.bloodGlucose == null ? 'Not recorded' : 'Measurement recorded'}
              </span>
            </div>

            <div className="grid grid-cols-2 sm:grid-cols-3 gap-3 pt-2">
              <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100 text-xs">
                <span className="text-slate-400 block text-[10px]">Plasma Glucose</span>
                <span className="text-lg font-bold text-slate-800">{twin?.bloodGlucose || '--'}</span>
                <span className="text-slate-400 text-[10px] ml-1">mg/dL</span>
              </div>
              <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100 text-xs">
                <span className="text-slate-400 block text-[10px]">Profile BMI</span>
                <span className="text-lg font-bold text-slate-800">{twin?.bmi || '--'}</span>
                <span className="text-slate-400 text-[10px] ml-1">{twin?.bmiCategory || ''}</span>
              </div>
              <div className="p-3 bg-slate-50 rounded-2xl border border-slate-100 text-xs">
                <span className="text-slate-400 block text-[10px]">Recorded Weight</span>
                <span className="text-lg font-bold text-slate-800">{twin?.weight || '--'}</span>
                <span className="text-slate-400 text-[10px] ml-1">kg</span>
              </div>
            </div>
          </div>

          {/* Respiratory & Thermal Homeostasis */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="bg-white p-5 rounded-3xl border border-slate-200/80 shadow-sm space-y-2">
              <div className="flex items-center gap-2 text-cyan-600">
                <Wind className="w-5 h-5" />
                <h4 className="font-bold text-slate-800 text-xs">Respiratory Oxygenation</h4>
              </div>
              <div className="flex items-baseline space-x-2">
                <span className="text-2xl font-extrabold text-slate-800">
                  {twin?.oxygenSaturation || '--'}%
                </span>
                <span className="text-xs text-slate-400">SpO2</span>
              </div>
              <p className="text-[11px] text-slate-500">
                Threshold alerts, if any, are educational and depend on configured monitoring rules.
              </p>
            </div>

            <div className="bg-white p-5 rounded-3xl border border-slate-200/80 shadow-sm space-y-2">
              <div className="flex items-center gap-2 text-orange-600">
                <Thermometer className="w-5 h-5" />
                <h4 className="font-bold text-slate-800 text-xs">Thermal Homeostasis</h4>
              </div>
              <div className="flex items-baseline space-x-2">
                <span className="text-2xl font-extrabold text-slate-800">
                  {twin?.bodyTemperature || '--'}°C
                </span>
                <span className="text-xs text-slate-400">Core Temp</span>
              </div>
              <p className="text-[11px] text-slate-500">
                Threshold alerts, if any, are educational and are not a clinical assessment.
              </p>
            </div>
          </div>

          {/* Current Symptoms List */}
          <div className="bg-white p-5 rounded-3xl border border-slate-200/80 shadow-sm">
            <h4 className="text-xs font-bold uppercase tracking-wider text-slate-500 mb-2">
              Active Reported Symptoms
            </h4>
            {twin?.currentSymptoms && twin.currentSymptoms.length > 0 ? (
              <div className="flex flex-wrap gap-2">
                {twin.currentSymptoms.map((sym, idx) => (
                  <span
                    key={idx}
                    className="px-3 py-1 bg-amber-50 text-amber-800 border border-amber-200 rounded-full text-xs font-semibold"
                  >
                    {sym}
                  </span>
                ))}
              </div>
            ) : (
              <p className="text-xs text-slate-400">No symptoms were reported in the latest observation.</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default DigitalTwinPage;
