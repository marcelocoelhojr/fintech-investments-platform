import './ConfirmDialog.css';

export default function ConfirmDialog({ message, onConfirm, onCancel }) {
  return (
    <div className="overlay" onClick={onCancel}>
      <div className="confirm-dialog" onClick={(e) => e.stopPropagation()}>
        <p className="confirm-dialog__message">{message}</p>
        <div className="confirm-dialog__actions">
          <button className="btn btn--danger" onClick={onConfirm}>
            Confirmar
          </button>
          <button className="btn btn--outline" onClick={onCancel}>
            Cancelar
          </button>
        </div>
      </div>
    </div>
  );
}
