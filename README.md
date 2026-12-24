# NTA CBT NEET (UG) Simulator

An independent, faithful reproduction of the official National Testing Agency (NTA) Computer Based Test (CBT) interface (`https://nta.ac.in/Quiz`) for NEET (UG) practice, powered by verified official NTA question papers and answer keys.

## Features Implemented

1. **Complete Official NTA CBT Workflow**:
   - **Landing Page**: Exam & paper selection (NEET Full Mock, Physics, Chemistry, Biology), optional candidate name, configurable duration (default 180 minutes), and in-progress session resume.
   - **Candidate Login**: Official NTA Demo Login screen (`System Name: [C0001]`, candidate info strip, disabled demo credentials, `LOGIN` button).
   - **General Instructions**: Full NTA instructions with 5-status palette legend, language selector (`English` / `Hindi`), and mandatory declaration checkbox before `PROCEED`.
   - **Examination Interface**:
     - Candidate info strip with avatar, `Candidate Name`, `Exam Name: NEET`, dynamic `Subject Name`, and `Remaining Time` pill (`#0098da`, turning `#ff0000` under 10 minutes).
     - Section tabs (`Physics`, `Chemistry`, `Botany`, `Zoology`) for multi-subject tests.
     - Scrollable question pane with NTA up/down quick-scroll buttons and 4 radio options (`1 )`–`4 )`).
     - Exact NTA action buttons: `SAVE & NEXT`, `CLEAR`, `SAVE & MARK FOR REVIEW`, `MARK FOR REVIEW & NEXT`, `<< BACK`, `NEXT >>`, and `SUBMIT`.
     - Collapsible right-hand Question Palette (`>` / `<` toggle) with dashed-border live status counts and 8-column grid using official NTA status shapes.
     - Keyboard shortcut blocking modal (`Warning! Not Allowed.`) during active exam, matching NTA's live behavior.
     - `localStorage` persistence so browser refreshes preserve answers, statuses, and remaining time.
   - **Submission & Result Flow**:
     - `Exam Summary` confirmation table (overall + per-section breakdown) with `YES` / `NO`.
     - `Thank you, Submitted Successfully.` screen (plus automatic submission on timer expiry).
     - `Score Card` & searchable, paginated answer-key table (`+4` correct, `-1` incorrect; both `Answered` and `Answered & Marked for Review` evaluated per NTA rules) with per-question image review modal.

## Setup & Execution

### Standard Node / pnpm Environment (Linux / macOS / Windows)
```bash
pnpm install
pnpm dev       # Start development server at http://localhost:5173
pnpm test      # Run Vitest state-machine tests
pnpm build     # Type-check and build production bundle in dist/
```

### Android Termux Note
On Android shared storage (`/storage/emulated/0`), symlinks and native `.node` binaries are restricted by the OS. Install dependencies in `$HOME/.cbt-runner` and symlink `src`, `public`, `index.html`, `tsconfig*.json`, and `vite.config.ts` there to run `tsc`, `vitest`, and `vite`.
