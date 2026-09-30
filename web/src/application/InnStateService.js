export class InnStateService {
  constructor(innGateway) {
    this.innGateway = innGateway
  }

  async getCurrentNight() {
    return this.innGateway.getCurrentNight()
  }
}
