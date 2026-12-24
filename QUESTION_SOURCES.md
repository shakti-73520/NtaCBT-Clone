# Question Sources & Provenance

All 178 questions in `src/data/neetQuestions.json` are sourced directly from the official National Testing Agency (NTA) Mock Test Portal (`https://nta.ac.in/Quiz`), with zero AI-generated or fabricated questions.

## Verified Official Papers Included

| Subject | NTA Paper ID | Paper Date | Question Count | Language(s) | Marking Scheme |
| --- | --- | --- | --- | --- | --- |
| Physics | `177` | `2019-10-04` | 45 | English | +4 / -1 |
| Chemistry | `176` | `2019-10-04` | 43 | English | +4 / -1 |
| Botany (Biology Q1–Q45) | `175` | `2019-10-04` | 45 | English + Hindi | +4 / -1 |
| Zoology (Biology Q46–Q90) | `175` | `2019-10-04` | 45 | English + Hindi | +4 / -1 |

## Notes on Authenticity
- NTA's official Chemistry mock (`PaperID=176`) on `nta.ac.in/Quiz` contains 43 questions. Rather than fabricating 2 additional questions, the database preserves the exact 43 official NTA questions.
- Every record retains its official NTA `queid`, `paper_id`, `question_number`, `correct_answer` (`CurrentAnswer` 1–4), `correct_marks`, `incorrect_marks`, and `official_source`.
- All official question images and UI status icons are cached locally under `public/questions/` and `public/nta-assets/` for offline reliability.
