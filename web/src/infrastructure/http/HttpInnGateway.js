import { InnGateway } from '../../domain/ports/InnGateway.js'
import { ProcessedOrder } from '../../domain/models/ProcessedOrder.js'
import { PantryItem } from '../../domain/models/PantryItem.js'
import { Shipment } from '../../domain/models/Shipment.js'
import { RoomInfo } from '../../domain/models/RoomInfo.js'
import { Occupant } from '../../domain/models/Occupant.js'
import { RejectedRoom } from '../../domain/models/RejectedRoom.js'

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

  async getPantry() {
    const response = await fetch(`${this.baseUrl}/pantry`)
    if (!response.ok) {
      throw new Error('Failed to fetch pantry')
    }
    const body = await response.json()
    return body.reserves.map(
      (item) =>
        new PantryItem(
          item.foodType,
          item.maxCapacity,
          item.stockedQuantity,
          item.shipments.map((s) => new Shipment(s.quantity, s.stockedAtNight, s.discardedAtNight)),
          item.totalDiscarded,
          item.totalOverflowed,
        ),
    )
  }

  async getRooms() {
    const response = await fetch(`${this.baseUrl}/rooms`)
    if (!response.ok) {
      throw new Error('Failed to fetch rooms')
    }
    const body = await response.json()
    return body.map(
      (room) =>
        new RoomInfo(
          room.roomNumber,
          room.atmosphere,
          room.gravity,
          room.temperature,
          room.capacity,
          room.freePlaces,
          room.occupants.map((o) => new Occupant(o.existenceNumber, o.travellerName)),
        ),
    )
  }

  async getRejectedRooms() {
    const response = await fetch(`${this.baseUrl}/rooms/rejections`)
    if (!response.ok) {
      throw new Error('Failed to fetch rejected rooms')
    }
    const body = await response.json()
    return body.map(
      (rejection) =>
        new RejectedRoom(rejection.roomNumber, rejection.operation, rejection.reason, rejection.rejectedNight),
    )
  }

  async configureRoom(room) {
    const response = await fetch(`${this.baseUrl}/rooms`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        roomNumber: room.roomNumber,
        atmosphere: room.atmosphere,
        gravity: room.gravity,
        temperature: room.temperature,
        capacity: room.capacity,
      }),
    })
    if (!response.ok) {
      throw new Error('Failed to configure room')
    }
  }

  async reconfigureRoom(roomNumber, room) {
    const response = await fetch(`${this.baseUrl}/rooms/${roomNumber}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        atmosphere: room.atmosphere,
        gravity: room.gravity,
        temperature: room.temperature,
        capacity: room.capacity,
      }),
    })
    if (!response.ok) {
      throw new Error('Failed to reconfigure room')
    }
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
