export class NightService {
  constructor(innGateway) {
    this.innGateway = innGateway
  }

  async executeNight() {
    return this.innGateway.executeNight()
  }
}
