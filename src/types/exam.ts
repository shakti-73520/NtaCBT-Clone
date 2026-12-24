export type SubjectName = 'Physics' | 'Chemistry' | 'Botany' | 'Zoology';

export type QuestionStatus =
  | 'not-visited'
  | 'not-answered'
  | 'answered'
  | 'marked'
  | 'answered-marked';

export type ExamPhase =
  | 'landing'
  | 'login'
  | 'instructions'
  | 'exam'
  | 'summary'
  | 'thankyou'
  | 'result';

export type ExamMode = 'full-neet' | 'physics' | 'chemistry' | 'biology';

export type ExamLanguage = 'English' | 'Hindi';

export interface NeetQuestion {
  id: string;
  queid: number;
  exam_year: number;
  paper_code: string;
  paper_id: number;
  subject: SubjectName;
  chapter: string;
  question_number: number;
  original_question_number?: number;
  question_text: string;
  question_image: string;
  hindi_image: string | null;
  options: string[];
  correct_answer: number; // 1..4
  correct_marks: number;
  incorrect_marks: number;
  official_source: string;
  language: string;
}

export interface ExamConfig {
  mode: ExamMode;
  title: string;
  paperLabel: string;
  durationMinutes: number;
  subjects: SubjectName[];
}

export interface QuestionResponseState {
  status: QuestionStatus;
  selectedOption: number | null; // 1..4 or null
}

export interface ExamState {
  phase: ExamPhase;
  config: ExamConfig;
  candidateName: string;
  language: ExamLanguage;
  questions: NeetQuestion[];
  currentIndex: number;
  responses: Record<string, QuestionResponseState>;
  remainingSeconds: number;
  paletteCollapsed: boolean;
  submitted: boolean;
  autoSubmitted: boolean;
  startedAtIso: string | null;
  submittedAtIso: string | null;
}

export interface SummaryCounts {
  total: number;
  answered: number;
  notAnswered: number;
  marked: number;
  answeredMarked: number;
  notVisited: number;
}

export interface QuestionResultRow {
  displayNo: number;
  subject: SubjectName;
  questionId: string;
  selectedOption: number | null;
  correctOption: number;
  status: 'Correct' | 'Wrong' | 'N/A';
  marksAwarded: number;
  question: NeetQuestion;
}

export interface ScoreCardResult {
  totalQuestions: number;
  totalAttempted: number;
  totalCorrect: number;
  totalWrong: number;
  score: number;
  maxScore: number;
  rows: QuestionResultRow[];
}
