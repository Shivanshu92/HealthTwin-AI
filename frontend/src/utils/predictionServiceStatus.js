export const getPredictionServiceState = (isAvailable) => {
  if (isAvailable === false) {
    return {
      title: 'Prediction service unavailable',
      message: 'Risk estimates cannot be generated right now. Please try again later.',
    };
  }

  if (isAvailable === true) {
    return {
      title: 'Inference Ready',
      message: 'Adjust the input values and submit to request an estimate.',
    };
  }

  return {
    title: 'Checking prediction service',
    message: 'Prediction service availability is being checked.',
  };
};
