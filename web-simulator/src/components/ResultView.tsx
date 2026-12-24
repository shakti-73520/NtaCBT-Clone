import React, { useMemo, useState } from 'react';
import { computeScoreCard, getCurrentQuestion } from '../engine/examStateMachine';
import type { ExamState, QuestionResultRow } from '../types/exam';
import { CandidateStrip } from './CandidateStrip';

interface ResultViewProps {
  state: ExamState;
  onBackHome: () => void;
}

export const ResultView: React.FC<ResultViewProps> = ({ state, onBackHome }) => {
  const currentQ = getCurrentQuestion(state);
  const result = useMemo(() => computeScoreCard(state), [state]);

  const [pageSize, setPageSize] = useState(10);
  const [page, setPage] = useState(1);
  const [search, setSearch] = useState('');
  const [previewRow, setPreviewRow] = useState<QuestionResultRow | null>(null);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return result.rows;
    return result.rows.filter(
      (r) =>
        `question ${r.displayNo}`.includes(q) ||
        r.subject.toLowerCase().includes(q) ||
        r.status.toLowerCase().includes(q),
    );
  }, [result.rows, search]);

  const totalPages = Math.max(1, Math.ceil(filtered.length / pageSize));
  const safePage = Math.min(page, totalPages);
  const pagedRows = filtered.slice((safePage - 1) * pageSize, safePage * pageSize);

  return (
    <>
      <CandidateStrip
        candidateName={state.candidateName}
        subjectName={currentQ?.subject ?? state.config.paperLabel}
        remainingSeconds={state.remainingSeconds}
      />

      <main className="nta-center-container">
        <div
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            marginBottom: 14,
            flexWrap: 'wrap',
            gap: 10,
          }}
        >
          <span style={{ color: '#d9534f', fontWeight: 700 }}>
            Examination Score Card &amp; Answer Key Verification
          </span>
          <button type="button" className="nta-btn nta-btn-info" onClick={onBackHome}>
            BACK
          </button>
        </div>

        <table className="nta-summary-table" style={{ marginTop: 0 }}>
          <thead>
            <tr>
              <th colSpan={4}>Score Card</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td style={{ textAlign: 'left' }}>Total Question</td>
              <td style={{ fontWeight: 700 }}>{result.totalQuestions}</td>
              <td style={{ textAlign: 'left' }}>Total Attempted</td>
              <td style={{ fontWeight: 700 }}>{result.totalAttempted}</td>
            </tr>
            <tr>
              <td style={{ textAlign: 'left' }}>Correct Answers</td>
              <td style={{ fontWeight: 700 }}>{result.totalCorrect}</td>
              <td style={{ textAlign: 'left' }}>Incorrect Answers</td>
              <td style={{ fontWeight: 700 }}>{result.totalWrong}</td>
            </tr>
            <tr>
              <td style={{ textAlign: 'left' }}>Score</td>
              <td style={{ fontWeight: 700 }}>
                {result.score} / {result.maxScore}
              </td>
              <td style={{ textAlign: 'left' }}>Accuracy</td>
              <td style={{ fontWeight: 700 }}>
                {result.totalAttempted > 0
                  ? `${((result.totalCorrect / result.totalAttempted) * 100).toFixed(1)}%`
                  : '0.0%'}
              </td>
            </tr>
          </tbody>
        </table>

        <div
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            marginTop: 18,
            flexWrap: 'wrap',
            gap: 10,
          }}
        >
          <label style={{ fontSize: 13 }}>
            Show{' '}
            <select
              value={pageSize}
              onChange={(e) => {
                setPageSize(Number(e.target.value));
                setPage(1);
              }}
              style={{ padding: '3px 6px' }}
            >
              <option value={10}>10</option>
              <option value={25}>25</option>
              <option value={50}>50</option>
              <option value={100}>100</option>
            </select>{' '}
            entries
          </label>

          <label style={{ fontSize: 13 }}>
            Search:{' '}
            <input
              type="text"
              value={search}
              onChange={(e) => {
                setSearch(e.target.value);
                setPage(1);
              }}
              style={{ padding: '4px 8px', border: '1px solid #ccc' }}
              placeholder="Subject, status, or Q#"
            />
          </label>
        </div>

        <table className="nta-result-table">
          <thead>
            <tr>
              <th>Question No.</th>
              <th>Subject</th>
              <th>Selected Option</th>
              <th>Status</th>
              <th>Correct Option</th>
              <th>Review</th>
            </tr>
          </thead>
          <tbody>
            {pagedRows.map((row) => (
              <tr key={row.questionId}>
                <td>Question {row.displayNo}:</td>
                <td>{row.subject}</td>
                <td>{row.selectedOption ?? '---'}</td>
                <td>
                  {row.status === 'Correct' ? (
                    <span className="nta-label-correct">Correct</span>
                  ) : row.status === 'Wrong' ? (
                    <span className="nta-label-wrong">Wrong</span>
                  ) : (
                    'N/A'
                  )}
                </td>
                <td>{row.correctOption}</td>
                <td>
                  <button
                    type="button"
                    className="nta-btn nta-btn-default"
                    style={{ padding: '2px 8px', fontSize: 11 }}
                    onClick={() => setPreviewRow(row)}
                  >
                    View
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>

        <div
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            marginTop: 12,
            fontSize: 13,
          }}
        >
          <span>
            Showing {filtered.length === 0 ? 0 : (safePage - 1) * pageSize + 1} to{' '}
            {Math.min(safePage * pageSize, filtered.length)} of {filtered.length} entries
          </span>
          <div style={{ display: 'flex', gap: 6 }}>
            <button
              type="button"
              className="nta-btn nta-btn-default"
              disabled={safePage <= 1}
              onClick={() => setPage((p) => p - 1)}
            >
              Previous
            </button>
            <button
              type="button"
              className="nta-btn nta-btn-default"
              disabled={safePage >= totalPages}
              onClick={() => setPage((p) => p + 1)}
            >
              Next
            </button>
          </div>
        </div>
      </main>

      {previewRow && (
        <div className="nta-modal-backdrop" role="dialog" aria-modal="true">
          <div className="nta-modal-box" style={{ maxWidth: 680, textAlign: 'left' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 10 }}>
              <strong>
                Question {previewRow.displayNo} ({previewRow.subject}) — Official Answer:{' '}
                {previewRow.correctOption}
              </strong>
              <button
                type="button"
                className="nta-btn nta-btn-default"
                onClick={() => setPreviewRow(null)}
              >
                Close
              </button>
            </div>
            <img
              src={previewRow.question.question_image}
              alt={previewRow.question.question_text}
              style={{ maxWidth: '100%', maxHeight: 420, objectFit: 'contain' }}
            />
            <div style={{ fontSize: 12, color: '#666', marginTop: 8 }}>
              Source: {previewRow.question.official_source} | ID: {previewRow.question.id}
            </div>
          </div>
        </div>
      )}
    </>
  );
};
