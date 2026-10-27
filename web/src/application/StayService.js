import { StayRequest } from '../domain/models/StayRequest.js'

export class StayService {
  constructor(innGateway) {
    this.innGateway = innGateway
  }

  async getPresentTravellers() {
    return this.innGateway.getPresentTravellers()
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
