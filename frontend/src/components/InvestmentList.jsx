import './InvestmentList.css';

const TYPE_LABELS = {
  ACAO: 'Ações',
  CRIPTO: 'Criptomoedas',
  FUNDO: 'Fundos',
  RENDA_FIXA: 'Renda Fixa',
  OUTRO: 'Outro',
};

const TYPES = ['ACAO', 'CRIPTO', 'FUNDO', 'RENDA_FIXA', 'OUTRO'];

const formatBRL = (value) =>
  value != null
    ? new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(value)
    : '—';

const formatDate = (date) =>
  date ? new Date(date + 'T00:00:00').toLocaleDateString('pt-BR') : '—';

export default function InvestmentList({
  investments,
  filterType,
  onFilterChange,
  onNew,
  onEdit,
  onDelete,
  onUpdatePrice,
}) {
  return (
    <div className="inv-list">
      <div className="inv-list__header">
        <button className="btn btn--primary" onClick={onNew}>
          + Novo Ativo
        </button>
        <select
          className="inv-list__filter"
          value={filterType || ''}
          onChange={(e) => onFilterChange(e.target.value || null)}
        >
          <option value="">Todos os tipos</option>
          {TYPES.map((t) => (
            <option key={t} value={t}>{TYPE_LABELS[t]}</option>
          ))}
        </select>
      </div>

      {investments.length === 0 ? (
        <p className="inv-list__empty">Nenhum ativo encontrado.</p>
      ) : (
        <div className="inv-list__table-wrapper">
          <table className="inv-list__table">
            <thead>
              <tr>
                <th>Símbolo</th>
                <th>Tipo</th>
                <th>Qtd</th>
                <th>Preço Compra</th>
                <th>Data Compra</th>
                <th>Preço Mercado</th>
                <th>Lucro/Prejuízo</th>
                <th>%</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              {investments.map((inv) => {
                const plClass =
                  inv.profitLoss > 0 ? 'positive' : inv.profitLoss < 0 ? 'negative' : '';
                return (
                  <tr key={inv.id}>
                    <td className="inv-list__symbol">{inv.symbol}</td>
                    <td>{TYPE_LABELS[inv.type] || inv.type}</td>
                    <td>{inv.quantity}</td>
                    <td>{formatBRL(inv.purchasePrice)}</td>
                    <td>{formatDate(inv.purchaseDate)}</td>
                    <td>{formatBRL(inv.currentMarketPrice)}</td>
                    <td className={plClass}>{formatBRL(inv.profitLoss)}</td>
                    <td className={plClass}>
                      {inv.profitLossPercentage != null
                        ? `${inv.profitLossPercentage.toFixed(2)}%`
                        : '—'}
                    </td>
                    <td className="inv-list__actions">
                      <button className="btn btn--sm" onClick={() => onEdit(inv)}>Editar</button>
                      <button className="btn btn--sm btn--outline" onClick={() => onUpdatePrice(inv)}>Preço</button>
                      <button className="btn btn--sm btn--danger" onClick={() => onDelete(inv)}>Excluir</button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
