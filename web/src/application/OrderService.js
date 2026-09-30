import { Order } from '../domain/models/Order.js'

export class OrderService {
  constructor(innGateway) {
    this.innGateway = innGateway
  }

  async placeOrder({ foodType, quantity, deliveryDelay }) {
    const order = new Order(foodType, quantity, deliveryDelay)
    await this.innGateway.placeOrder(order)
  }

  async listOrders() {
    return this.innGateway.getOrders()
  }
}
