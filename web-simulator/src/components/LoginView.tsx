import React from 'react';
import type { ExamConfig } from '../types/exam';

interface LoginViewProps {
  config: ExamConfig;
  candidateName: string;
  onLogin: () => void;
}

export const LoginView: React.FC<LoginViewProps> = ({ config, candidateName, onLogin }) => {
  return (
    <>
      <div className="nta-login-header-strip">
        <div className="nta-login-header-inner">
          <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
            <div className="nta-avatar-box" style={{ width: 54, height: 54 }}>
              <span style={{ fontSize: 28, color: '#444' }}>&#128187;</span>
            </div>
            <div className="nta-candidate-meta">
              <div>
                System Name : <span className="meta-val">[C0001]</span>
              </div>
              <div style={{ color: '#f37021', fontWeight: 600, fontSize: 12 }}>
                [Contact Invigilator if the Name and Photograph displayed on the screen is not
                yours]
              </div>
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
            <div className="nta-avatar-box" style={{ width: 54, height: 54 }}>
              <span style={{ fontSize: 28, color: '#555' }}>&#128100;</span>
            </div>
            <div className="nta-candidate-meta">
              <div>
                Candidate Name : <span className="meta-val">{candidateName}</span>
              </div>
              <div>
                Subject Name : <span className="meta-val">[{config.paperLabel}]</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <main className="nta-login-box-wrap">
        <div className="nta-login-card">
          <h4>Login (Demo)</h4>
          <div className="nta-form-group">
            <label htmlFor="demo-username">Username</label>
            <input
              id="demo-username"
              type="text"
              className="nta-input"
              value="127.0.0.1"
              disabled
              readOnly
            />
          </div>
          <div className="nta-form-group">
            <label htmlFor="demo-password">Password</label>
            <input
              id="demo-password"
              type="password"
              className="nta-input"
              value="**********"
              disabled
              readOnly
            />
          </div>
          <button
            type="button"
            className="nta-btn nta-btn-primary nta-btn-lg nta-btn-block"
            onClick={onLogin}
          >
            LOGIN
          </button>
          <div
            style={{
              textAlign: 'center',
              marginTop: 10,
              color: '#f37021',
              fontSize: 12,
              fontWeight: 700,
            }}
          >
            Click Login To proceed
          </div>
        </div>
      </main>
    </>
  );
};
