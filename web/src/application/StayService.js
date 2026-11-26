import { StayRequest } from '../domain/models/StayRequest.js'

export class StayService {
  constructor(innGateway, knownTravellers) {
    this.innGateway = innGateway
    this.knownTravellers = knownTravellers
  }

  async getPresentTravellers() {
    const present = await this.innGateway.getPresentTravellers()
    present.forEach((t) => this.knownTravellers.remember(t.existenceNumber, t.species))
    return present
  }

  // The inn's "present" list also holds guests whose stay is only booked; they arrive once it turns ACTIVE.
  // Rendering only: this decides who the inn scene draws sitting in the room. No rule is applied to what is sent.
  async getTravellersInInn() {
    const present = await this.innGateway.getPresentTravellers()
    const details = await Promise.all(present.map((t) => this.innGateway.getTraveller(t.existenceNumber)))
    return present.filter((_, i) => details[i]?.stays.some((stay) => stay.status === 'ACTIVE'))
  }

  // Null when the inn does not know that traveller.
  async getTraveller(existenceNumber) {
    const traveller = await this.innGateway.getTraveller(existenceNumber)
    if (traveller) this.knownTravellers.remember(traveller.existenceNumber, traveller.species)
    return traveller
  }

  async bookStay({ existenceNumber, travellerName, species, massKg, homeDimension, roomPackage, nights, privateRoom }) {
    const stay = new StayRequest(existenceNumber, travellerName, species, massKg, homeDimension, roomPackage, nights, privateRoom)
    await this.innGateway.bookStay(stay)
    this.knownTravellers.remember(existenceNumber, species)
  }
}
