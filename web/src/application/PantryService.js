export class PantryService {
  constructor(innGateway) {
    this.innGateway = innGateway
  }

  async getPantry() {
    return this.innGateway.getPantry()
  }
}
