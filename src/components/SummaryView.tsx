import React from 'react';
import { computeSummaryCounts, getCurrentQuestion } from '../engine/examStateMachine';
import type { ExamState } from '../types/exam';
import { CandidateStrip } from './CandidateStrip';

interface SummaryViewProps {
  state: ExamState;
  onConfirmYes: () => void;
  onConfirmNo: () => void;
}

export const SummaryView: React.FC<SummaryViewProps> = ({
  state,
  onConfirmYes,
  onConfirmNo,
}) => {
  const currentQ = getCurrentQuestion(state);
  const overall = computeSummaryCounts(state);
  const multiSubject = state.config.subjects.length > 1;

  return (
    <>
      <CandidateStrip
        candidateName={state.candidateName}
        subjectName={currentQ?.subject ?? state.config.paperLabel}
        remainingSeconds={state.remainingSeconds}
      />

      <main className="nta-center-container">
        <h2 style={{ textAlign: 'center', marginBottom: 18 }}>Exam Summary</h2>

        <table className="nta-summary-table">
          <thead>
            <tr>
              {multiSubject && <th>Section</th>}
              <th>No of Questions</th>
              <th>Answered</th>
              <th>Not Answered</th>
              <th>Marked for Review</th>
              <th>Answered &amp; Marked for Review (will be considered for evaluation)</th>
              <th>Not Visited</th>
            </tr>
          </thead>
          <tbody>
            {multiSubject &&
              state.config.subjects.map((subj) => {
                const sc = computeSummaryCounts(state, subj);
                return (
                  <tr key={subj}>
                    <td style={{ fontWeight: 700 }}>{subj.toUpperCase()}</td>
                    <td>{sc.total}</td>
                    <td>{sc.answered}</td>
                    <td>{sc.notAnswered}</td>
                    <td>{sc.marked}</td>
                    <td>{sc.answeredMarked}</td>
                    <td>{sc.notVisited}</td>
                  </tr>
                );
              })}
            <tr style={{ fontWeight: 700, backgroundColor: '#f5f8fb' }}>
              {multiSubject && <td>TOTAL</td>}
              <td>{overall.total}</td>
              <td>{overall.answered}</td>
              <td>{overall.notAnswered}</td>
              <td>{overall.marked}</td>
              <td>{overall.answeredMarked}</td>
              <td>{overall.notVisited}</td>
            </tr>
          </tbody>
        </table>

        <div style={{ textAlign: 'center', marginTop: 24 }}>
          <p style={{ fontWeight: 700, fontSize: 15, marginBottom: 16 }}>
            Are you sure you want to submit for final marking?
            <br />
            No changes will be allowed after submission.
          </p>
          <div style={{ display: 'inline-flex', gap: 12 }}>
            <button
              type="button"
              id="btnYesSubmitConfirm"
              className="nta-btn nta-btn-default nta-btn-lg"
              onClick={onConfirmYes}
            >
              YES
            </button>
            <button
              type="button"
              id="btnNoSubmitConfirm"
              className="nta-btn nta-btn-default nta-btn-lg"
              onClick={onConfirmNo}
            >
              NO
            </button>
          </div>
        </div>
      </main>
    </>
  );
};
