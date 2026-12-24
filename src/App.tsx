import { useEffect, useState } from 'react';
import { ExamView } from './components/ExamView';
import { InstructionsView } from './components/InstructionsView';
import { LandingView } from './components/LandingView';
import { LoginView } from './components/LoginView';
import { NtaFooter, NtaHeader } from './components/NtaHeader';
import { ResultView } from './components/ResultView';
import { SummaryView } from './components/SummaryView';
import { ThankYouView } from './components/ThankYouView';
import { EXAM_CONFIGS, getQuestionsForMode } from './data/examConfigs';
import {
  clearResponse,
  createInitialExamState,
  goToQuestion,
  markForReviewAndNext,
  nextQuestion,
  prevQuestion,
  saveAndMarkForReview,
  saveAndNext,
  selectOption,
  switchSubject,
  tickTimer,
} from './engine/examStateMachine';
import type { ExamLanguage, ExamMode, ExamState, SubjectName } from './types/exam';

const STORAGE_KEY = 'nta_neet_cbt_session_v1';

function loadSavedSession(): ExamState | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as ExamState;
    if (!parsed || !parsed.questions || parsed.questions.length === 0) return null;
    return parsed;
  } catch {
    return null;
  }
}

export function App() {
  const [savedSession, setSavedSession] = useState<ExamState | null>(() => loadSavedSession());
  const [examState, setExamState] = useState<ExamState | null>(() => {
    const saved = loadSavedSession();
    // Auto-restore if user refreshed while inside exam/summary/thankyou/result
    if (
      saved &&
      (saved.phase === 'exam' ||
        saved.phase === 'summary' ||
        saved.phase === 'thankyou' ||
        saved.phase === 'result')
    ) {
      return saved;
    }
    return null;
  });

  // Persist examState whenever it changes
  useEffect(() => {
    if (examState) {
      try {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(examState));
        setSavedSession(examState);
      } catch {
        // Ignore storage quota errors
      }
    }
  }, [examState]);

  // Accurate 1-second countdown timer during active exam
  useEffect(() => {
    if (!examState || examState.phase !== 'exam' || examState.submitted) return;
    const id = window.setInterval(() => {
      setExamState((prev) => (prev ? tickTimer(prev) : prev));
    }, 1000);
    return () => window.clearInterval(id);
  }, [examState?.phase, examState?.submitted]);

  const handleStartMock = (
    mode: ExamMode,
    candidateName: string,
    durationMinutes: number,
  ) => {
    const baseCfg = EXAM_CONFIGS[mode];
    const cfg = { ...baseCfg, durationMinutes };
    const questions = getQuestionsForMode(mode);
    const initial = createInitialExamState(cfg, questions, candidateName, 'English');
    setExamState(initial);
  };

  const handleDiscardSaved = () => {
    localStorage.removeItem(STORAGE_KEY);
    setSavedSession(null);
  };

  const handleReturnHome = () => {
    localStorage.removeItem(STORAGE_KEY);
    setSavedSession(null);
    setExamState(null);
  };

  const renderBody = () => {
    if (!examState || examState.phase === 'landing') {
      return (
        <LandingView
          onStartMock={handleStartMock}
          hasSavedSession={Boolean(savedSession && savedSession.phase !== 'landing')}
          onResumeSaved={() => savedSession && setExamState(savedSession)}
          onDiscardSaved={handleDiscardSaved}
        />
      );
    }

    switch (examState.phase) {
      case 'login':
        return (
          <LoginView
            config={examState.config}
            candidateName={examState.candidateName}
            onLogin={() => setExamState({ ...examState, phase: 'instructions' })}
          />
        );

      case 'instructions':
        return (
          <InstructionsView
            config={examState.config}
            language={examState.language}
            onLanguageChange={(lang: ExamLanguage) =>
              setExamState({ ...examState, language: lang })
            }
            onProceed={() =>
              setExamState({
                ...examState,
                phase: 'exam',
                startedAtIso: examState.startedAtIso ?? new Date().toISOString(),
              })
            }
          />
        );

      case 'exam':
        return (
          <ExamView
            state={examState}
            onSelectOption={(opt) => setExamState((s) => (s ? selectOption(s, opt) : s))}
            onSaveAndNext={() => {
              let errMsg: string | undefined;
              setExamState((s) => {
                if (!s) return s;
                const res = saveAndNext(s);
                errMsg = res.error;
                return res.state;
              });
              return errMsg;
            }}
            onSaveAndMark={() => {
              let errMsg: string | undefined;
              setExamState((s) => {
                if (!s) return s;
                const res = saveAndMarkForReview(s);
                errMsg = res.error;
                return res.state;
              });
              return errMsg;
            }}
            onMarkAndNext={() => setExamState((s) => (s ? markForReviewAndNext(s) : s))}
            onClear={() => setExamState((s) => (s ? clearResponse(s) : s))}
            onPrev={() => setExamState((s) => (s ? prevQuestion(s) : s))}
            onNext={() => setExamState((s) => (s ? nextQuestion(s) : s))}
            onGoToQuestion={(idx) => setExamState((s) => (s ? goToQuestion(s, idx) : s))}
            onSwitchSubject={(subj: SubjectName) =>
              setExamState((s) => (s ? switchSubject(s, subj) : s))
            }
            onTogglePalette={() =>
              setExamState((s) => (s ? { ...s, paletteCollapsed: !s.paletteCollapsed } : s))
            }
            onLanguageChange={(lang) =>
              setExamState((s) => (s ? { ...s, language: lang } : s))
            }
            onSubmitClick={() =>
              setExamState((s) => (s ? { ...s, phase: 'summary' } : s))
            }
          />
        );

      case 'summary':
        return (
          <SummaryView
            state={examState}
            onConfirmYes={() =>
              setExamState({
                ...examState,
                phase: 'thankyou',
                submitted: true,
                submittedAtIso: new Date().toISOString(),
              })
            }
            onConfirmNo={() => setExamState({ ...examState, phase: 'exam' })}
          />
        );

      case 'thankyou':
        return (
          <ThankYouView
            state={examState}
            onViewResult={() => setExamState({ ...examState, phase: 'result' })}
          />
        );

      case 'result':
        return <ResultView state={examState} onBackHome={handleReturnHome} />;

      default:
        return null;
    }
  };

  return (
    <div>
      <NtaHeader onHomeClick={handleReturnHome} />
      <div>{renderBody()}</div>
      <NtaFooter />
    </div>
  );
}

export default App;
