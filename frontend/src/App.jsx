import { useState, useEffect, useCallback } from 'react';
import Tabs from './components/Tabs';
import Dashboard from './components/Dashboard';
import InvestmentList from './components/InvestmentList';
import InvestmentForm from './components/InvestmentForm';
import MarketPriceModal from './components/MarketPriceModal';
import ConfirmDialog from './components/ConfirmDialog';
import AuthPage from './components/AuthPage';
import { useAuth } from './context/AuthContext';
import { useWebSocket } from './hooks/useWebSocket';
import { fetchInvestments, fetchSummary, deleteInvestment, startSimulation, stopSimulation, getSimulationStatus } from './api/investmentApi';

export default function App() {
  const { isAuthenticated, user, logout } = useAuth();

  const [activeTab, setActiveTab] = useState('dashboard');
  const [investments, setInvestments] = useState([]);
  const [summary, setSummary] = useState(null);
  const [filterType, setFilterType] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Simulation
  const [simRunning, setSimRunning] = useState(false);
  const [simLoading, setSimLoading] = useState(false);

  useEffect(() => {
    if (!isAuthenticated) return;
    getSimulationStatus()
      .then((data) => setSimRunning(data.running))
      .catch(() => {});
  }, [isAuthenticated]);

  const toggleSimulation = async () => {
    setSimLoading(true);
    try {
      if (simRunning) {
        await stopSimulation();
        setSimRunning(false);
      } else {
        await startSimulation();
        setSimRunning(true);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setSimLoading(false);
    }
  };

  // Modals
  const [showForm, setShowForm] = useState(false);
  const [selectedInvestment, setSelectedInvestment] = useState(null);
  const [marketPriceTarget, setMarketPriceTarget] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const loadData = useCallback(async () => {
    if (!isAuthenticated) return;
    setLoading(true);
    setError('');
    try {
      const [invData, sumData] = await Promise.all([
        fetchInvestments(filterType),
        fetchSummary(),
      ]);
      setInvestments(invData);
      setSummary(sumData);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [filterType, isAuthenticated]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  // WebSocket: refresh on price updates
  const handlePriceUpdate = useCallback(() => {
    loadData();
  }, [loadData]);

  useWebSocket(isAuthenticated ? handlePriceUpdate : null);

  const handleNew = () => {
    setSelectedInvestment(null);
    setShowForm(true);
  };

  const handleEdit = (inv) => {
    setSelectedInvestment(inv);
    setShowForm(true);
  };

  const handleFormSave = () => {
    setShowForm(false);
    setSelectedInvestment(null);
    loadData();
  };

  const handleFormCancel = () => {
    setShowForm(false);
    setSelectedInvestment(null);
  };

  const handleUpdatePrice = (inv) => {
    setMarketPriceTarget(inv);
  };

  const handlePriceSave = () => {
    setMarketPriceTarget(null);
    loadData();
  };

  const handleDeleteClick = (inv) => {
    setDeleteTarget(inv);
  };

  const handleDeleteConfirm = async () => {
    try {
      await deleteInvestment(deleteTarget.id);
      setDeleteTarget(null);
      loadData();
    } catch (err) {
      setError(err.message);
      setDeleteTarget(null);
    }
  };

  if (!isAuthenticated) {
    return <AuthPage />;
  }

  return (
    <div className="app">
      <header className="app__header">
        <h1>Carteira de Investimentos</h1>
        <div className="app__user-info">
          <button
            className={`btn btn--sm ${simRunning ? 'btn--danger' : 'btn--success'}`}
            onClick={toggleSimulation}
            disabled={simLoading}
          >
            {simLoading ? '...' : simRunning ? 'Parar Simulação' : 'Iniciar Simulação'}
          </button>
          {simRunning && <span className="sim-indicator">LIVE</span>}
          <span>Olá, {user?.username}</span>
          <button className="btn btn--outline btn--sm" onClick={logout}>Sair</button>
        </div>
      </header>

      <main className="app__main">
        <Tabs activeTab={activeTab} onTabChange={setActiveTab} />

        {error && <p className="app__error">{error}</p>}

        {loading && investments.length === 0 ? (
          <p className="app__loading">Carregando...</p>
        ) : (
          <>
            {activeTab === 'dashboard' && <Dashboard summary={summary} />}

            {activeTab === 'investments' && (
              <InvestmentList
                investments={investments}
                filterType={filterType}
                onFilterChange={setFilterType}
                onNew={handleNew}
                onEdit={handleEdit}
                onDelete={handleDeleteClick}
                onUpdatePrice={handleUpdatePrice}
              />
            )}
          </>
        )}
      </main>

      {showForm && (
        <InvestmentForm
          investment={selectedInvestment}
          onSave={handleFormSave}
          onCancel={handleFormCancel}
        />
      )}

      {marketPriceTarget && (
        <MarketPriceModal
          investment={marketPriceTarget}
          onSave={handlePriceSave}
          onCancel={() => setMarketPriceTarget(null)}
        />
      )}

      {deleteTarget && (
        <ConfirmDialog
          message={`Tem certeza que deseja excluir o ativo ${deleteTarget.symbol}?`}
          onConfirm={handleDeleteConfirm}
          onCancel={() => setDeleteTarget(null)}
        />
      )}
    </div>
  );
}
