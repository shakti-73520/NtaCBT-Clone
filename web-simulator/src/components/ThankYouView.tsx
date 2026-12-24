import React from 'react';
import { getCurrentQuestion } from '../engine/examStateMachine';
import type { ExamState } from '../types/exam';
import { CandidateStrip } from './CandidateStrip';

interface ThankYouViewProps {
  state: ExamState;
  onViewResult: () => void;
}

export const ThankYouView: React.FC<ThankYouViewProps> = ({ state, onViewResult }) => {
  const currentQ = getCurrentQuestion(state);

  return (
    <>
      <CandidateStrip
        candidateName={state.candidateName}
        subjectName={currentQ?.subject ?? state.config.paperLabel}
        remainingSeconds={state.remainingSeconds}
      />

      <main className="nta-center-container" style={{ textAlign: 'center', paddingTop: 48 }}>
        {state.autoSubmitted && (
          <p style={{ color: '#d9534f', fontWeight: 700, marginBottom: 8 }}>
            Time Out — Your examination has been automatically submitted.
          </p>
        )}
        <h3 style={{ fontWeight: 700, marginBottom: 20 }}>Thank you, Submitted Successfully.</h3>
        <button
          type="button"
          id="btnViewResult"
          className="nta-btn nta-btn-default nta-btn-lg"
          onClick={onViewResult}
        >
          VIEW RESULT
        </button>
      </main>
    </>
  );
};
