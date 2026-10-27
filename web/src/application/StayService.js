import { StayRequest } from '../domain/models/StayRequest.js'

export class StayService {
  constructor(innGateway) {
    this.innGateway = innGateway
  }

  async getPresentTravellers() {
    return this.innGateway.getPresentTravellers()
  }

  // The inn's "present" list also holds guests whose stay is only booked; they arrive once it turns ACTIVE.
  async getTravellersInInn() {
    const present = await this.innGateway.getPresentTravellers()
    const details = await Promise.all(present.map((t) => this.innGateway.getTraveller(t.existenceNumber)))
    return present.filter((_, i) => details[i]?.stays.some((stay) => stay.status === 'ACTIVE'))
  }

  // Null when the inn does not know that traveller.
  async getTraveller(existenceNumber) {
    return this.innGateway.getTraveller(existenceNumber)
  }

  async bookStay({ existenceNumber, travellerName, species, massKg, homeDimension, roomPackage, nights }) {
    const stay = new StayRequest(existenceNumber, travellerName, species, massKg, homeDimension, roomPackage, nights)
    await this.innGateway.bookStay(stay)
  }
}
