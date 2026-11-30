export const getApiErrorMessage = (error, fallback = 'An unexpected error occurred.') => {
  if (error?.response?.data?.error === 'ML Microservice Error') {
    return 'Prediction service is temporarily unavailable. Please try again later.';
  }

  const validationErrors = error?.response?.data?.validationErrors;
  if (Array.isArray(validationErrors) && validationErrors.length > 0) {
    return validationErrors.join('; ');
  }
  return error?.response?.data?.message || fallback;
};
