export class StaffService {
  constructor(innGateway) {
    this.innGateway = innGateway
  }

  async getStaff() {
    return this.innGateway.getStaff()
  }

  // Like orders, a hiring is queued by the inn and only takes effect when the night runs.
  async hire({ staffName, species }) {
    await this.innGateway.hireEmployee({ staffName, species })
  }
}
