(function () {

  function openModal(orderId) {
    if (document.getElementById('payment-gateway-modal')) return;

    const modal = document.createElement('div');
    modal.id = 'payment-gateway-modal';
    modal.innerHTML = `
      <style>
        #payment-gateway-modal { position:fixed; inset:0; z-index:9999; }
        .pg-overlay { position:absolute; inset:0; background:rgba(0,0,0,.6); }
        .pg-content { width:400px;height:600px;margin:5% auto;background:#fff;border-radius:8px; }
        iframe { width:100%;height:100%;border:0; }
      </style>
      <div class="pg-overlay"></div>
      <div class="pg-content">
        <iframe src="http://localhost:3001/checkout?orderId=${orderId}&embedded=true"></iframe>
      </div>
    `;
    document.body.appendChild(modal);
  }

  function closeModal() {
    const modal = document.getElementById('payment-gateway-modal');
    if (modal) modal.remove();
  }

  class PaymentGateway {
    constructor(options) {
      this.orderId = options.orderId;
      this.onSuccess = options.onSuccess || function () {};
      this.onFailure = options.onFailure || function () {};
    }

    open() {
      openModal(this.orderId);
      window.addEventListener('message', (e) => {
        if (e.data.type === 'payment_success') {
          this.onSuccess(e.data.data);
          closeModal();
        }
        if (e.data.type === 'payment_failed') {
          this.onFailure(e.data.data);
          closeModal();
        }
      });
    }
  }

  window.PaymentGateway = PaymentGateway;

})();
