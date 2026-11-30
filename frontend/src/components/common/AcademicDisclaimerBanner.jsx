import React, { useState } from 'react';
import { AlertTriangle, Info, X } from 'lucide-react';

const AcademicDisclaimerBanner = () => {
  const [dismissed, setDismissed] = useState(false);

  if (dismissed) return null;

  return (
    <div className="bg-gradient-to-r from-amber-50 to-orange-50 border-b border-amber-200 px-4 py-2 text-xs text-amber-900 flex items-center justify-between shadow-inner">
      <div className="flex items-center space-x-2 max-w-5xl mx-auto">
        <AlertTriangle className="w-4 h-4 text-amber-600 flex-shrink-0" />
        <span>
          <strong className="font-semibold">Academic Decision-Support Prototype:</strong> HealthTwin AI is designed for academic research, digital twin demonstration, and educational disease-risk estimation. It does <strong>not</strong> provide clinically certified medical diagnoses. Always consult licensed healthcare professionals for medical advice.
        </span>
      </div>
      <button
        onClick={() => setDismissed(true)}
        className="text-amber-700 hover:text-amber-900 ml-4 p-1 rounded hover:bg-amber-100 transition-colors"
        title="Dismiss notice"
      >
        <X className="w-3.5 h-3.5" />
      </button>
    </div>
  );
};

export default AcademicDisclaimerBanner;
