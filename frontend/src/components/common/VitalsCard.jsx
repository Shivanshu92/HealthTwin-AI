import React from 'react';
import { Activity, Heart, Droplets, Wind, Thermometer, Scale, AlertCircle, CheckCircle2 } from 'lucide-react';

const VitalsCard = ({ title, value, unit, status, iconType, subtitle }) => {
  const displayStatus = value === null || value === undefined ? 'UNKNOWN' : (status || 'UNKNOWN');

  const getIcon = () => {
    switch (iconType) {
      case 'heart':
        return <Heart className="w-5 h-5 text-rose-500" />;
      case 'bloodPressure':
        return <Activity className="w-5 h-5 text-indigo-500" />;
      case 'glucose':
        return <Droplets className="w-5 h-5 text-amber-500" />;
      case 'spo2':
        return <Wind className="w-5 h-5 text-cyan-500" />;
      case 'temperature':
        return <Thermometer className="w-5 h-5 text-orange-500" />;
      case 'bmi':
        return <Scale className="w-5 h-5 text-teal-500" />;
      default:
        return <Activity className="w-5 h-5 text-teal-500" />;
    }
  };

  const getStatusBadge = () => {
    switch (displayStatus?.toUpperCase()) {
      case 'CRITICAL':
        return (
          <span className="inline-flex items-center gap-1 text-[11px] font-bold text-rose-700 bg-rose-50 border border-rose-200 px-2 py-0.5 rounded-full">
            <AlertCircle className="w-3 h-3" /> Critical
          </span>
        );
      case 'WARNING':
      case 'ATTENTION_REQUIRED':
        return (
          <span className="inline-flex items-center gap-1 text-[11px] font-bold text-amber-700 bg-amber-50 border border-amber-200 px-2 py-0.5 rounded-full">
            <AlertCircle className="w-3 h-3" /> Elevated
          </span>
        );
      case 'RECORDED':
        return (
          <span className="inline-flex items-center gap-1 text-[11px] font-bold text-slate-600 bg-slate-50 border border-slate-200 px-2 py-0.5 rounded-full">
            Recorded
          </span>
        );
      case 'UNKNOWN':
      case 'NO_DATA':
        return (
          <span className="inline-flex items-center gap-1 text-[11px] font-bold text-slate-500 bg-slate-50 border border-slate-200 px-2 py-0.5 rounded-full">
            Not recorded
          </span>
        );
      default:
        return (
          <span className="inline-flex items-center gap-1 text-[11px] font-bold text-emerald-700 bg-emerald-50 border border-emerald-200 px-2 py-0.5 rounded-full">
            <CheckCircle2 className="w-3 h-3" /> No alert
          </span>
        );
    }
  };

  return (
    <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm hover:shadow transition-all duration-200">
      <div className="flex items-center justify-between mb-3">
        <div className="w-10 h-10 rounded-xl bg-slate-50 border border-slate-100 flex items-center justify-center">
          {getIcon()}
        </div>
        {getStatusBadge()}
      </div>

      <span className="text-xs font-medium text-slate-500 block mb-1">
        {title}
      </span>

      <div className="flex items-baseline space-x-1.5">
        <span className="text-2xl font-bold text-slate-800 tracking-tight">
          {value !== null && value !== undefined ? value : '--'}
        </span>
        {unit && <span className="text-xs font-medium text-slate-400">{unit}</span>}
      </div>

      {subtitle && (
        <p className="text-[11px] text-slate-400 mt-2 truncate">
          {subtitle}
        </p>
      )}
    </div>
  );
};

export default VitalsCard;
