import { InnGateway } from '../../domain/ports/InnGateway.js'
import { ProcessedOrder } from '../../domain/models/ProcessedOrder.js'

export class HttpInnGateway extends InnGateway {
  constructor(baseUrl) {
    super()
    this.baseUrl = baseUrl
  }

  async checkHeartbeat() {
    try {
      const response = await fetch(`${this.baseUrl}/heartbeat?token=web`)
      return response.ok
    } catch {
      return false
    }
  }

  async getCurrentNight() {
    const response = await fetch(`${this.baseUrl}/inn`)
    if (!response.ok) {
      throw new Error('Failed to fetch inn state')
    }
    const body = await response.json()
    return body.currentNight
  }

  async placeOrder(order) {
    const response = await fetch(`${this.baseUrl}/orders`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        foodType: order.foodType,
        quantity: order.quantity,
        deliveryDelay: order.deliveryDelay,
      }),
    })
    if (!response.ok) {
      throw new Error('Failed to place order')
    }
  }

  async getOrders() {
    const response = await fetch(`${this.baseUrl}/orders`)
    if (!response.ok) {
      throw new Error('Failed to fetch orders')
    }
    const body = await response.json()
    return body.map(
      (order) =>
        new ProcessedOrder(order.foodType, order.quantity, order.orderedAtNight, order.deliveryNight),
    )
  }

  async executeNight() {
    const response = await fetch(`${this.baseUrl}/nights`, { method: 'POST' })
    if (!response.ok) {
      throw new Error('Failed to execute night')
    }
    const body = await response.json()
    return body.number
  }
}
