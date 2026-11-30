import React, { useEffect, useState } from 'react';
import axiosClient from '../../api/axiosClient';
import { AlertTriangle, ShieldCheck, CheckCircle2, Clock, Filter, AlertCircle } from 'lucide-react';
import { getApiErrorMessage } from '../../api/errorMessage';

const AlertsPage = () => {
  const [alerts, setAlerts] = useState([]);
  const [filter, setFilter] = useState('ALL'); // 'ALL', 'CRITICAL', 'WARNING', 'REVIEWED'
  const [loading, setLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState('');

  useEffect(() => {
    fetchAlerts();
  }, []);

  const fetchAlerts = async () => {
    try {
      setLoading(true);
      const res = await axiosClient.get('/alerts/me');
      setAlerts(res.data || []);
      setErrorMsg('');
    } catch (err) {
      setErrorMsg(getApiErrorMessage(err, 'Unable to load health alerts.'));
    } finally {
      setLoading(false);
    }
  };

  const filteredAlerts = alerts.filter((alert) => {
    if (filter === 'CRITICAL') return alert.severity === 'CRITICAL';
    if (filter === 'WARNING') return alert.severity === 'WARNING';
    if (filter === 'REVIEWED') return alert.status === 'REVIEWED' || alert.status === 'RESOLVED';
    return true;
  });

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 pb-4 border-b border-slate-200">
        <div>
          <h1 className="text-2xl font-extrabold text-slate-900 tracking-tight flex items-center gap-2">
            <AlertTriangle className="w-6 h-6 text-amber-500" /> Clinical Alert Center
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Threshold warnings triggered automatically from your physiological vital readings
          </p>
        </div>

        {/* Severity Filters */}
        <div className="flex p-1 bg-slate-200/80 rounded-2xl text-xs font-semibold">
          {['ALL', 'CRITICAL', 'WARNING', 'REVIEWED'].map((f) => (
            <button
              key={f}
              onClick={() => setFilter(f)}
              className={`px-3 py-1.5 rounded-xl transition-all ${
                filter === f
                  ? 'bg-white text-slate-900 shadow-sm'
                  : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              {f}
            </button>
          ))}
        </div>
      </div>

      {errorMsg && (
        <div className="rounded-2xl border border-rose-200 bg-rose-50 p-4 text-xs text-rose-700">
          {errorMsg}
          <button type="button" onClick={fetchAlerts} className="ml-3 font-bold underline">Retry</button>
        </div>
      )}

      {loading ? (
        <div className="flex items-center justify-center py-12">
          <div className="w-8 h-8 border-4 border-teal-500 border-t-transparent rounded-full animate-spin" />
        </div>
      ) : filteredAlerts.length === 0 ? (
        <div className="bg-white p-12 rounded-3xl border border-slate-200 text-center flex flex-col items-center justify-center space-y-3">
          <ShieldCheck className="w-12 h-12 text-emerald-500" />
          <h3 className="text-base font-bold text-slate-800">No Alerts Matching Filter</h3>
          <p className="text-xs text-slate-400 max-w-sm">
            All recorded vital measurements are within established thresholds.
          </p>
        </div>
      ) : (
        <div className="space-y-4">
          {filteredAlerts.map((alert) => (
            <div
              key={alert.id}
              className={`p-6 rounded-3xl border transition-all ${
                alert.severity === 'CRITICAL'
                  ? 'bg-rose-50/70 border-rose-200'
                  : 'bg-amber-50/70 border-amber-200'
              }`}
            >
              <div className="flex items-start justify-between gap-4">
                <div className="space-y-1">
                  <div className="flex items-center gap-2">
                    <span
                      className={`px-2.5 py-0.5 rounded-full text-[10px] font-bold uppercase ${
                        alert.severity === 'CRITICAL'
                          ? 'bg-rose-200 text-rose-900'
                          : 'bg-amber-200 text-amber-900'
                      }`}
                    >
                      {alert.severity}
                    </span>
                    <span className="text-xs font-bold text-slate-800 uppercase tracking-wider">
                      {alert.parameterName} ({alert.observedValue})
                    </span>
                    <span className="text-[10px] text-slate-400 font-mono">
                      Rule: {alert.thresholdRule}
                    </span>
                  </div>

                  <p className="text-sm font-semibold text-slate-900 pt-1">{alert.message}</p>

                  {alert.doctorNotes && (
                    <div className="mt-3 p-3 bg-white/80 rounded-2xl border border-slate-200/60 text-xs">
                      <span className="font-bold text-blue-700 block mb-0.5">
                        Attending Physician Remark:
                      </span>
                      <p className="text-slate-700 italic">{alert.doctorNotes}</p>
                      {alert.reviewedAt && (
                        <span className="text-[10px] text-slate-400 block mt-1">
                          Reviewed on: {new Date(alert.reviewedAt).toLocaleString()}
                        </span>
                      )}
                    </div>
                  )}
                </div>

                <div className="flex flex-col items-end gap-1 flex-shrink-0">
                  <span
                    className={`px-2.5 py-1 rounded-full text-[10px] font-bold uppercase ${
                      alert.status === 'REVIEWED'
                        ? 'bg-blue-100 text-blue-700'
                        : 'bg-amber-100 text-amber-800'
                    }`}
                  >
                    {alert.status}
                  </span>
                  <span className="text-[11px] text-slate-400 flex items-center gap-1 mt-1">
                    <Clock className="w-3 h-3" />
                    {new Date(alert.createdAt).toLocaleDateString()}{' '}
                    {new Date(alert.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                  </span>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default AlertsPage;
