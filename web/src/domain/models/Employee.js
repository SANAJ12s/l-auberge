export class Employee {
  constructor(staffName, species, consecutiveNights, exhausted, currentPost, currentFoodType) {
    this.staffName = staffName
    this.species = species
    this.consecutiveNights = consecutiveNights
    this.exhausted = exhausted // worked three nights in a row, must rest
    this.currentPost = currentPost // KITCHEN / FRESHNESS / HOUSEKEEPING, or null when resting
    this.currentFoodType = currentFoodType // what they cook or keep fresh, or null
  }
}
