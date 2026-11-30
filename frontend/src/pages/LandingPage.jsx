import React from 'react';
import { Link } from 'react-router-dom';
import {
  Activity,
  Brain,
  ShieldCheck,
  LineChart,
  Users,
  CheckCircle,
  ArrowRight,
  Database,
  Cpu,
  Layers,
  HeartPulse
} from 'lucide-react';

const LandingPage = () => {
  return (
    <div className="min-h-screen bg-slate-50">
      {/* Hero Section */}
      <section className="relative overflow-hidden bg-gradient-to-b from-teal-900 via-slate-900 to-slate-950 text-white pt-20 pb-28 px-4 sm:px-6 lg:px-8">
        <div className="absolute inset-0 opacity-10 bg-[radial-gradient(#2dd4bf_1px,transparent_1px)] [background-size:16px_16px]" />
        
        <div className="max-w-5xl mx-auto relative z-10 text-center">
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-teal-500/10 border border-teal-500/20 text-teal-300 text-xs font-semibold mb-6">
            <HeartPulse className="w-4 h-4 text-teal-400" />
            Final-Year Capstone Project &bull; B.Tech CSE (AI & ML)
          </div>

          <h1 className="text-4xl sm:text-6xl font-extrabold tracking-tight leading-tight">
            Digital Twin-Based Intelligent Patient Monitoring &amp; Disease Prediction
          </h1>

          <p className="mt-6 text-lg sm:text-xl text-slate-300 max-w-3xl mx-auto leading-relaxed">
            <strong className="text-white">HealthTwin AI</strong> maintains a digital representation from recorded patient observations, applies configured threshold alerts, and estimates disease risks using explainable machine learning.
          </p>

          <div className="mt-10 flex flex-wrap items-center justify-center gap-4">
            <Link
              to="/login"
              className="inline-flex items-center gap-2 px-6 py-3.5 rounded-xl bg-teal-500 hover:bg-teal-400 text-slate-950 font-bold text-base shadow-lg shadow-teal-500/25 transition-all transform hover:-translate-y-0.5"
            >
              Launch Platform Portal
              <ArrowRight className="w-5 h-5" />
            </Link>
            <Link
              to="/about"
              className="inline-flex items-center gap-2 px-6 py-3.5 rounded-xl bg-slate-800/80 hover:bg-slate-700/80 text-white font-medium text-base border border-slate-700 transition-all"
            >
              View System Architecture
            </Link>
          </div>
        </div>
      </section>

      {/* Core Architectural Pillars */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 -mt-14 relative z-20">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div className="bg-white p-7 rounded-2xl border border-slate-200/80 shadow-md">
            <div className="w-12 h-12 rounded-xl bg-teal-50 border border-teal-100 flex items-center justify-center text-teal-600 mb-5">
              <Activity className="w-6 h-6" />
            </div>
            <h3 className="text-xl font-bold text-slate-900 mb-2">Physiological Digital Twin</h3>
            <p className="text-slate-600 text-sm leading-relaxed">
              Maintains an evolving digital representation of the patient's physical state, automatically updating BMI, tracking blood pressure, glucose, heart rate, and oxygen saturation over time.
            </p>
          </div>

          <div className="bg-white p-7 rounded-2xl border border-slate-200/80 shadow-md">
            <div className="w-12 h-12 rounded-xl bg-indigo-50 border border-indigo-100 flex items-center justify-center text-indigo-600 mb-5">
              <Brain className="w-6 h-6" />
            </div>
            <h3 className="text-xl font-bold text-slate-900 mb-2">Explainable ML Prediction</h3>
            <p className="text-slate-600 text-sm leading-relaxed">
              Estimates diabetes and cardiovascular disease risks using scikit-learn models trained on genuine UCI and Pima benchmark datasets with directional feature contribution breakdowns.
            </p>
          </div>

          <div className="bg-white p-7 rounded-2xl border border-slate-200/80 shadow-md">
            <div className="w-12 h-12 rounded-xl bg-rose-50 border border-rose-100 flex items-center justify-center text-rose-600 mb-5">
              <ShieldCheck className="w-6 h-6" />
            </div>
            <h3 className="text-xl font-bold text-slate-900 mb-2">Rule-Based Alert Engine</h3>
            <p className="text-slate-600 text-sm leading-relaxed">
              Automatically evaluates vitals against configurable clinical threshold matrices (Hypertension, Hypoxia, Tachycardia, Hyperglycemia) and facilitates doctor reviews.
            </p>
          </div>
        </div>
      </section>

      {/* Technology Stack Grid */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20">
        <div className="text-center mb-14">
          <h2 className="text-3xl font-extrabold text-slate-900">
            Enterprise Full-Stack Architecture
          </h2>
          <p className="mt-3 text-slate-600 max-w-2xl mx-auto text-sm">
            Designed and built with modern production standards, decoupling the reactive client from the microservices layer.
          </p>
        </div>

        <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
          <div className="bg-white p-5 rounded-2xl border border-slate-200 text-center">
            <Cpu className="w-8 h-8 text-teal-600 mx-auto mb-3" />
            <h4 className="font-bold text-slate-800 text-base">Spring Boot 3</h4>
            <p className="text-xs text-slate-500 mt-1">Java 21, Spring Security, JWT, RESTful API, Bean Validation</p>
          </div>

          <div className="bg-white p-5 rounded-2xl border border-slate-200 text-center">
            <Layers className="w-8 h-8 text-cyan-600 mx-auto mb-3" />
            <h4 className="font-bold text-slate-800 text-base">React 18 &amp; Vite</h4>
            <p className="text-xs text-slate-500 mt-1">Tailwind CSS, Recharts, Lucide Icons, Axios, React Router</p>
          </div>

          <div className="bg-white p-5 rounded-2xl border border-slate-200 text-center">
            <Brain className="w-8 h-8 text-purple-600 mx-auto mb-3" />
            <h4 className="font-bold text-slate-800 text-base">Python FastAPI</h4>
            <p className="text-xs text-slate-500 mt-1">scikit-learn, Pandas, Joblib, SHAP, Asynchronous ML Microservice</p>
          </div>

          <div className="bg-white p-5 rounded-2xl border border-slate-200 text-center">
            <Database className="w-8 h-8 text-emerald-600 mx-auto mb-3" />
            <h4 className="font-bold text-slate-800 text-base">MongoDB</h4>
            <p className="text-xs text-slate-500 mt-1">Document store for digital twins, observations, predictions, and alerts</p>
          </div>
        </div>
      </section>

      {/* Role-Based Overview */}
      <section className="bg-slate-100 py-16 border-y border-slate-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center mb-12">
            <h2 className="text-3xl font-extrabold text-slate-900">Dedicated Role Workspaces</h2>
            <p className="mt-2 text-slate-600 text-sm">Strict role-based isolation between patients, doctors, and administrators</p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
            <div className="bg-white p-6 rounded-2xl shadow-sm border border-slate-200">
              <span className="text-xs font-bold text-teal-600 uppercase tracking-wider">Patient Portal</span>
              <h3 className="text-lg font-bold text-slate-800 mt-1 mb-3">Self-Monitoring &amp; Insights</h3>
              <ul className="text-xs text-slate-600 space-y-2">
                <li className="flex items-center gap-2"><CheckCircle className="w-3.5 h-3.5 text-teal-600" /> View dynamic digital twin</li>
                <li className="flex items-center gap-2"><CheckCircle className="w-3.5 h-3.5 text-teal-600" /> Enter daily health observations</li>
                <li className="flex items-center gap-2"><CheckCircle className="w-3.5 h-3.5 text-teal-600" /> Track vital trends over time</li>
                <li className="flex items-center gap-2"><CheckCircle className="w-3.5 h-3.5 text-teal-600" /> Request ML risk predictions</li>
              </ul>
            </div>

            <div className="bg-white p-6 rounded-2xl shadow-sm border border-slate-200">
              <span className="text-xs font-bold text-blue-600 uppercase tracking-wider">Doctor Portal</span>
              <h3 className="text-lg font-bold text-slate-800 mt-1 mb-3">Clinical Oversight</h3>
              <ul className="text-xs text-slate-600 space-y-2">
                <li className="flex items-center gap-2"><CheckCircle className="w-3.5 h-3.5 text-blue-600" /> Review authorized patients</li>
                <li className="flex items-center gap-2"><CheckCircle className="w-3.5 h-3.5 text-blue-600" /> Monitor patient digital twins</li>
                <li className="flex items-center gap-2"><CheckCircle className="w-3.5 h-3.5 text-blue-600" /> Inspect critical alerts &amp; add remarks</li>
                <li className="flex items-center gap-2"><CheckCircle className="w-3.5 h-3.5 text-blue-600" /> Analyze prediction risk curves</li>
              </ul>
            </div>

            <div className="bg-white p-6 rounded-2xl shadow-sm border border-slate-200">
              <span className="text-xs font-bold text-purple-600 uppercase tracking-wider">Admin Portal</span>
              <h3 className="text-lg font-bold text-slate-800 mt-1 mb-3">Governance &amp; Metrics</h3>
              <ul className="text-xs text-slate-600 space-y-2">
                <li className="flex items-center gap-2"><CheckCircle className="w-3.5 h-3.5 text-purple-600" /> Manage user accounts</li>
                <li className="flex items-center gap-2"><CheckCircle className="w-3.5 h-3.5 text-purple-600" /> Activate / deactivate access</li>
                <li className="flex items-center gap-2"><CheckCircle className="w-3.5 h-3.5 text-purple-600" /> Assign patients to doctors</li>
                <li className="flex items-center gap-2"><CheckCircle className="w-3.5 h-3.5 text-purple-600" /> View immutable audit trail logs</li>
              </ul>
            </div>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="bg-slate-900 text-slate-400 py-10 border-t border-slate-800">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 text-center text-xs space-y-2">
          <p className="font-semibold text-slate-300">HealthTwin AI &bull; B.Tech Computer Science &amp; Artificial Intelligence Capstone Project</p>
          <p>Educational and Decision-Support Prototype Only &bull; Not a Certified Medical Diagnostic System</p>
        </div>
      </footer>
    </div>
  );
};

export default LandingPage;
