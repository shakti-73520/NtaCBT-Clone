import type {
  ExamConfig,
  ExamLanguage,
  ExamState,
  NeetQuestion,
  QuestionResponseState,
  QuestionResultRow,
  ScoreCardResult,
  SubjectName,
  SummaryCounts,
} from '../types/exam';

export function createInitialExamState(
  config: ExamConfig,
  questions: NeetQuestion[],
  candidateName = '[Your Name]',
  language: ExamLanguage = 'English',
): ExamState {
  const responses: Record<string, QuestionResponseState> = {};
  questions.forEach((q, idx) => {
    responses[q.id] = {
      // Exact NTA Begin.js behavior: Q1 starts as Not Answered (red), rest Not Visited (grey)
      status: idx === 0 ? 'not-answered' : 'not-visited',
      selectedOption: null,
    };
  });

  return {
    phase: 'login',
    config,
    candidateName,
    language,
    questions,
    currentIndex: 0,
    responses,
    remainingSeconds: config.durationMinutes * 60,
    paletteCollapsed: false,
    submitted: false,
    autoSubmitted: false,
    startedAtIso: null,
    submittedAtIso: null,
  };
}

export function getCurrentQuestion(state: ExamState): NeetQuestion | undefined {
  return state.questions[state.currentIndex];
}

export function getCurrentResponse(state: ExamState): QuestionResponseState {
  const q = getCurrentQuestion(state);
  if (!q) return { status: 'not-visited', selectedOption: null };
  return state.responses[q.id] ?? { status: 'not-visited', selectedOption: null };
}

export function selectOption(state: ExamState, option: number): ExamState {
  const q = getCurrentQuestion(state);
  if (!q || state.submitted) return state;
  const prev = getCurrentResponse(state);
  return {
    ...state,
    responses: {
      ...state.responses,
      [q.id]: {
        ...prev,
        selectedOption: option,
      },
    },
  };
}

function advanceIndex(state: ExamState, nextIdx: number, nextResponses: Record<string, QuestionResponseState>): ExamState {
  if (nextIdx < 0 || nextIdx >= state.questions.length) {
    return {
      ...state,
      responses: nextResponses,
    };
  }
  const targetQ = state.questions[nextIdx];
  const targetResp = nextResponses[targetQ.id] ?? { status: 'not-visited', selectedOption: null };
  const updatedTarget: QuestionResponseState =
    targetResp.status === 'not-visited'
      ? { ...targetResp, status: 'not-answered' }
      : targetResp;

  return {
    ...state,
    currentIndex: nextIdx,
    responses: {
      ...nextResponses,
      [targetQ.id]: updatedTarget,
    },
  };
}

export function saveAndNext(state: ExamState): { state: ExamState; error?: string } {
  const q = getCurrentQuestion(state);
  if (!q || state.submitted) return { state };
  const resp = getCurrentResponse(state);
  if (resp.selectedOption === null) {
    return { state, error: 'Please choose an option' };
  }
  const nextResponses: Record<string, QuestionResponseState> = {
    ...state.responses,
    [q.id]: {
      ...resp,
      status: 'answered',
    },
  };
  const nextIdx = state.currentIndex < state.questions.length - 1 ? state.currentIndex + 1 : state.currentIndex;
  return { state: advanceIndex(state, nextIdx, nextResponses) };
}

export function saveAndMarkForReview(state: ExamState): { state: ExamState; error?: string } {
  const q = getCurrentQuestion(state);
  if (!q || state.submitted) return { state };
  const resp = getCurrentResponse(state);
  if (resp.selectedOption === null) {
    return { state, error: 'Please choose an option' };
  }
  const nextResponses: Record<string, QuestionResponseState> = {
    ...state.responses,
    [q.id]: {
      ...resp,
      status: 'answered-marked',
    },
  };
  const nextIdx = state.currentIndex < state.questions.length - 1 ? state.currentIndex + 1 : state.currentIndex;
  return { state: advanceIndex(state, nextIdx, nextResponses) };
}

export function markForReviewAndNext(state: ExamState): ExamState {
  const q = getCurrentQuestion(state);
  if (!q || state.submitted) return state;
  const resp = getCurrentResponse(state);
  // Exact NTA Begin.js behavior: .btn-mark-answer sets que-mark (Marked for Review)
  const nextResponses: Record<string, QuestionResponseState> = {
    ...state.responses,
    [q.id]: {
      ...resp,
      status: 'marked',
    },
  };
  const nextIdx = state.currentIndex < state.questions.length - 1 ? state.currentIndex + 1 : state.currentIndex;
  return advanceIndex(state, nextIdx, nextResponses);
}

export function clearResponse(state: ExamState): ExamState {
  const q = getCurrentQuestion(state);
  if (!q || state.submitted) return state;
  // Exact NTA Begin.js behavior: clears radio, sets status to not-answered, stays on current question
  return {
    ...state,
    responses: {
      ...state.responses,
      [q.id]: {
        status: 'not-answered',
        selectedOption: null,
      },
    },
  };
}

