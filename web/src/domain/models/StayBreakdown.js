// What the ongoing stay of a traveller costs and eats, before and after their amenities.
export class StayBreakdown {
  constructor(existenceNumber, privateRoom, baseAppetite, baseRate, amenities, finalAppetite, finalRate, servings) {
    this.existenceNumber = existenceNumber
    this.privateRoom = privateRoom
    this.baseAppetite = baseAppetite
    this.baseRate = baseRate
    this.amenities = amenities // e.g. ['SET_MENU', 'CHOSEN_DIET']
    this.finalAppetite = finalAppetite
    this.finalRate = finalRate
    this.servings = servings // [{ foodType, portions }]
  }
}
