export class NightService {
  constructor(innGateway) {
    this.innGateway = innGateway
  }

  async executeNight() {
    return this.innGateway.executeNight()
  }

  // Null while no night has been executed yet.
  async getLastNight() {
    return this.innGateway.getLastNight()
  }
}
