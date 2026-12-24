import React from 'react';
import { formatRemainingTime } from '../engine/examStateMachine';
import type { ExamLanguage } from '../types/exam';

interface CandidateStripProps {
  candidateName: string;
  examName?: string;
  subjectName: string;
  remainingSeconds: number;
  language?: ExamLanguage;
  onLanguageChange?: (lang: ExamLanguage) => void;
  showLanguageSelector?: boolean;
}

export const CandidateStrip: React.FC<CandidateStripProps> = ({
  candidateName,
  examName = 'NEET',
  subjectName,
  remainingSeconds,
  language = 'English',
  onLanguageChange,
  showLanguageSelector = false,
}) => {
  const { formatted, isEnding } = formatRemainingTime(remainingSeconds);

  return (
    <div className="nta-candidate-strip">
      <div className="nta-candidate-inner">
        <div className="nta-candidate-left">
          <div className="nta-avatar-box">
            <span style={{ fontSize: 34, color: '#4d4d4d' }}>&#128100;</span>
          </div>
          <div className="nta-candidate-meta">
            <div className="meta-row">
              <span className="meta-label">Candidate Name</span>
              <span>:</span>
              <span className="meta-val">{candidateName}</span>
            </div>
            <div className="meta-row">
              <span className="meta-label">Exam Name</span>
              <span>:</span>
              <span className="meta-val">{examName}</span>
            </div>
            <div className="meta-row">
              <span className="meta-label">Subject Name</span>
              <span>:</span>
              <span className="meta-val">{subjectName.toUpperCase()}</span>
            </div>
            <div className="meta-row">
              <span className="meta-label">Remaining Time</span>
              <span>:</span>
              <span
                className={`nta-timer-pill ${isEnding ? 'time-ending' : 'time-started'}`}
                data-testid="exam-timer"
              >
                {formatted}
              </span>
            </div>
          </div>
        </div>

        {showLanguageSelector && onLanguageChange && (
          <div>
            <select
              aria-label="Question Language"
              className="nta-lang-select"
              value={language}
              onChange={(e) => onLanguageChange(e.target.value as ExamLanguage)}
            >
              <option value="English">English</option>
              <option value="Hindi">Hindi</option>
            </select>
          </div>
        )}
      </div>
    </div>
  );
};
