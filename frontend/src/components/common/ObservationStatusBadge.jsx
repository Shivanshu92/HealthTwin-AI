import React from 'react';
import { getObservationStatus } from '../../utils/observationStatus';

const ObservationStatusBadge = ({ observation, latestObservationId }) => {
  const status = getObservationStatus(observation, latestObservationId);
  const styles = status === 'Current'
    ? 'bg-emerald-50 text-emerald-700'
    : status === 'Outdated'
      ? 'bg-amber-50 text-amber-800'
      : 'bg-slate-100 text-slate-600';

  return (
    <span
      aria-label={`Reading status: ${status}`}
      className={`inline-flex px-2 py-0.5 rounded-full text-[10px] font-semibold ${styles}`}
    >
      {status}
    </span>
  );
};

export default ObservationStatusBadge;
