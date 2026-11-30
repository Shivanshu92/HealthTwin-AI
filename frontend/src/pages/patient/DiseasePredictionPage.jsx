import React, { useEffect, useState } from 'react';
import axiosClient from '../../api/axiosClient';
import { getApiErrorMessage } from '../../api/errorMessage';
import RiskGauge from '../../components/common/RiskGauge';
import FeatureImportanceChart from '../../components/common/FeatureImportanceChart';
import ModelInfoBadge from '../../components/common/ModelInfoBadge';
import { buildOptionalNumericFields } from '../../utils/optionalNumericFields';
import { getPredictionServiceState } from '../../utils/predictionServiceStatus';
import {
  Brain,
  Sparkles,
  AlertTriangle,
  History,
  CheckCircle,
  HelpCircle,
  Activity,
  Heart
} from 'lucide-react';

const DiseasePredictionPage = () => {
  const [task, setTask] = useState('DIABETES'); // 'DIABETES' or 'HEART_DISEASE'
  const [loading, setLoading] = useState(false);
  const [predictionResult, setPredictionResult] = useState(null);
  const [history, setHistory] = useState([]);
  const [errorMsg, setErrorMsg] = useState('');
  const [mlAvailable, setMlAvailable] = useState(null);
  const predictionServiceState = getPredictionServiceState(mlAvailable);

  // Diabetes Form Inputs
  const [dPregnancies, setDPregnancies] = useState(0);
  const [dGlucose, setDGlucose] = useState('');
  const [dBloodPressure, setDBloodPressure] = useState('');
  const [dSkinThickness, setDSkinThickness] = useState('');
  const [dInsulin, setDInsulin] = useState('');
  const [dBmi, setDBmi] = useState('');
  const [dPedigree, setDPedigree] = useState('');
  const [dAge, setDAge] = useState('');

  // Heart Disease Form Inputs
  const [hAge, setHAge] = useState('');
  const [hSex, setHSex] = useState(1); // 1 = Male, 0 = Female
  const [hCp, setHCp] = useState(1); // 0-3
  const [hTrestbps, setHTrestbps] = useState('');
  const [hChol, setHChol] = useState('');
  const [hFbs, setHFbs] = useState(0);
  const [hRestecg, setHRestecg] = useState(0);
  const [hThalach, setHThalach] = useState('');
  const [hExang, setHExang] = useState(0);
  const [hOldpeak, setHOldpeak] = useState(1.2);
  const [hSlope, setHSlope] = useState(1);
  const [hCa, setHCa] = useState(0);
  const [hThal, setHThal] = useState(2);

  useEffect(() => {
    fetchDigitalTwinBaseline();
    fetchHistory();
  }, []);

  const fetchDigitalTwinBaseline = async () => {
    try {
      const res = await axiosClient.get('/digital-twins/me');
      const twin = res.data;
      if (twin) {
        if (twin.bloodGlucose) setDGlucose(twin.bloodGlucose);
        if (twin.diastolicBp) setDBloodPressure(twin.diastolicBp);
        if (twin.systolicBp) setHTrestbps(twin.systolicBp);
        if (twin.bmi) setDBmi(twin.bmi);
        if (twin.age) {
          setDAge(twin.age);
          setHAge(twin.age);
        }
        if (twin.gender) {
          setHSex(twin.gender.toUpperCase() === 'FEMALE' ? 0 : 1);
        }
      }
    } catch (err) {
      console.log('Twin baseline load notice:', err.message);
    }
  };

  const fetchHistory = async () => {
    try {
      const res = await axiosClient.get('/predictions/me');
      setHistory(res.data || []);
      setErrorMsg('');
    } catch (err) {
      setErrorMsg(getApiErrorMessage(err, 'Unable to load prediction history.'));
    }
  };

  const handlePredict = async (e) => {
    e.preventDefault();
    setLoading(true);
    setErrorMsg('');
    setPredictionResult(null);

    try {
      let res;
      if (task === 'DIABETES') {
        const payload = {
          pregnancies: parseInt(dPregnancies),
          glucose: parseFloat(dGlucose),
          bloodPressure: parseFloat(dBloodPressure),
          bmi: parseFloat(dBmi),
          age: parseInt(dAge),
          ...buildOptionalNumericFields({
            skinThickness: dSkinThickness,
            insulin: dInsulin,
            diabetesPedigreeFunction: dPedigree,
          }),
        };
        res = await axiosClient.post('/predictions/diabetes', payload);
      } else {
        const payload = {
          age: parseInt(hAge),
          sex: parseInt(hSex),
          cp: parseInt(hCp),
          trestbps: parseFloat(hTrestbps),
          chol: parseFloat(hChol),
          fbs: parseInt(hFbs),
          restecg: parseInt(hRestecg),
          thalach: parseFloat(hThalach),
          exang: parseInt(hExang),
          oldpeak: parseFloat(hOldpeak),
          slope: parseInt(hSlope),
          ca: parseInt(hCa),
          thal: parseInt(hThal),
        };
        res = await axiosClient.post('/predictions/heart-disease', payload);
      }

      setPredictionResult(res.data);
      setMlAvailable(true);
      fetchHistory(); // refresh history table
    } catch (err) {
      if (err?.response?.status === 503) setMlAvailable(false);
      setErrorMsg(getApiErrorMessage(err, 'ML Prediction service returned an error.'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 pb-4 border-b border-slate-200">
        <div>
          <h1 className="text-2xl font-extrabold text-slate-900 tracking-tight flex items-center gap-2">
            <Brain className="w-6 h-6 text-purple-600" /> Explainable Disease Risk Prediction
          </h1>
          <p className="text-xs text-slate-500 mt-1">
            Machine learning decision support trained on benchmark datasets with feature contribution explanations
          </p>
        </div>

        {/* Task Switcher Tabs */}
        <div className="flex p-1 bg-slate-200/80 rounded-2xl">
          <button
            onClick={() => {
              setTask('DIABETES');
              setPredictionResult(null);
            }}
            className={`px-4 py-2 rounded-xl text-xs font-bold transition-all flex items-center gap-1.5 ${
              task === 'DIABETES'
                ? 'bg-white text-purple-700 shadow-sm'
                : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            <Activity className="w-3.5 h-3.5 text-purple-600" /> Diabetes Risk
          </button>
          <button
            onClick={() => {
              setTask('HEART_DISEASE');
              setPredictionResult(null);
            }}
            className={`px-4 py-2 rounded-xl text-xs font-bold transition-all flex items-center gap-1.5 ${
              task === 'HEART_DISEASE'
                ? 'bg-white text-rose-700 shadow-sm'
                : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            <Heart className="w-3.5 h-3.5 text-rose-600" /> Heart Disease Risk
          </button>
        </div>
      </div>

      {/* Model Info Collapsible Banner */}
      <ModelInfoBadge onAvailabilityChange={setMlAvailable} />

      {errorMsg && (
        <div className="p-4 rounded-2xl bg-rose-50 border border-rose-200 text-rose-800 text-xs flex items-center gap-2">
          <AlertTriangle className="w-4 h-4 text-rose-600 flex-shrink-0" />
          <span>{errorMsg}</span>
        </div>
      )}

      {/* Main Grid: Form + Result Visualizer */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* Left Form (7 Cols) */}
        <div className="lg:col-span-7 bg-white p-6 sm:p-7 rounded-3xl border border-slate-200/80 shadow-sm space-y-4">
          <div className="flex items-center justify-between">
            <h3 className="text-sm font-bold text-slate-800 flex items-center gap-2">
              <Sparkles className="w-4 h-4 text-purple-600" />
              {task === 'DIABETES'
                ? 'Diabetes Clinical Parameters (Pima Benchmark)'
                : 'Cardiovascular Parameters (UCI Cleveland Benchmark)'}
            </h3>
            <span className="text-[11px] text-teal-600 bg-teal-50 px-2 py-0.5 rounded-full font-semibold border border-teal-200">
              Pre-filled from Digital Twin
            </span>
          </div>

          <form onSubmit={handlePredict} className="space-y-4">
            {task === 'DIABETES' ? (
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs">
                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Fasting Glucose</label>
                  <input
                    type="number"
                    step="0.1"
                    min="40"
                    max="400"
                    required
                    value={dGlucose}
                    onChange={(e) => setDGlucose(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                  <span className="text-[10px] text-slate-400">mg/dL</span>
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Diastolic BP</label>
                  <input
                    type="number"
                    min="30"
                    max="220"
                    required
                    value={dBloodPressure}
                    onChange={(e) => setDBloodPressure(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                  <span className="text-[10px] text-slate-400">mmHg</span>
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Body Mass Index</label>
                  <input
                    type="number"
                    step="0.1"
                    min="10"
                    max="70"
                    required
                    value={dBmi}
                    onChange={(e) => setDBmi(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                  <span className="text-[10px] text-slate-400">kg/m²</span>
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Age</label>
                  <input
                    type="number"
                    min="1"
                    max="120"
                    required
                    value={dAge}
                    onChange={(e) => setDAge(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                  <span className="text-[10px] text-slate-400">years</span>
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Pregnancies</label>
                  <input
                    type="number"
                    min="0"
                    max="20"
                    value={dPregnancies}
                    onChange={(e) => setDPregnancies(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Serum Insulin</label>
                  <input
                    type="number"
                    step="0.1"
                    min="0"
                    max="900"
                    value={dInsulin}
                    onChange={(e) => setDInsulin(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                  <span className="text-[10px] text-slate-400">μU/mL</span>
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Skin Thickness</label>
                  <input
                    type="number"
                    step="0.1"
                    min="0"
                    max="100"
                    value={dSkinThickness}
                    onChange={(e) => setDSkinThickness(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                  <span className="text-[10px] text-slate-400">mm</span>
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Pedigree Func</label>
                  <input
                    type="number"
                    step="0.01"
                    min="0.05"
                    max="3.0"
                    value={dPedigree}
                    onChange={(e) => setDPedigree(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                  <span className="text-[10px] text-slate-400">score</span>
                </div>
              </div>
            ) : (
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs">
                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Age</label>
                  <input
                    type="number"
                    min="18"
                    max="120"
                    required
                    value={hAge}
                    onChange={(e) => setHAge(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Sex</label>
                  <select
                    value={hSex}
                    onChange={(e) => setHSex(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  >
                    <option value={1}>Male</option>
                    <option value={0}>Female</option>
                  </select>
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Chest Pain (CP)</label>
                  <select
                    value={hCp}
                    onChange={(e) => setHCp(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  >
                    <option value={0}>0: Typical Angina</option>
                    <option value={1}>1: Atypical Angina</option>
                    <option value={2}>2: Non-anginal</option>
                    <option value={3}>3: Asymptomatic</option>
                  </select>
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Resting BP (trestbps)</label>
                  <input
                    type="number"
                    required
                    value={hTrestbps}
                    onChange={(e) => setHTrestbps(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                  <span className="text-[10px] text-slate-400">mmHg</span>
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Cholesterol (chol)</label>
                  <input
                    type="number"
                    required
                    value={hChol}
                    onChange={(e) => setHChol(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                  <span className="text-[10px] text-slate-400">mg/dL</span>
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Max HR (thalach)</label>
                  <input
                    type="number"
                    required
                    value={hThalach}
                    onChange={(e) => setHThalach(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                  <span className="text-[10px] text-slate-400">bpm</span>
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">ST Depression (oldpeak)</label>
                  <input
                    type="number"
                    step="0.1"
                    min="0"
                    max="10"
                    value={hOldpeak}
                    onChange={(e) => setHOldpeak(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  />
                </div>

                <div>
                  <label className="block text-slate-600 font-semibold mb-1">Exercise Angina</label>
                  <select
                    value={hExang}
                    onChange={(e) => setHExang(e.target.value)}
                    className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl"
                  >
                    <option value={0}>No</option>
                    <option value={1}>Yes</option>
                  </select>
                </div>
              </div>
            )}

            <button
              type="submit"
              disabled={loading}
              className="w-full mt-2 inline-flex items-center justify-center gap-2 py-3 px-4 rounded-xl bg-purple-600 hover:bg-purple-700 text-white font-bold text-xs shadow-md shadow-purple-600/20 transition-all disabled:opacity-50"
            >
              {loading ? 'Evaluating Model Inference...' : 'Calculate Machine Learning Risk Score'}
            </button>
          </form>
        </div>

        {/* Right Result Visualizer (5 Cols) */}
        <div className="lg:col-span-5 space-y-4">
          {predictionResult ? (
            <div className="bg-white p-6 rounded-3xl border border-purple-200 shadow-md space-y-5">
              <div className="flex items-center justify-between">
                <span className="text-xs font-bold text-purple-700 uppercase tracking-wider">
                  Model Prediction Result
                </span>
                <span className="text-[10px] font-mono bg-purple-50 text-purple-700 px-2 py-0.5 rounded-full border border-purple-200">
                  {predictionResult.modelIdentifier} ({predictionResult.modelVersion})
                </span>
              </div>

              <RiskGauge
                score={predictionResult.riskScore}
                level={predictionResult.riskLevel}
                title={`${predictionResult.diseaseType} Risk`}
              />

              {/* Explainable AI breakdown */}
              <div>
                <h4 className="text-xs font-bold uppercase tracking-wider text-slate-700 mb-2 flex items-center gap-1.5">
                  <Brain className="w-4 h-4 text-purple-600" /> Explainable Factor Contribution
                </h4>
                <FeatureImportanceChart contributions={predictionResult.featureContributions} />
              </div>

              <div className="p-3 bg-amber-50 rounded-2xl border border-amber-200 text-[11px] text-amber-900 leading-relaxed">
                <strong>Notice:</strong> Feature contributions illustrate relative mathematical weights in the model decision boundary. Statistical correlation does not establish medical causation.
              </div>
            </div>
          ) : (
            <div className="bg-slate-50 p-8 rounded-3xl border border-dashed border-slate-200 text-center flex flex-col items-center justify-center min-h-[360px] space-y-3">
              <div className="w-12 h-12 rounded-2xl bg-purple-50 text-purple-600 flex items-center justify-center">
                <Brain className="w-6 h-6" />
              </div>
              <h4 className="text-sm font-bold text-slate-700">{predictionServiceState.title}</h4>
              <p className="text-xs text-slate-400 max-w-xs">{predictionServiceState.message}</p>
            </div>
          )}
        </div>
      </div>

      {/* Historical Prediction Runs Table */}
      <div className="bg-white p-6 rounded-3xl border border-slate-200/80 shadow-sm space-y-4">
        <div className="flex items-center gap-2">
          <History className="w-5 h-5 text-slate-600" />
          <h3 className="text-sm font-bold text-slate-800">Historical Prediction Runs</h3>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-slate-100 text-slate-400 font-semibold uppercase tracking-wider">
                <th className="pb-3">Timestamp</th>
                <th className="pb-3">Disease Target</th>
                <th className="pb-3">Risk Probability</th>
                <th className="pb-3">Risk Level</th>
                <th className="pb-3">Model Architecture</th>
                <th className="pb-3">Top Influencing Factor</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {history.map((rec) => {
                const topFactor =
                  rec.featureContributions && rec.featureContributions.length > 0
                    ? `${rec.featureContributions[0].feature} (${rec.featureContributions[0].impact})`
                    : 'N/A';

                return (
                  <tr key={rec.id} className="text-slate-700 hover:bg-slate-50/50">
                    <td className="py-3 font-semibold text-slate-900">
                      {new Date(rec.createdAt).toLocaleString()}
                    </td>
                    <td className="py-3 font-bold text-slate-800">{rec.diseaseType}</td>
                    <td className="py-3 font-mono font-bold text-purple-700">
                      {(rec.riskScore * 100).toFixed(1)}%
                    </td>
                    <td className="py-3">
                      <span
                        className={`px-2 py-0.5 rounded-full text-[10px] font-bold uppercase ${
                          rec.riskLevel === 'HIGH'
                            ? 'bg-rose-100 text-rose-800'
                            : rec.riskLevel === 'MODERATE'
                            ? 'bg-amber-100 text-amber-800'
                            : 'bg-emerald-100 text-emerald-800'
                        }`}
                      >
                        {rec.riskLevel}
                      </span>
                    </td>
                    <td className="py-3 text-slate-500">{rec.modelIdentifier}</td>
                    <td className="py-3 text-slate-600 font-mono text-[11px]">{topFactor}</td>
                  </tr>
                );
              })}
              {history.length === 0 && (
                <tr>
                  <td colSpan={6} className="py-4 text-center text-slate-400">
                    No prediction records yet.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default DiseasePredictionPage;
