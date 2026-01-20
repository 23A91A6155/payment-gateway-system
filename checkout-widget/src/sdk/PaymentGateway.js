import { openModal, closeModal } from './modal.js';

export default class PaymentGateway {
  constructor(options) {
    this.key = options.key;
    this.orderId = options.orderId;
    this.onSuccess = options.onSuccess || function () {};
    this.onFailure = options.onFailure || function () {};
    this.onClose = options.onClose || function () {};

    this.handleMessage = this.handleMessage.bind(this);
  }

  open() {
    openModal(this.orderId);
    window.addEventListener('message', this.handleMessage);
  }

  close() {
    closeModal();
    window.removeEventListener('message', this.handleMessage);
    this.onClose();
  }

  handleMessage(event) {
    if (!event.data || !event.data.type) return;

    if (event.data.type === 'payment_success') {
      this.onSuccess(event.data.data);
      this.close();
    }

    if (event.data.type === 'payment_failed') {
      this.onFailure(event.data.data);
      this.close();
    }

    if (event.data.type === 'close_modal') {
      this.close();
    }
  }
}
