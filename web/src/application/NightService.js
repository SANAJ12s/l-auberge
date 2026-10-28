export class NightService {
  constructor(innGateway) {
    this.innGateway = innGateway
  }

  // The staffing policy decides whether housekeeping or the kitchen picks its staff first that night.
  async executeNight(staffingPolicy) {
    return this.innGateway.executeNight(staffingPolicy)
  }

  // Null while no night has been executed yet.
  async getLastNight() {
    return this.innGateway.getLastNight()
  }
}
