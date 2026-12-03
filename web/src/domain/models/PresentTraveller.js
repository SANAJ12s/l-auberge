export class PresentTraveller {
  constructor(existenceNumber, travellerName, species, roomNumber, lastMealSatisfied, currentForm = null, copiedFrom = null) {
    this.existenceNumber = existenceNumber
    this.travellerName = travellerName
    this.species = species
    this.roomNumber = roomNumber
    this.lastMealSatisfied = lastMealSatisfied // true / false, or null before their first meal
    this.currentForm = currentForm // a metamorph's form since last night (METAMORPH when natural); null for everyone else
    this.copiedFrom = copiedFrom // existence number of whoever that form was copied from; null in natural form
  }
}
