export class NightService {
  constructor(innGateway, knownTravellers) {
    this.innGateway = innGateway
    this.knownTravellers = knownTravellers
  }

  // The staffing policy decides whether housekeeping or the kitchen picks its staff first that night.
  async executeNight(staffingPolicy) {
    return this.innGateway.executeNight(staffingPolicy)
  }

  // Null while no night has been executed yet.
  // Whoever left the inn that night is on their way to the consulate: the UI notes who they are.
  async getLastNight() {
    const night = await this.innGateway.getLastNight()
    night?.departures.forEach((d) => this.knownTravellers.remember(d.existenceNumber))
    return night
  }
}
