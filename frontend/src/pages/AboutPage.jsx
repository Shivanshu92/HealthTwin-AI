import React from 'react';
import { Activity, Brain, Shield, FileText, CheckCircle, Database } from 'lucide-react';

const AboutPage = () => {
  return (
    <div className="min-h-screen bg-slate-50 py-12 px-4 sm:px-6 lg:px-8">
      <div className="max-w-4xl mx-auto space-y-8">
        <div className="bg-white p-8 rounded-3xl border border-slate-200/80 shadow-sm">
          <div className="flex items-center gap-3 mb-4">
            <div className="w-10 h-10 rounded-xl bg-teal-50 border border-teal-100 flex items-center justify-center text-teal-600">
              <Activity className="w-6 h-6" />
            </div>
            <div>
              <h1 className="text-2xl font-bold text-slate-900">About HealthTwin AI</h1>
              <p className="text-xs text-slate-500 font-mono">B.Tech Final-Year Capstone Project &bull; AI &amp; Machine Learning</p>
            </div>
          </div>

          <p className="text-slate-600 text-sm leading-relaxed mb-4">
            <strong>HealthTwin AI</strong> is an intelligent digital twin platform for continuous patient health state monitoring, physiological parameter trajectory tracking, and explainable disease-risk estimation. By maintaining an updated digital counterpart of each patient, the system provides clinical decision support while ensuring rigorous privacy boundaries between patients and healthcare providers.
          </p>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mt-6">
            <div className="p-4 rounded-2xl bg-slate-50 border border-slate-200">
              <h3 className="font-bold text-sm text-slate-800 flex items-center gap-2 mb-2">
                <Brain className="w-4 h-4 text-purple-600" /> Machine Learning Datasets
              </h3>
              <ul className="text-xs text-slate-600 space-y-1.5">
                <li>&bull; <strong>Diabetes Task:</strong> Pima Indians Diabetes Dataset (768 records, 8 clinical features, Logistic Regression pipeline).</li>
                <li>&bull; <strong>Heart Disease Task:</strong> UCI Cleveland Heart Disease Dataset (303 records, 13 features, 120-tree Random Forest ensemble).</li>
              </ul>
            </div>

            <div className="p-4 rounded-2xl bg-slate-50 border border-slate-200">
              <h3 className="font-bold text-sm text-slate-800 flex items-center gap-2 mb-2">
                <Shield className="w-4 h-4 text-rose-600" /> Alert Threshold Matrix
              </h3>
              <ul className="text-xs text-slate-600 space-y-1.5">
                <li>&bull; <strong>Hypertensive Crisis:</strong> BP &ge; 180/120 mmHg (Critical)</li>
                <li>&bull; <strong>Hypoxemia:</strong> SpO2 &lt; 90% (Critical) / &lt; 95% (Warning)</li>
                <li>&bull; <strong>Blood Glucose:</strong> &ge; 250 mg/dL (Critical) / &ge; 180 mg/dL (Warning)</li>
                <li>&bull; <strong>Heart Rate:</strong> &gt; 120 bpm (Tachycardia) / &lt; 50 bpm (Bradycardia)</li>
              </ul>
            </div>
          </div>
        </div>

        <div className="bg-amber-50 p-6 rounded-3xl border border-amber-200 text-xs text-amber-900 space-y-2">
          <h4 className="font-bold text-sm text-amber-950 flex items-center gap-2">
            Academic Prototype Notice &amp; Clinical Disclaimer
          </h4>
          <p className="leading-relaxed">
            This platform is strictly an academic demonstration and decision-support prototype. The machine learning risk scores, feature attributions, and threshold alerts do not constitute medical diagnoses, certified prognoses, or physician directives. Stored benchmark metrics are exploratory; model selection used the held-out test split and the metrics are not independent performance estimates. All clinical evaluations must be conducted by qualified medical professionals.
          </p>
        </div>
      </div>
    </div>
  );
};

export default AboutPage;
