import './Dashboard.css';

const TYPE_LABELS = {
  ACAO: 'Ações',
  CRIPTO: 'Criptomoedas',
  FUNDO: 'Fundos',
  RENDA_FIXA: 'Renda Fixa',
  OUTRO: 'Outro',
};

const formatBRL = (value) =>
  new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(value);

export default function Dashboard({ summary }) {
  if (!summary) return <p className="dashboard__loading">Carregando resumo...</p>;

  const { totalInvested, totalCurrentValue, totalProfitLoss, totalByType, assetCount } = summary;

  const profitClass =
    totalProfitLoss > 0 ? 'positive' : totalProfitLoss < 0 ? 'negative' : '';

  return (
    <div className="dashboard">
      <div className="dashboard__cards">
        <div className="dashboard__card">
          <span className="dashboard__card-label">Total Investido</span>
          <span className="dashboard__card-value">{formatBRL(totalInvested)}</span>
        </div>
        <div className="dashboard__card">
          <span className="dashboard__card-label">Valor Atual</span>
          <span className="dashboard__card-value">{formatBRL(totalCurrentValue)}</span>
        </div>
        <div className="dashboard__card">
          <span className="dashboard__card-label">Lucro / Prejuízo</span>
          <span className={`dashboard__card-value ${profitClass}`}>
            {totalProfitLoss != null ? formatBRL(totalProfitLoss) : '—'}
          </span>
        </div>
        <div className="dashboard__card">
          <span className="dashboard__card-label">Qtd. de Ativos</span>
          <span className="dashboard__card-value">{assetCount}</span>
        </div>
      </div>

      {totalByType && Object.keys(totalByType).length > 0 && (
        <div className="dashboard__breakdown">
          <h3>Distribuição por Tipo</h3>
          <table className="dashboard__table">
            <thead>
              <tr>
                <th>Tipo</th>
                <th>Valor Investido</th>
              </tr>
            </thead>
            <tbody>
              {Object.entries(totalByType).map(([type, value]) => (
                <tr key={type}>
                  <td>{TYPE_LABELS[type] || type}</td>
                  <td>{formatBRL(value)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
