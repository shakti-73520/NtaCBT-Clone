import { describe, expect, it } from 'vitest';
import {
  clearResponse,
  computeScoreCard,
  computeSummaryCounts,
  createInitialExamState,
  formatRemainingTime,
  goToQuestion,
  markForReviewAndNext,
  nextQuestion,
  prevQuestion,
  saveAndMarkForReview,
  saveAndNext,
  selectOption,
  switchSubject,
  tickTimer,
} from './examStateMachine';
import type { ExamConfig, NeetQuestion } from '../types/exam';

const sampleQuestions: NeetQuestion[] = [
  {
    id: 'Q1',
    queid: 101,
    exam_year: 2019,
    paper_code: 'P1',
    paper_id: 177,
    subject: 'Physics',
    chapter: 'Mechanics',
    question_number: 1,
    question_text: 'Physics Q1',
    question_image: '/q1.jpg',
    hindi_image: null,
    options: ['1', '2', '3', '4'],
    correct_answer: 2,
    correct_marks: 4,
    incorrect_marks: -1,
    official_source: 'NTA',
    language: 'English',
  },
  {
    id: 'Q2',
    queid: 102,
    exam_year: 2019,
    paper_code: 'P1',
    paper_id: 177,
    subject: 'Physics',
    chapter: 'Optics',
    question_number: 2,
    question_text: 'Physics Q2',
    question_image: '/q2.jpg',
    hindi_image: null,
    options: ['1', '2', '3', '4'],
    correct_answer: 3,
    correct_marks: 4,
    incorrect_marks: -1,
    official_source: 'NTA',
    language: 'English',
  },
  {
    id: 'Q3',
    queid: 201,
    exam_year: 2019,
    paper_code: 'P2',
    paper_id: 176,
    subject: 'Chemistry',
    chapter: 'Organic',
    question_number: 1,
    question_text: 'Chemistry Q1',
    question_image: '/q3.jpg',
    hindi_image: null,
    options: ['1', '2', '3', '4'],
    correct_answer: 1,
    correct_marks: 4,
    incorrect_marks: -1,
    official_source: 'NTA',
    language: 'English',
  },
  {
    id: 'Q4',
    queid: 301,
    exam_year: 2019,
    paper_code: 'P3',
    paper_id: 175,
    subject: 'Botany',
    chapter: 'Cells',
    question_number: 1,
    question_text: 'Botany Q1',
    question_image: '/q4.jpg',
    hindi_image: null,
    options: ['1', '2', '3', '4'],
    correct_answer: 4,
    correct_marks: 4,
    incorrect_marks: -1,
    official_source: 'NTA',
    language: 'English',
  },
];

const cfg: ExamConfig = {
  mode: 'full-neet',
  title: 'NEET Mock',
  paperLabel: 'FULL MOCK',
  durationMinutes: 180,
  subjects: ['Physics', 'Chemistry', 'Botany'],
};

describe('NTA CBT Exam State Machine', () => {
  it('initializes Q1 as not-answered and Q2..N as not-visited', () => {
    const s = createInitialExamState(cfg, sampleQuestions);
    expect(s.responses.Q1.status).toBe('not-answered');
    expect(s.responses.Q2.status).toBe('not-visited');
    expect(s.responses.Q3.status).toBe('not-visited');
    const counts = computeSummaryCounts(s);
    expect(counts).toEqual({
      total: 4,
      answered: 0,
      notAnswered: 1,
      marked: 0,
      answeredMarked: 0,
      notVisited: 3,
    });
  });

  it('requires an option for Save & Next and Save & Mark for Review', () => {
    const s = createInitialExamState(cfg, sampleQuestions);
    const res1 = saveAndNext(s);
    expect(res1.error).toBe('Please choose an option');
    expect(res1.state.currentIndex).toBe(0);

    const res2 = saveAndMarkForReview(s);
    expect(res2.error).toBe('Please choose an option');
  });

  it('handles Save & Next, Save & Mark, Mark & Next, Clear, and Navigation', () => {
    let s = createInitialExamState(cfg, sampleQuestions);
    s = { ...s, phase: 'exam' };

    // Answer Q1 correctly (option 2) and Save & Next
    s = selectOption(s, 2);
    s = saveAndNext(s).state;
    expect(s.responses.Q1.status).toBe('answered');
    expect(s.currentIndex).toBe(1);
    expect(s.responses.Q2.status).toBe('not-answered');

    // Answer Q2 wrongly (option 1) and Save & Mark for Review
    s = selectOption(s, 1);
    s = saveAndMarkForReview(s).state;
    expect(s.responses.Q2.status).toBe('answered-marked');
    expect(s.currentIndex).toBe(2);

    // Mark Q3 for review without saving answer
    s = markForReviewAndNext(s);
    expect(s.responses.Q3.status).toBe('marked');
    expect(s.currentIndex).toBe(3);

    // Clear Q1 after navigating back
    s = goToQuestion(s, 0);
    s = clearResponse(s);
    expect(s.responses.Q1).toEqual({ status: 'not-answered', selectedOption: null });

    // Re-answer Q1 correctly and Save & Next
    s = selectOption(s, 2);
    s = saveAndNext(s).state;

    // Score card: Q1 (+4), Q2 (-1, answered-marked IS evaluated), Q3 (N/A), Q4 (N/A) => Score = 3
    const score = computeScoreCard(s);
    expect(score.totalAttempted).toBe(2);
    expect(score.totalCorrect).toBe(1);
    expect(score.totalWrong).toBe(1);
    expect(score.score).toBe(3);
  });

  it('switches subjects and handles prev/next boundaries', () => {
    let s = createInitialExamState(cfg, sampleQuestions);
    s = switchSubject(s, 'Botany');
    expect(s.currentIndex).toBe(3);
    expect(s.responses.Q4.status).toBe('not-answered');

    s = nextQuestion(s); // already at last question
    expect(s.currentIndex).toBe(3);

    s = prevQuestion(s);
    expect(s.currentIndex).toBe(2);
  });

  it('auto-submits when timer reaches 0 and formats time-ending under 600s', () => {
    let s = createInitialExamState(cfg, sampleQuestions);
    s = { ...s, phase: 'exam', remainingSeconds: 1 };
    s = tickTimer(s);
    expect(s.remainingSeconds).toBe(0);
    expect(s.submitted).toBe(true);
    expect(s.autoSubmitted).toBe(true);
    expect(s.phase).toBe('thankyou');

    expect(formatRemainingTime(599)).toEqual({ formatted: '00:09:59', isEnding: true });
    expect(formatRemainingTime(600)).toEqual({ formatted: '00:10:00', isEnding: false });
  });
});
