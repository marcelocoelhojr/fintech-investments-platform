import { useState } from 'react';
import { updateMarketPrice } from '../api/investmentApi';
import './MarketPriceModal.css';

const formatBRL = (value) =>
  value != null
    ? new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(value)
    : '—';

export default function MarketPriceModal({ investment, onSave, onCancel }) {
  const [price, setPrice] = useState(investment.currentMarketPrice || '');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    const value = parseFloat(price);
    if (!value || value <= 0) {
      setError('Informe um preço válido.');
      return;
    }

    setSaving(true);
    try {
      await updateMarketPrice(investment.id, value);
      onSave();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="overlay" onClick={onCancel}>
      <div className="price-modal" onClick={(e) => e.stopPropagation()}>
        <h2>Atualizar Preço de Mercado</h2>
        <p className="price-modal__info">
          <strong>{investment.symbol}</strong> — Preço atual:{' '}
          {formatBRL(investment.currentMarketPrice)}
        </p>
        <form onSubmit={handleSubmit}>
          <label>
            Novo Preço de Mercado (R$)
            <input
              type="number"
              step="0.01"
              min="0.01"
              value={price}
              onChange={(e) => setPrice(e.target.value)}
              required
              autoFocus
            />
          </label>

          {error && <p className="price-modal__error">{error}</p>}

          <div className="price-modal__actions">
            <button type="submit" className="btn btn--primary" disabled={saving}>
              {saving ? 'Salvando...' : 'Salvar'}
            </button>
            <button type="button" className="btn btn--outline" onClick={onCancel}>
              Cancelar
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
