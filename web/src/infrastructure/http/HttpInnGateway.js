import { InnGateway } from '../../domain/ports/InnGateway.js'
import { ProcessedOrder } from '../../domain/models/ProcessedOrder.js'
import { PantryItem } from '../../domain/models/PantryItem.js'
import { Shipment } from '../../domain/models/Shipment.js'
import { RoomInfo } from '../../domain/models/RoomInfo.js'
import { Occupant } from '../../domain/models/Occupant.js'
import { RejectedRoom } from '../../domain/models/RejectedRoom.js'
import { Subscription } from '../../domain/models/Subscription.js'
import { LastNightSummary } from '../../domain/models/LastNightSummary.js'
import { PresentTraveller } from '../../domain/models/PresentTraveller.js'
import { Traveller } from '../../domain/models/Traveller.js'
import { Stay } from '../../domain/models/Stay.js'
import { Employee } from '../../domain/models/Employee.js'
import { RejectedAmenity } from '../../domain/models/RejectedAmenity.js'
import { StayBreakdown } from '../../domain/models/StayBreakdown.js'

export class HttpInnGateway extends InnGateway {
  constructor(baseUrl) {
    super()
    this.baseUrl = baseUrl
  }

  async checkHeartbeat() {
    try {
      const response = await fetch(`${this.baseUrl}/heartbeat?token=web`)
      if (!response.ok) {
        return false
      }
      // A sleeping host can answer with a "waking up" page of its own: only the service echoing the token counts.
      const body = await response.json()
      return body.token === 'web'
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
          room.cleanedLastNight,
          room.occupants.map((o) => new Occupant(o.existenceNumber, o.travellerName, o.species, o.roomNumber, o.lastMealSatisfied)),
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
        new RejectedRoom(rejection.roomNumber, rejection.operation, rejection.reason, rejection.rejectedAtNight),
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

  async getSubscriptions() {
    const response = await fetch(`${this.baseUrl}/subscriptions`)
    if (!response.ok) {
      throw new Error('Failed to fetch subscriptions')
    }
    const body = await response.json()
    return body.map(
      (s) =>
        new Subscription(s.subscriptionName, s.foodType, s.quantity, s.period, s.status, s.refusalReason, s.nextDeliveryNight),
    )
  }

  async subscribe(subscription) {
    const response = await fetch(`${this.baseUrl}/subscriptions`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        subscriptionName: subscription.subscriptionName,
        foodType: subscription.foodType,
        quantity: subscription.quantity,
        period: subscription.period,
      }),
    })
    if (!response.ok) {
      throw new Error('Failed to subscribe')
    }
  }

  async cancelSubscription(subscriptionName) {
    const response = await fetch(`${this.baseUrl}/subscriptions/${encodeURIComponent(subscriptionName)}`, {
      method: 'DELETE',
    })
    if (!response.ok) {
      throw new Error('Failed to cancel subscription')
    }
  }

  async getPresentTravellers() {
    const response = await fetch(`${this.baseUrl}/inn/travellers`)
    if (!response.ok) {
      throw new Error('Failed to fetch present travellers')
    }
    const body = await response.json()
    return body.map(
      (t) =>
        new PresentTraveller(
          t.existenceNumber,
          t.travellerName,
          t.species,
          t.roomNumber,
          t.lastMealSatisfied,
          t.currentForm ?? null,
          t.copiedFrom ?? null,
        ),
    )
  }

  async getTraveller(existenceNumber) {
    const response = await fetch(`${this.baseUrl}/travellers/${encodeURIComponent(existenceNumber)}`)
    if (response.status === 404) {
      return null // unknown traveller
    }
    if (!response.ok) {
      throw new Error('Failed to fetch traveller')
    }
    const t = await response.json()
    const stays = t.stays.map(
      (s) =>
        new Stay(
          s.status,
          s.reservedAtNight,
          s.package,
          s.nights,
          s.roomNumber,
          s.firstNight,
          s.lastNight,
          s.refusalReason,
          s.totalBilledAmount,
        ),
    )
    return new Traveller(t.existenceNumber, t.travellerName, t.species, t.massKg, t.homeDimension, stays)
  }

  async bookStay(stay) {
    const response = await fetch(`${this.baseUrl}/stays`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        existenceNumber: stay.existenceNumber,
        travellerName: stay.travellerName,
        species: stay.species,
        massKg: stay.massKg,
        homeDimension: stay.homeDimension,
        package: stay.roomPackage,
        nights: stay.nights,
        privateRoom: stay.privateRoom,
      }),
    })
    if (!response.ok) {
      throw new Error('Failed to book stay')
    }
  }

  async getLastNight() {
    const response = await fetch(`${this.baseUrl}/nights/last`)
    if (response.status === 404) {
      return null // no night has been executed yet
    }
    if (!response.ok) {
      throw new Error('Failed to fetch last night')
    }
    const body = await response.json()
    return new LastNightSummary(body.night, body.servings, body.departures, body.shift, body.transformations ?? [])
  }

  async getStaff() {
    const response = await fetch(`${this.baseUrl}/staff`)
    if (!response.ok) {
      throw new Error('Failed to fetch staff')
    }
    const body = await response.json()
    return body.map(
      (e) => new Employee(e.staffName, e.species, e.consecutiveNights, e.exhausted, e.currentPost, e.currentFoodType),
    )
  }

  async hireEmployee(employee) {
    const response = await fetch(`${this.baseUrl}/staff`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ staffName: employee.staffName, species: employee.species }),
    })
    if (!response.ok) {
      throw new Error('Failed to hire employee')
    }
  }

  async executeNight(staffingPolicy) {
    const response = await fetch(`${this.baseUrl}/nights`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ staffingPolicy }),
    })
    if (!response.ok) {
      throw new Error('Failed to execute night')
    }
    const body = await response.json()
    return body.number
  }

  async subscribeAmenity(existenceNumber, { amenity, diet }) {
    const response = await fetch(`${this.baseUrl}/stays/${encodeURIComponent(existenceNumber)}/amenities`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ amenity, diet }),
    })
    if (!response.ok) {
      throw new Error('Failed to subscribe amenity')
    }
  }

  async getRejectedAmenities() {
    const response = await fetch(`${this.baseUrl}/amenities/rejections`)
    if (!response.ok) {
      throw new Error('Failed to fetch rejected amenities')
    }
    const body = await response.json()
    return body.map((r) => new RejectedAmenity(r.existenceNumber, r.amenity, r.rejectedAtNight, r.reason))
  }

  async getStayBreakdown(existenceNumber) {
    const response = await fetch(`${this.baseUrl}/stays/${encodeURIComponent(existenceNumber)}/breakdown`)
    if (response.status === 404) {
      return null // unknown traveller or no ongoing stay
    }
    if (!response.ok) {
      throw new Error('Failed to fetch stay breakdown')
    }
    const b = await response.json()
    return new StayBreakdown(
      b.existenceNumber,
      b.privateRoom,
      b.baseAppetite,
      b.baseRate,
      b.amenities,
      b.finalAppetite,
      b.finalRate,
      b.servings.map((s) => ({ foodType: s.foodType, portions: s.portions })),
    )
  }
}
