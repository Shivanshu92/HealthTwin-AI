import React, { useEffect, useState } from 'react';
import axiosClient from '../../api/axiosClient';
import { Cpu, ChevronDown, ChevronUp, CheckCircle, AlertCircle } from 'lucide-react';

/**
 * ModelInfoBadge — Fetches and displays ML model metadata from /api/predictions/model-info.
 * Shows service version, algorithm names, and evaluation metrics in a collapsible card.
 */
const ModelInfoBadge = ({ onAvailabilityChange }) => {
  const [info, setInfo] = useState(null);
  const [expanded, setExpanded] = useState(false);
  const [error, setError] = useState(false);

  useEffect(() => {
    let active = true;
    axiosClient.get('/predictions/model-info')
      .then(res => {
        if (!active) return;
        setInfo(res.data);
        onAvailabilityChange?.(res.data?.status === 'OPERATIONAL');
      })
      .catch(() => {
        if (!active) return;
        setError(true);
        onAvailabilityChange?.(false);
      });

    return () => {
      active = false;
    };
  }, [onAvailabilityChange]);

  if (error || (info && info.status !== 'OPERATIONAL')) {
    return (
      <div className="flex items-center gap-2 px-3 py-1.5 rounded-xl bg-rose-50 border border-rose-200 text-rose-700 text-xs">
        <AlertCircle className="w-3.5 h-3.5" />
        <span>Prediction service unavailable. Please try again later.</span>
      </div>
    );
  }

  if (!info) {
    return (
      <div className="flex items-center gap-2 px-3 py-1.5 rounded-xl bg-slate-100 border border-slate-200 text-slate-500 text-xs animate-pulse">
        <Cpu className="w-3.5 h-3.5" />
        <span>Loading model metadata...</span>
      </div>
    );
  }

  const diabeticModel = info.models?.diabetes;
  const heartModel = info.models?.heart_disease;

  return (
    <div className="rounded-2xl border border-purple-200 bg-purple-50/60 overflow-hidden">
      {/* Header Row */}
      <button
        onClick={() => setExpanded(v => !v)}
        className="w-full flex items-center justify-between gap-3 px-4 py-2.5 text-xs hover:bg-purple-50 transition-colors"
      >
        <div className="flex items-center gap-2 text-purple-800">
          <Cpu className="w-3.5 h-3.5 text-purple-600" />
          <span className="font-bold">{info.serviceName}</span>
          <span className="px-2 py-0.5 rounded-full bg-purple-100 text-purple-700 font-mono text-[10px] border border-purple-200">
            v{info.version}
          </span>
          <span className={`flex items-center gap-1 text-[10px] font-semibold ${
            info.status === 'OPERATIONAL' ? 'text-emerald-700' : 'text-amber-700'
          }`}>
            {info.status === 'OPERATIONAL'
              ? <CheckCircle className="w-3 h-3" />
              : <AlertCircle className="w-3 h-3" />}
            {info.status}
          </span>
        </div>
        {expanded
          ? <ChevronUp className="w-3.5 h-3.5 text-purple-500" />
          : <ChevronDown className="w-3.5 h-3.5 text-purple-500" />}
      </button>

      {/* Expanded detail rows */}
      {expanded && (
        <div className="px-4 pb-4 pt-1 grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs border-t border-purple-100">
          <p className="sm:col-span-2 text-amber-800">
            Stored benchmark metrics are exploratory: candidate selection used the held-out test split, so they are not independent performance estimates.
          </p>
          {/* Diabetes model card */}
          {diabeticModel && (
            <div className="bg-white rounded-xl border border-purple-100 p-3 space-y-1.5">
              <span className="font-bold text-purple-700 uppercase tracking-wider text-[10px]">Diabetes Model</span>
              <div className="text-slate-700">
                Algorithm: <span className="font-semibold">{diabeticModel.algorithm}</span>
              </div>
              {diabeticModel.metrics && Object.keys(diabeticModel.metrics).length > 0 && (
                <div className="grid grid-cols-2 gap-1 mt-1">
                  {Object.entries(diabeticModel.metrics).map(([k, v]) => (
                    <div key={k} className="bg-purple-50 rounded-lg px-2 py-1">
                      <span className="text-slate-400 text-[10px] block capitalize">{k.replace(/_/g, ' ')}</span>
                      <span className="font-mono font-bold text-purple-800">{typeof v === 'number' ? (v > 1 ? v.toFixed(0) : (v * 100).toFixed(1) + '%') : v}</span>
                    </div>
                  ))}
                </div>
              )}
              {diabeticModel.features && diabeticModel.features.length > 0 && (
                <div className="text-slate-500 text-[10px] mt-1">
                  Features: {diabeticModel.features.join(', ')}
                </div>
              )}
            </div>
          )}

          {/* Heart disease model card */}
          {heartModel && (
            <div className="bg-white rounded-xl border border-rose-100 p-3 space-y-1.5">
              <span className="font-bold text-rose-700 uppercase tracking-wider text-[10px]">Heart Disease Model</span>
              <div className="text-slate-700">
                Algorithm: <span className="font-semibold">{heartModel.algorithm}</span>
              </div>
              {heartModel.metrics && Object.keys(heartModel.metrics).length > 0 && (
                <div className="grid grid-cols-2 gap-1 mt-1">
                  {Object.entries(heartModel.metrics).map(([k, v]) => (
                    <div key={k} className="bg-rose-50 rounded-lg px-2 py-1">
                      <span className="text-slate-400 text-[10px] block capitalize">{k.replace(/_/g, ' ')}</span>
                      <span className="font-mono font-bold text-rose-800">{typeof v === 'number' ? (v > 1 ? v.toFixed(0) : (v * 100).toFixed(1) + '%') : v}</span>
                    </div>
                  ))}
                </div>
              )}
              {heartModel.features && heartModel.features.length > 0 && (
                <div className="text-slate-500 text-[10px] mt-1">
                  Features: {heartModel.features.join(', ')}
                </div>
              )}
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default ModelInfoBadge;
