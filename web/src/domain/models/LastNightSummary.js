export class LastNightSummary {
  constructor(night, servings, departures) {
    this.night = night
    this.servings = servings // [{ existenceNumber, foodType, required, received }]
    this.departures = departures // [{ existenceNumber, cause }]
  }
}
