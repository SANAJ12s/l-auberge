export class StayRequest {
  constructor(existenceNumber, travellerName, species, massKg, homeDimension, roomPackage, nights, privateRoom = false) {
    this.existenceNumber = existenceNumber
    this.travellerName = travellerName
    this.species = species
    this.massKg = massKg
    this.homeDimension = homeDimension
    this.roomPackage = roomPackage
    this.nights = nights
    this.privateRoom = privateRoom
  }
}
