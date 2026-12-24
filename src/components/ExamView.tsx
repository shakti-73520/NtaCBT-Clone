import React, { useEffect, useRef, useState } from 'react';
import {
  computeSummaryCounts,
  getCurrentQuestion,
  getCurrentResponse,
} from '../engine/examStateMachine';
import type { ExamLanguage, ExamState, QuestionStatus, SubjectName } from '../types/exam';
import { CandidateStrip } from './CandidateStrip';

interface ExamViewProps {
  state: ExamState;
  onSelectOption: (opt: number) => void;
  onSaveAndNext: () => string | undefined;
  onSaveAndMark: () => string | undefined;
  onMarkAndNext: () => void;
  onClear: () => void;
  onPrev: () => void;
  onNext: () => void;
  onGoToQuestion: (index: number) => void;
  onSwitchSubject: (subject: SubjectName) => void;
  onTogglePalette: () => void;
  onLanguageChange: (lang: ExamLanguage) => void;
  onSubmitClick: () => void;
}

const STATUS_CLASS: Record<QuestionStatus, string> = {
  'not-visited': 'status-not-visited',
  'not-answered': 'status-not-answered',
  answered: 'status-answered',
  marked: 'status-marked',
  'answered-marked': 'status-answered-marked',
};

export const ExamView: React.FC<ExamViewProps> = ({
  state,
  onSelectOption,
  onSaveAndNext,
  onSaveAndMark,
  onMarkAndNext,
  onClear,
  onPrev,
  onNext,
  onGoToQuestion,
  onSwitchSubject,
  onTogglePalette,
  onLanguageChange,
  onSubmitClick,
}) => {
  const scrollBoxRef = useRef<HTMLDivElement | null>(null);
  const titleBarRef = useRef<HTMLDivElement | null>(null);
  const optionsRowRef = useRef<HTMLDivElement | null>(null);
  const [modalMsg, setModalMsg] = useState<{ title: string; body: string } | null>(null);

  const currentQ = getCurrentQuestion(state);
  const currentResp = getCurrentResponse(state);

  // Match NTA inline script: block keypresses during active exam with "Not Allowed." warning
  useEffect(() => {
    const onKeyPress = (e: KeyboardEvent) => {
      const tag = (e.target as HTMLElement | null)?.tagName;
      if (tag === 'INPUT' || tag === 'SELECT' || tag === 'TEXTAREA') return;
      setModalMsg({ title: 'Warning!', body: 'Not Allowed.' });
    };
    window.addEventListener('keypress', onKeyPress);
    return () => window.removeEventListener('keypress', onKeyPress);
  }, []);

  if (!currentQ) return null;

  const activeSubject = currentQ.subject;
  const multiSubject = state.config.subjects.length > 1;
  const counts = computeSummaryCounts(state, multiSubject ? activeSubject : undefined);

  const paletteQuestions = state.questions
    .map((q, globalIdx) => ({ q, globalIdx }))
    .filter(({ q }) => !multiSubject || q.subject === activeSubject);

  const imageSrc =
    state.language === 'Hindi' && currentQ.hindi_image
      ? currentQ.hindi_image
      : currentQ.question_image;

  const pad2 = (n: number) => (n < 10 ? `0${n}` : `${n}`);

  const handleSaveNext = () => {
    const err = onSaveAndNext();
    if (err) setModalMsg({ title: 'Alert', body: err });
  };

  const handleSaveMark = () => {
    const err = onSaveAndMark();
    if (err) setModalMsg({ title: 'Alert', body: err });
  };

  return (
    <>
      <CandidateStrip
        candidateName={state.candidateName}
        subjectName={activeSubject}
        remainingSeconds={state.remainingSeconds}
        language={state.language}
        onLanguageChange={onLanguageChange}
        showLanguageSelector
      />

      {multiSubject && (
        <div className="nta-section-tabs">
          <div className="nta-section-tabs-inner">
            {state.config.subjects.map((subj) => (
              <button
                key={subj}
                type="button"
                className={`nta-section-tab ${subj === activeSubject ? 'active' : ''}`}
                onClick={() => onSwitchSubject(subj)}
              >
                {subj}
              </button>
            ))}
          </div>
        </div>
      )}

      <main className="nta-exam-workspace">
        <section className="nta-question-col">
          <div className="nta-question-panel">
            <div ref={scrollBoxRef} className="nta-question-scroll">
              <div ref={titleBarRef} className="nta-question-title-bar">
                <h4>Question {currentQ.question_number}:</h4>
                <button
                  type="button"
                  className="nta-scroll-btn"
                  title="Scroll to bottom"
                  onClick={() => {
                    if (scrollBoxRef.current) {
                      scrollBoxRef.current.scrollTo({
                        top: scrollBoxRef.current.scrollHeight,
                        behavior: 'smooth',
                      });
                    }
                  }}
                >
                  <img src="/nta-assets/QuizIcons/down.png" alt="Scroll Down" />
                </button>
              </div>

              <img
                src={imageSrc}
                alt={currentQ.question_text}
                className="nta-question-img"
              />

              <div
                ref={optionsRowRef}
                className="nta-options-row"
                role="radiogroup"
                aria-label="Answer Options"
              >
                {[1, 2, 3, 4].map((opt) => (
                  <label key={opt} className="nta-option-label">
                    <input
                      type="radio"
                      name={`radios-${currentQ.id}`}
                      value={opt}
                      checked={currentResp.selectedOption === opt}
                      onChange={() => onSelectOption(opt)}
                    />
                    <span>{opt} )</span>
                  </label>
                ))}
              </div>

              <div className="nta-question-footer">
                <button
                  type="button"
                  className="nta-scroll-btn"
                  title="Scroll to top"
                  onClick={() => {
                    if (scrollBoxRef.current) {
                      scrollBoxRef.current.scrollTo({ top: 0, behavior: 'smooth' });
                    }
                  }}
                >
                  <img src="/nta-assets/QuizIcons/up.png" alt="Scroll Up" />
                </button>
              </div>
            </div>

            <div className="nta-action-row-1">
              <button type="button" className="nta-btn nta-btn-success" onClick={handleSaveNext}>
                SAVE &amp; NEXT
              </button>
              <button type="button" className="nta-btn nta-btn-default" onClick={onClear}>
                CLEAR
              </button>
              <button type="button" className="nta-btn nta-btn-warning" onClick={handleSaveMark}>
                SAVE &amp; MARK FOR REVIEW
              </button>
              <button type="button" className="nta-btn nta-btn-primary" onClick={onMarkAndNext}>
                MARK FOR REVIEW &amp; NEXT
              </button>
            </div>

            <div className="nta-action-row-2">
              <div style={{ display: 'flex', gap: 6 }}>
                <button
                  type="button"
                  id="btnPrevQue"
                  className="nta-btn nta-btn-default"
                  disabled={state.currentIndex === 0}
                  onClick={onPrev}
                >
                  &lt;&lt; BACK
                </button>
                <button
                  type="button"
                  id="btnNextQue"
                  className="nta-btn nta-btn-default"
                  disabled={state.currentIndex === state.questions.length - 1}
                  onClick={onNext}
                >
                  NEXT &gt;&gt;
                </button>
              </div>

              <button
                type="button"
                className="nta-btn nta-btn-success"
                onClick={onSubmitClick}
              >
                SUBMIT
              </button>
            </div>
          </div>

          <button
            type="button"
            className={state.paletteCollapsed ? 'nta-expand-tab' : 'nta-collapse-tab'}
            title={state.paletteCollapsed ? 'Show Question Palette' : 'Collapse Question Palette'}
            onClick={onTogglePalette}
          >
            {state.paletteCollapsed ? '<' : '>'}
          </button>
        </section>

        {!state.paletteCollapsed && (
          <aside className="nta-palette-col">
            <div className="nta-palette-box">
              <div className="nta-legend-dashed">
                <div className="nta-legend-grid">
                  <div className="nta-legend-cell">
                    <span className="nta-status-badge status-not-visited">
                      {counts.notVisited}
                    </span>
                    <span>Not Visited</span>
                  </div>
                  <div className="nta-legend-cell">
                    <span className="nta-status-badge status-not-answered">
                      {counts.notAnswered}
                    </span>
                    <span>Not Answered</span>
                  </div>
                  <div className="nta-legend-cell">
                    <span className="nta-status-badge status-answered">{counts.answered}</span>
                    <span>Answered</span>
                  </div>
                  <div className="nta-legend-cell">
                    <span className="nta-status-badge status-marked">{counts.marked}</span>
                    <span>Marked for Review</span>
                  </div>
                  <div className="nta-legend-cell full-span">
                    <span className="nta-status-badge status-answered-marked">
                      {counts.answeredMarked}
                    </span>
                    <span>
                      Answered &amp; Marked for Review (will be considered for evaluation)
                    </span>
                  </div>
                </div>
              </div>

              <div className="nta-palette-grid" aria-label="Question Palette">
                {paletteQuestions.map(({ q, globalIdx }) => {
                  const st = state.responses[q.id]?.status ?? 'not-visited';
                  const isActive = globalIdx === state.currentIndex;
                  return (
                    <button
                      key={q.id}
                      type="button"
                      className={`nta-q-btn ${STATUS_CLASS[st]} ${isActive ? 'active-q' : ''}`}
                      onClick={() => onGoToQuestion(globalIdx)}
                      title={`Question ${q.question_number} (${st})`}
                    >
                      {pad2(q.question_number)}
                    </button>
                  );
                })}
              </div>
            </div>
          </aside>
        )}
      </main>

      {modalMsg && (
        <div className="nta-modal-backdrop" role="dialog" aria-modal="true">
          <div className="nta-modal-box">
            <h3>{modalMsg.title}</h3>
            <p style={{ marginBottom: 18 }}>{modalMsg.body}</p>
            <button
              type="button"
              className="nta-btn nta-btn-primary"
              onClick={() => setModalMsg(null)}
            >
              OK
            </button>
          </div>
        </div>
      )}
    </>
  );
};
