import './Tabs.css';

const tabs = [
  { key: 'dashboard', label: 'Painel' },
  { key: 'investments', label: 'Meus Ativos' },
];

export default function Tabs({ activeTab, onTabChange }) {
  return (
    <nav className="tabs">
      {tabs.map((tab) => (
        <button
          key={tab.key}
          className={`tabs__btn ${activeTab === tab.key ? 'tabs__btn--active' : ''}`}
          onClick={() => onTabChange(tab.key)}
        >
          {tab.label}
        </button>
      ))}
    </nav>
  );
}
