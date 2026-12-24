import React from 'react';

interface NtaHeaderProps {
  onHomeClick?: () => void;
}

export const NtaHeader: React.FC<NtaHeaderProps> = ({ onHomeClick }) => {
  return (
    <>
      <div className="nta-top-bar">
        <button type="button" onClick={onHomeClick} title="Return to Quiz Home">
          <span>&#128100;</span>
          <span>Home</span>
        </button>
      </div>
      <header className="nta-brand-header">
        <div className="nta-brand-row">
          <div className="nta-brand-logos">
            <img src="/nta-assets/150g.png" alt="150 Years of Celebrating The Mahatma" />
            <img src="/nta-assets/NTA_logo.png" alt="National Testing Agency" />
            <img src="/nta-assets/moe1.png" alt="Ministry of Education" />
            <img src="/nta-assets/akam.png" alt="Azadi Ka Amrit Mahotsav" />
          </div>
        </div>
      </header>
    </>
  );
};

export const NtaFooter: React.FC = () => {
  return (
    <footer className="nta-footer">
      &copy; All Rights Reserved - National Testing Agency (CBT Practice Simulator)
    </footer>
  );
};
