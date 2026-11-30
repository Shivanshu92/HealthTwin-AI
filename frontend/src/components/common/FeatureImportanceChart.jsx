import React from 'react';
import { ArrowUpRight, ArrowDownRight, Minus, HelpCircle } from 'lucide-react';

const FeatureImportanceChart = ({ contributions = [] }) => {
  if (!contributions || contributions.length === 0) {
    return (
      <div className="text-center py-6 text-sm text-slate-400">
        No feature contribution data available.
      </div>
    );
  }

  // Find max importance for normalization
  const maxImportance = Math.max(...contributions.map((c) => c.importance || 0.1), 0.1);

  return (
    <div className="space-y-3">
      <div className="flex items-center justify-between pb-2 border-b border-slate-100">
        <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">
          Feature Factor
        </span>
        <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">
          Model Influence
        </span>
      </div>

      <div className="space-y-2.5">
        {contributions.map((item, idx) => {
          const isRisk = item.impact === 'INCREASES_RISK';
          const isProtective = item.impact === 'DECREASES_RISK';
          const normalizedWidth = Math.min(100, Math.max(8, (item.importance / maxImportance) * 100));

          return (
            <div key={idx} className="bg-slate-50/70 p-2.5 rounded-xl border border-slate-100 hover:bg-slate-50 transition-colors">
              <div className="flex items-center justify-between text-xs mb-1.5">
                <div className="flex items-center space-x-1.5">
                  {isRisk ? (
                    <span className="p-0.5 rounded bg-rose-100 text-rose-600">
                      <ArrowUpRight className="w-3.5 h-3.5" />
                    </span>
                  ) : isProtective ? (
                    <span className="p-0.5 rounded bg-teal-100 text-teal-600">
                      <ArrowDownRight className="w-3.5 h-3.5" />
                    </span>
                  ) : (
                    <span className="p-0.5 rounded bg-slate-200 text-slate-600">
                      <Minus className="w-3.5 h-3.5" />
                    </span>
                  )}
                  <span className="font-semibold text-slate-700 capitalize">
                    {item.feature}
                  </span>
                  <span className="text-slate-400">({item.value})</span>
                </div>
                <div className="flex items-center space-x-1">
                  <span
                    className={`font-semibold ${
                      isRisk ? 'text-rose-600' : isProtective ? 'text-teal-600' : 'text-slate-500'
                    }`}
                  >
                    {isRisk ? '+ Risk' : isProtective ? '- Risk' : 'Neutral'}
                  </span>
                  <span className="text-slate-400 font-mono text-[11px]">
                    {(item.importance * 100).toFixed(1)}%
                  </span>
                </div>
              </div>

              {/* Progress bar */}
              <div className="w-full bg-slate-200/60 rounded-full h-2 overflow-hidden">
                <div
                  className={`h-full rounded-full transition-all duration-700 ${
                    isRisk
                      ? 'bg-gradient-to-r from-orange-400 to-rose-500'
                      : isProtective
                      ? 'bg-gradient-to-r from-teal-400 to-emerald-500'
                      : 'bg-slate-400'
                  }`}
                  style={{ width: `${normalizedWidth}%` }}
                />
              </div>

              {item.description && (
                <p className="text-[11px] text-slate-500 mt-1 pl-5 italic">
                  {item.description}
                </p>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
};

export default FeatureImportanceChart;
