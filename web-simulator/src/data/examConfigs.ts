import type { ExamConfig, ExamMode, NeetQuestion } from '../types/exam';
import allQuestionsData from './neetQuestions.json';

export const ALL_NEET_QUESTIONS = allQuestionsData as NeetQuestion[];

export const EXAM_CONFIGS: Record<ExamMode, ExamConfig> = {
  'full-neet': {
    mode: 'full-neet',
    title: 'NEET (UG) Full Mock Test — Official NTA Question Bank',
    paperLabel: 'FULL MOCK (178 Q)',
    durationMinutes: 180,
    subjects: ['Physics', 'Chemistry', 'Botany', 'Zoology'],
  },
  physics: {
    mode: 'physics',
    title: 'NEET — PHYSICS (Official NTA Paper ID 177)',
    paperLabel: 'PHYSICS',
    durationMinutes: 180,
    subjects: ['Physics'],
  },
  chemistry: {
    mode: 'chemistry',
    title: 'NEET — CHEMISTRY (Official NTA Paper ID 176)',
    paperLabel: 'CHEMISTRY',
    durationMinutes: 180,
    subjects: ['Chemistry'],
  },
  biology: {
    mode: 'biology',
    title: 'NEET — BIOLOGY (Botany + Zoology, Official NTA Paper ID 175)',
    paperLabel: 'BIOLOGY',
    durationMinutes: 180,
    subjects: ['Botany', 'Zoology'],
  },
};

export function getQuestionsForMode(mode: ExamMode): NeetQuestion[] {
  const cfg = EXAM_CONFIGS[mode];
  return ALL_NEET_QUESTIONS.filter((q) => cfg.subjects.includes(q.subject));
}
