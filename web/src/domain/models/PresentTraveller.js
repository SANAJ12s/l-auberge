export class PresentTraveller {
  constructor(existenceNumber, travellerName, species, roomNumber, lastMealSatisfied) {
    this.existenceNumber = existenceNumber
    this.travellerName = travellerName
    this.species = species
    this.roomNumber = roomNumber
    this.lastMealSatisfied = lastMealSatisfied // true / false, or null before their first meal
  }
}
