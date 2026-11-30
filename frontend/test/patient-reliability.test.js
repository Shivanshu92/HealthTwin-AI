import test from 'node:test';
import assert from 'node:assert/strict';
import { getObservationStatus, getLatestObservationId } from '../src/utils/observationStatus.js';
import { buildOptionalNumericFields } from '../src/utils/optionalNumericFields.js';
import { getPredictionServiceState } from '../src/utils/predictionServiceStatus.js';
import { getApiErrorMessage } from '../src/api/errorMessage.js';

test('observation status distinguishes current, historical, and out-of-order readings', () => {
  assert.equal(getObservationStatus({ id: 'obs-current' }, 'obs-current'), 'Current');
  assert.equal(getObservationStatus({ id: 'obs-old' }, 'obs-current'), 'Historical');
  assert.equal(getObservationStatus({ id: 'obs-stale', outOfOrder: true }, 'obs-current'), 'Outdated');
});

test('current observation is selected from non-out-of-order readings', () => {
  const observations = [
    { id: 'obs-old', recordedAt: '2026-11-25T10:00:00Z' },
    { id: 'obs-outdated', recordedAt: '2026-11-26T09:00:00Z', outOfOrder: true },
    { id: 'obs-current', recordedAt: '2026-11-26T08:00:00Z' },
  ];

  assert.equal(getLatestObservationId(observations), 'obs-current');
});

test('prediction empty state reflects unavailable and checking service states', () => {
  assert.equal(getPredictionServiceState(false).title, 'Prediction service unavailable');
  assert.equal(getPredictionServiceState(null).title, 'Checking prediction service');
  assert.equal(getPredictionServiceState(true).title, 'Inference Ready');
});

test('optional numeric prediction fields are omitted when blank and never include non-finite values', () => {
  assert.deepEqual(
    buildOptionalNumericFields({
      skinThickness: '',
      insulin: '75.0',
      diabetesPedigreeFunction: '0.25',
    }),
    {
      insulin: 75,
      diabetesPedigreeFunction: 0.25,
    }
  );
  assert.deepEqual(
    buildOptionalNumericFields({
      skinThickness: '',
      insulin: '',
      diabetesPedigreeFunction: '',
    }),
    {}
  );
  assert.throws(
    () => buildOptionalNumericFields({ insulin: 'NaN' }),
    /insulin must be a finite number/
  );
});

test('ML outage errors do not expose internal transport details', () => {
  const error = {
    response: {
      data: {
        error: 'ML Microservice Error',
        message: 'Connection refused at http://127.0.0.1:8001/predict',
      },
    },
  };

  assert.equal(
    getApiErrorMessage(error),
    'Prediction service is temporarily unavailable. Please try again later.'
  );
});
