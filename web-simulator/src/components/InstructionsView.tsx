import React, { useState } from 'react';
import type { ExamConfig, ExamLanguage } from '../types/exam';

interface InstructionsViewProps {
  config: ExamConfig;
  language: ExamLanguage;
  onLanguageChange: (lang: ExamLanguage) => void;
  onProceed: () => void;
}

export const InstructionsView: React.FC<InstructionsViewProps> = ({
  config,
  language,
  onLanguageChange,
  onProceed,
}) => {
  const [accepted, setAccepted] = useState(false);
  const [showWarn, setShowWarn] = useState(false);

  const handleProceed = () => {
    if (!accepted) {
      setShowWarn(true);
      return;
    }
    onProceed();
  };

  return (
    <>
      <div className="nta-instructions-banner">
        <div className="nta-instructions-banner-inner">
          <h1>GENERAL INSTRUCTIONS</h1>
          <div>
            <label
              htmlFor="default-lang"
              style={{ display: 'block', fontSize: 12, color: '#555', marginBottom: 4 }}
            >
              Choose Your Default Language
            </label>
            <select
              id="default-lang"
              className="nta-lang-select"
              value={language}
              onChange={(e) => onLanguageChange(e.target.value as ExamLanguage)}
            >
              <option value="English">English</option>
              <option value="Hindi">Hindi (where available)</option>
            </select>
          </div>
        </div>
      </div>

      <main className="nta-instructions-body">
        <h3 style={{ textAlign: 'center', marginTop: 0, fontWeight: 700 }}>
          Please read the instructions carefully
        </h3>

        <h4>General Instructions:</h4>
        <ol>
          <li>
            Total duration of <strong>{config.title}</strong> is{' '}
            <strong>{config.durationMinutes} min</strong>.
          </li>
          <li>
            The clock will be set at the server. The countdown timer in the top right corner of
            screen will display the remaining time available for you to complete the examination.
            When the timer reaches zero, the examination will end by itself. You will not be
            required to end or submit your examination.
          </li>
          <li>
            The Questions Palette displayed on the right side of screen will show the status of
            each question using one of the following symbols:
            <ol className="nta-legend-inline" style={{ marginTop: 10 }}>
              <li>
                <img src="/nta-assets/QuizIcons/Logo1.png" alt="Not Visited" width={28} height={24} />
                <span>You have not visited the question yet.</span>
              </li>
              <li>
                <img src="/nta-assets/QuizIcons/Logo2.png" alt="Not Answered" width={28} height={24} />
                <span>You have not answered the question.</span>
              </li>
              <li>
                <img src="/nta-assets/QuizIcons/Logo3.png" alt="Answered" width={28} height={24} />
                <span>You have answered the question.</span>
              </li>
              <li>
                <img
                  src="/nta-assets/QuizIcons/Logo4.png"
                  alt="Marked for Review"
                  width={28}
                  height={24}
                />
                <span>
                  You have NOT answered the question, but have marked the question for review.
                </span>
              </li>
              <li>
                <img
                  src="/nta-assets/QuizIcons/Logo5.png"
                  alt="Answered and Marked"
                  width={28}
                  height={24}
                />
                <span>
                  The question(s) &quot;Answered and Marked for Review&quot; will be considered for
                  evaluation.
                </span>
              </li>
            </ol>
          </li>
          <li>
            You can click on the &quot;&gt;&quot; arrow which appears to the left of question
            palette to collapse the question palette thereby maximizing the question window. To view
            the question palette again, you can click on &quot;&lt;&quot; which appears on the right
            side of question window.
          </li>
          <li>
            You can click on{' '}
            <img src="/nta-assets/QuizIcons/down.png" alt="Down" width={18} height={18} /> to
            navigate to the bottom and{' '}
            <img src="/nta-assets/QuizIcons/up.png" alt="Up" width={18} height={18} /> to navigate
            to top of the question area, without scrolling.
          </li>
        </ol>

        <h4>Navigating to a Question:</h4>
        <ol start={6}>
          <li>
            To answer a question, do the following:
            <ol type="a">
              <li>
                Click on the question number in the Question Palette at the right of your screen to
                go to that numbered question directly. Note that using this option does NOT save
                your answer to the current question.
              </li>
              <li>
                Click on <strong>Save &amp; Next</strong> to save your answer for the current
                question and then go to the next question.
              </li>
              <li>
                Click on <strong>Save &amp; Mark for Review</strong> to save your answer for the
                current question, mark it for review, and then go to the next question.
              </li>
            </ol>
          </li>
        </ol>

        <h4>Answering a Question:</h4>
        <ol start={7}>
          <li>
            Procedure for answering a multiple choice type question:
            <ol type="a">
              <li>To select your answer, click on the button of one of the options.</li>
              <li>
                To deselect your chosen answer, click on the <strong>Clear</strong> button.
              </li>
              <li>To change your chosen answer, click on the button of another option.</li>
              <li>
                To save your answer, you MUST click on the <strong>Save &amp; Next</strong> button.
              </li>
            </ol>
          </li>
        </ol>

        <h4>Navigating through sections:</h4>
        <ol start={8}>
          <li>
            Sections in this question paper are displayed on the top bar of the screen. Questions in
            a section can be viewed by clicking on the section name. The section you are currently
            viewing is highlighted.
          </li>
          <li>
            After clicking the <strong>Save &amp; Next</strong> button on the last question for a
            section, you will automatically be taken to the first question of the next section.
          </li>
        </ol>

        <div
          style={{
            borderTop: '1px solid #e0e0e0',
            paddingTop: 12,
            marginTop: 16,
            color: '#d9534f',
            fontWeight: 600,
          }}
        >
          Please note all questions will appear in your default language. This language can be
          changed for a particular question later on.
        </div>

        <div className="nta-declaration">
          <input
            id="declaration-check"
            type="checkbox"
            checked={accepted}
            onChange={(e) => {
              setAccepted(e.target.checked);
              if (e.target.checked) setShowWarn(false);
            }}
            style={{ marginTop: 4, width: 16, height: 16, cursor: 'pointer' }}
          />
          <label htmlFor="declaration-check" style={{ cursor: 'pointer', fontSize: 13 }}>
            I have read and understood the instructions. All computer hardware allotted to me are in
            proper working condition. I declare that I am not in possession of / not wearing / not
            carrying any prohibited gadget like mobile phone, bluetooth devices etc. / any
            prohibited material with me into the Examination Hall. I agree that in case of not
            adhering to the instructions, I shall be liable to be debarred from this Test and/or to
            disciplinary action, which may include ban from future Tests / Examinations.
          </label>
        </div>

        <div style={{ maxWidth: 320, margin: '18px auto 0' }}>
          <button
            type="button"
            className="nta-btn nta-btn-success nta-btn-lg nta-btn-block"
            onClick={handleProceed}
          >
            PROCEED
          </button>
        </div>
      </main>

      {showWarn && (
        <div className="nta-modal-backdrop" role="dialog" aria-modal="true">
          <div className="nta-modal-box">
            <h3>Instructions</h3>
            <p style={{ marginBottom: 18 }}>
              Please accept the terms and conditions before proceeding.
            </p>
            <button
              type="button"
              className="nta-btn nta-btn-primary"
              onClick={() => setShowWarn(false)}
            >
              OK
            </button>
          </div>
        </div>
      )}
    </>
  );
};
