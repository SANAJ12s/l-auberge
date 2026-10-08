// Port: contract the application layer relies on, fulfilled by an infrastructure adapter.
export class InnGateway {
  async checkHeartbeat() {
    throw new Error('not implemented')
  }

  async getCurrentNight() {
    throw new Error('not implemented')
  }

  async placeOrder(_order) {
    throw new Error('not implemented')
  }

  async getOrders() {
    throw new Error('not implemented')
  }

  async getPantry() {
    throw new Error('not implemented')
  }

  async executeNight() {
    throw new Error('not implemented')
  }
}
