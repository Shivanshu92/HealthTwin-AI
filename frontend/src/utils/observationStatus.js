export const getLatestObservationId = (observations = []) => {
  let latestObservation = null;
  let latestTimestamp = Number.NEGATIVE_INFINITY;

  for (const observation of observations) {
    if (!observation?.id || observation.outOfOrder) continue;

    const timestamp = Date.parse(observation.recordedAt);
    if (!Number.isFinite(timestamp) || timestamp <= latestTimestamp) continue;

    latestObservation = observation;
    latestTimestamp = timestamp;
  }

  return latestObservation?.id || null;
};

export const getObservationStatus = (observation, latestObservationId) => {
  if (observation?.outOfOrder) return 'Outdated';
  return observation?.id === latestObservationId ? 'Current' : 'Historical';
};
