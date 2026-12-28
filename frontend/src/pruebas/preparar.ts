import '@testing-library/jest-dom/vitest';

// jsdom no implementa la apertura de <dialog>.
HTMLDialogElement.prototype.showModal = function mostrar() {
  this.open = true;
};
HTMLDialogElement.prototype.close = function cerrar() {
  this.open = false;
};
