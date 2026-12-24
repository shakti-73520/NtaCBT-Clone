import React, { useState } from 'react';
import { EXAM_CONFIGS } from '../data/examConfigs';
import type { ExamMode } from '../types/exam';

interface LandingViewProps {
  onStartMock: (mode: ExamMode, candidateName: string, durationMinutes: number) => void;
  hasSavedSession: boolean;
  onResumeSaved: () => void;
  onDiscardSaved: () => void;
}

export const LandingView: React.FC<LandingViewProps> = ({
  onStartMock,
  hasSavedSession,
  onResumeSaved,
  onDiscardSaved,
}) => {
  const [examType, setExamType] = useState<'NEET' | ''>('NEET');
  const [paperMode, setPaperMode] = useState<ExamMode | ''>('full-neet');
  const [candidateName, setCandidateName] = useState('[Your Name]');
  const [durationMinutes, setDurationMinutes] = useState(180);
  const [error, setError] = useState('');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!examType) {
      setError('Please select an exam.');
      return;
    }
    if (!paperMode) {
      setError('Please select a paper.');
      return;
    }
    setError('');
    onStartMock(paperMode, candidateName.trim() || '[Your Name]', durationMinutes);
  };

  return (
    <main className="nta-landing-wrap">
      <div className="nta-landing-grid">
        <div className="nta-card">
          <form onSubmit={handleSubmit}>
            <div className="nta-form-group">
              <label htmlFor="select-exam">Select exam you would like to appear</label>
              <select
                id="select-exam"
                className="nta-select"
                value={examType}
                onChange={(e) => {
                  setExamType(e.target.value as 'NEET' | '');
                  if (!e.target.value) setPaperMode('');
                  else if (!paperMode) setPaperMode('full-neet');
                }}
              >
                <option value="">--Select--</option>
                <option value="NEET">NEET</option>
              </select>
            </div>

            <div className="nta-form-group">
              <label htmlFor="select-paper">Paper</label>
              <select
                id="select-paper"
                className="nta-select"
                value={paperMode}
                onChange={(e) => setPaperMode(e.target.value as ExamMode | '')}
                disabled={!examType}
              >
                <option value="">--Select--</option>
                {examType === 'NEET' && (
                  <>
                    <option value="full-neet">
                      NEET UG FULL MOCK (Physics 45 + Chem 43 + Bio 90)
                    </option>
                    <option value="physics">PHYSICS (Official NTA Paper 177 — 45 Q)</option>
                    <option value="chemistry">CHEMISTRY (Official NTA Paper 176 — 43 Q)</option>
                    <option value="biology">BIOLOGY (Official NTA Paper 175 — 90 Q)</option>
                  </>
                )}
              </select>
            </div>

            <div className="nta-form-group">
              <label htmlFor="candidate-name">Candidate Name (Optional)</label>
              <input
                id="candidate-name"
                type="text"
                className="nta-input"
                value={candidateName}
                onChange={(e) => setCandidateName(e.target.value)}
                placeholder="[Your Name]"
              />
            </div>

            <div className="nta-form-group">
              <label htmlFor="duration-mins">Exam Duration (Minutes)</label>
              <select
                id="duration-mins"
                className="nta-select"
                value={durationMinutes}
                onChange={(e) => setDurationMinutes(Number(e.target.value))}
              >
                <option value={180}>180 Minutes (Standard NEET UG)</option>
                <option value={200}>200 Minutes</option>
                <option value={90}>90 Minutes</option>
                <option value={60}>60 Minutes</option>
                <option value={45}>45 Minutes</option>
              </select>
            </div>

            {error && (
              <p style={{ color: '#d9534f', fontSize: 13, margin: '0 0 12px' }}>{error}</p>
            )}

            <button type="submit" className="nta-btn nta-btn-primary nta-btn-lg nta-btn-block">
              START MOCK TEST
            </button>
          </form>

          {hasSavedSession && (
            <div
              style={{
                marginTop: 16,
                padding: 12,
                background: '#eef6fc',
                border: '1px solid #bcd8f0',
              }}
            >
              <div style={{ fontSize: 13, fontWeight: 700, marginBottom: 8 }}>
                In-Progress Session Found
              </div>
              <div style={{ display: 'flex', gap: 8 }}>
                <button
                  type="button"
                  className="nta-btn nta-btn-success"
                  style={{ flex: 1 }}
                  onClick={onResumeSaved}
                >
                  Resume Exam
                </button>
                <button
                  type="button"
                  className="nta-btn nta-btn-default"
                  onClick={onDiscardSaved}
                >
                  Discard
                </button>
              </div>
            </div>
          )}
        </div>

        <div className="nta-card" style={{ borderTopColor: '#f37021' }}>
          <h3 style={{ marginBottom: 8 }}>
            Welcome to National Testing Agency, Test Practice Centre
          </h3>
          <hr style={{ border: 'none', borderTop: '1px solid #dddddd', margin: '10px 0 14px' }} />
          <p style={{ marginTop: 0 }}>
            - This Mock Test is to familiarize the students about processes of Computer Based Test
            (CBT), candidate can understand various processes of Computer Based Test (CBT) with the
            available mock test.
          </p>
          <p style={{ color: '#d9534f', fontWeight: 600 }}>
            Note* - These are only for practice purposes.
          </p>
          {paperMode && (
            <div
              style={{
                marginTop: 16,
                padding: 12,
                background: '#ffffff',
                border: '1px solid #dddddd',
                fontSize: 13,
              }}
            >
              <strong>Selected Paper:</strong> {EXAM_CONFIGS[paperMode].title}
              <br />
              <strong>Marking Scheme:</strong> +4 for Correct Answer, -1 for Incorrect Answer
              <br />
              <strong>Question Source:</strong> Verified Official NTA Mock Test Bank (nta.ac.in/Quiz)
            </div>
          )}
        </div>
      </div>
    </main>
  );
};