export function goToQuestion(state: ExamState, targetIndex: number): ExamState {
  if (targetIndex < 0 || targetIndex >= state.questions.length || state.submitted) {
    return state;
  }
  const currQ = getCurrentQuestion(state);
  const nextResponses = { ...state.responses };

  if (currQ) {
    const currResp = nextResponses[currQ.id];
    if (
      currResp &&
      currResp.status !== 'answered' &&
      currResp.status !== 'answered-marked' &&
      currResp.status !== 'marked'
    ) {
      nextResponses[currQ.id] = {
        ...currResp,
        status: 'not-answered',
      };
    }
  }

  return advanceIndex(state, targetIndex, nextResponses);
}

export function nextQuestion(state: ExamState): ExamState {
  if (state.currentIndex >= state.questions.length - 1) return state;
  return goToQuestion(state, state.currentIndex + 1);
}

export function prevQuestion(state: ExamState): ExamState {
  if (state.currentIndex <= 0) return state;
  return goToQuestion(state, state.currentIndex - 1);
}

export function switchSubject(state: ExamState, subject: SubjectName): ExamState {
  const firstIdx = state.questions.findIndex((q) => q.subject === subject);
  if (firstIdx === -1) return state;
  return goToQuestion(state, firstIdx);
}

export function tickTimer(state: ExamState): ExamState {
  if (state.phase !== 'exam' || state.submitted) return state;
  if (state.remainingSeconds <= 1) {
    return {
      ...state,
      remainingSeconds: 0,
      submitted: true,
      autoSubmitted: true,
      phase: 'thankyou',
      submittedAtIso: new Date().toISOString(),
    };
  }
  return {
    ...state,
    remainingSeconds: state.remainingSeconds - 1,
  };
}

export function computeSummaryCounts(
  state: ExamState,
  subjectFilter?: SubjectName,
): SummaryCounts {
  const counts: SummaryCounts = {
    total: 0,
    answered: 0,
    notAnswered: 0,
    marked: 0,
    answeredMarked: 0,
    notVisited: 0,
  };

  for (const q of state.questions) {
    if (subjectFilter && q.subject !== subjectFilter) continue;
    counts.total += 1;
    const status = state.responses[q.id]?.status ?? 'not-visited';
    if (status === 'answered') counts.answered += 1;
    else if (status === 'answered-marked') counts.answeredMarked += 1;
    else if (status === 'marked') counts.marked += 1;
    else if (status === 'not-answered') counts.notAnswered += 1;
    else counts.notVisited += 1;
  }

  return counts;
}

export function computeScoreCard(state: ExamState): ScoreCardResult {
  let totalAttempted = 0;
  let totalCorrect = 0;
  let totalWrong = 0;
  let score = 0;
  let maxScore = 0;

  const rows: QuestionResultRow[] = state.questions.map((q, idx) => {
    maxScore += q.correct_marks;
    const resp = state.responses[q.id];
    const isEvaluated =
      resp &&
      (resp.status === 'answered' || resp.status === 'answered-marked') &&
      resp.selectedOption !== null;

    if (!isEvaluated || resp.selectedOption === null) {
      return {
        displayNo: idx + 1,
        subject: q.subject,
        questionId: q.id,
        selectedOption: null,
        correctOption: q.correct_answer,
        status: 'N/A',
        marksAwarded: 0,
        question: q,
      };
    }

    totalAttempted += 1;
    if (resp.selectedOption === q.correct_answer) {
      totalCorrect += 1;
      score += q.correct_marks;
      return {
        displayNo: idx + 1,
        subject: q.subject,
        questionId: q.id,
        selectedOption: resp.selectedOption,
        correctOption: q.correct_answer,
        status: 'Correct',
        marksAwarded: q.correct_marks,
        question: q,
      };
    } else {
      totalWrong += 1;
      score += q.incorrect_marks;
      return {
        displayNo: idx + 1,
        subject: q.subject,
        questionId: q.id,
        selectedOption: resp.selectedOption,
        correctOption: q.correct_answer,
        status: 'Wrong',
        marksAwarded: q.incorrect_marks,
        question: q,
      };
    }
  });

  return {
    totalQuestions: state.questions.length,
    totalAttempted,
    totalCorrect,
    totalWrong,
    score,
    maxScore,
    rows,
  };
}

export function formatRemainingTime(totalSeconds: number): {
  formatted: string;
  isEnding: boolean;
} {
  const clamped = Math.max(0, Math.floor(totalSeconds));
  const hrs = Math.floor(clamped / 3600);
  const mins = Math.floor((clamped % 3600) / 60);
  const secs = clamped % 60;
  const pad = (n: number) => (n < 10 ? `0${n}` : `${n}`);
  return {
    formatted: `${pad(hrs)}:${pad(mins)}:${pad(secs)}`,
    isEnding: clamped < 600,
  };
}
