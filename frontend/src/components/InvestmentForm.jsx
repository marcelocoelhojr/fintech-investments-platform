import { useState, useEffect } from 'react';
import { createInvestment, updateInvestment } from '../api/investmentApi';
import './InvestmentForm.css';

const TYPE_LABELS = {
  ACAO: 'Ações',
  CRIPTO: 'Criptomoedas',
  FUNDO: 'Fundos',
  RENDA_FIXA: 'Renda Fixa',
  OUTRO: 'Outro',
};

const TYPES = ['ACAO', 'CRIPTO', 'FUNDO', 'RENDA_FIXA', 'OUTRO'];

const emptyForm = {
  type: 'ACAO',
  symbol: '',
  quantity: '',
  purchasePrice: '',
  purchaseDate: '',
};

export default function InvestmentForm({ investment, onSave, onCancel }) {
  const [form, setForm] = useState(emptyForm);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const isEditing = !!investment;

  useEffect(() => {
    if (investment) {
      setForm({
        type: investment.type,
        symbol: investment.symbol,
        quantity: investment.quantity,
        purchasePrice: investment.purchasePrice,
        purchaseDate: investment.purchaseDate,
      });
    } else {
      setForm(emptyForm);
    }
  }, [investment]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    const payload = {
      type: form.type,
      symbol: form.symbol.toUpperCase(),
      quantity: parseInt(form.quantity, 10),
      purchasePrice: parseFloat(form.purchasePrice),
      purchaseDate: form.purchaseDate,
    };

    if (!payload.symbol || !payload.quantity || !payload.purchasePrice || !payload.purchaseDate) {
      setError('Preencha todos os campos.');
      return;
    }

    setSaving(true);
    try {
      if (isEditing) {
        await updateInvestment(investment.id, payload);
      } else {
        await createInvestment(payload);
      }
      onSave();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="overlay" onClick={onCancel}>
      <div className="form-modal" onClick={(e) => e.stopPropagation()}>
        <h2>{isEditing ? 'Editar Ativo' : 'Cadastrar Novo Ativo'}</h2>
        <form onSubmit={handleSubmit}>
          <label>
            Tipo
            <select name="type" value={form.type} onChange={handleChange}>
              {TYPES.map((t) => (
                <option key={t} value={t}>{TYPE_LABELS[t]}</option>
              ))}
            </select>
          </label>
          <label>
            Símbolo
            <input
              name="symbol"
              value={form.symbol}
              onChange={handleChange}
              placeholder="Ex: BBAS3"
              required
            />
          </label>
          <label>
            Quantidade
            <input
              name="quantity"
              type="number"
              min="1"
              value={form.quantity}
              onChange={handleChange}
              required
            />
          </label>
          <label>
            Preço de Compra (R$)
            <input
              name="purchasePrice"
              type="number"
              step="0.01"
              min="0.01"
              value={form.purchasePrice}
              onChange={handleChange}
              required
            />
          </label>
          <label>
            Data de Compra
            <input
              name="purchaseDate"
              type="date"
              value={form.purchaseDate}
              onChange={handleChange}
              required
            />
          </label>

          {error && <p className="form-modal__error">{error}</p>}

          <div className="form-modal__actions">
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
