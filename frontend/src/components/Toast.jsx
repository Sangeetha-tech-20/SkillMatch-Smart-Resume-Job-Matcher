export default function Toast({ message, type = 'success', onClose }) {
  if (!message) return null
  return (
    <div className={`toast ${type}`} role="status">
      <span>{type === 'error' ? '!' : '✓'}</span>
      <p>{message}</p>
      <button onClick={onClose}>×</button>
    </div>
  )
}
