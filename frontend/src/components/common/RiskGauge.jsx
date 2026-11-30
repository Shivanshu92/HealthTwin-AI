import React from 'react';

const RiskGauge = ({ score = 0, level = 'LOW', title = 'Estimated Risk' }) => {
  const percentage = Math.min(100, Math.max(0, Math.round(score * 100)));

  const getTheme = () => {
    switch (level?.toUpperCase()) {
      case 'HIGH':
        return {
          color: 'text-rose-600',
          bg: 'bg-rose-50',
          border: 'border-rose-200',
          badge: 'bg-rose-100 text-rose-800',
          gradient: 'from-rose-500 to-red-600',
        };
      case 'MODERATE':
        return {
          color: 'text-amber-600',
          bg: 'bg-amber-50',
          border: 'border-amber-200',
          badge: 'bg-amber-100 text-amber-800',
          gradient: 'from-amber-400 to-amber-500',
        };
      default:
        return {
          color: 'text-emerald-600',
          bg: 'bg-emerald-50',
          border: 'border-emerald-200',
          badge: 'bg-emerald-100 text-emerald-800',
          gradient: 'from-emerald-400 to-teal-500',
        };
    }
  };

  const theme = getTheme();

  return (
    <div className={`p-5 rounded-2xl border ${theme.border} ${theme.bg} flex flex-col items-center text-center shadow-sm transition-all`}>
      <span className="text-xs font-semibold uppercase tracking-wider text-slate-500 mb-2">
        {title}
      </span>

      <div className="relative w-36 h-36 flex items-center justify-center my-2">
        <svg className="w-full h-full transform -rotate-90" viewBox="0 0 100 100">
          <circle
            cx="50"
            cy="50"
            r="42"
            stroke="currentColor"
            strokeWidth="10"
            fill="transparent"
            className="text-slate-200/80"
          />
          <circle
            cx="50"
            cy="50"
            r="42"
            stroke="currentColor"
            strokeWidth="10"
            strokeDasharray={264}
            strokeDashoffset={264 - (264 * percentage) / 100}
            strokeLinecap="round"
            fill="transparent"
            className={`${theme.color} transition-all duration-1000 ease-out`}
          />
        </svg>
        <div className="absolute flex flex-col items-center">
          <span className="text-3xl font-extrabold text-slate-800">
            {percentage}%
          </span>
          <span className="text-xs font-medium text-slate-500">Probability</span>
        </div>
      </div>

      <div className="mt-2">
        <span className={`px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wide ${theme.badge}`}>
          {level} Risk Category
        </span>
      </div>
      <p className="text-xs text-slate-500 mt-2 max-w-xs">
        Calibrated model estimate based on physiological parameters.
      </p>
    </div>
  );
};

export default RiskGauge;
