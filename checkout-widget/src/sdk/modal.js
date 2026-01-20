export function openModal(orderId) {
  if (document.getElementById('payment-gateway-modal')) return;

  const modal = document.createElement('div');
  modal.id = 'payment-gateway-modal';
  modal.innerHTML = `
    <div class="pg-overlay"></div>
    <div class="pg-content">
      <iframe
        src="http://localhost:3001/checkout?orderId=${orderId}&embedded=true"
        id="payment-iframe"
        frameborder="0">
      </iframe>
    </div>
  `;

  document.body.appendChild(modal);
}

export function closeModal() {
  const modal = document.getElementById('payment-gateway-modal');
  if (modal) modal.remove();
}
