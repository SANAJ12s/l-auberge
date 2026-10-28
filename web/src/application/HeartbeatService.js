export class HeartbeatService {
  constructor(services) {
    // services: [{ name, gateway }]
    this.services = services
  }

  async checkAll() {
    return Promise.all(
      this.services.map(async ({ name, gateway }) => ({
        name,
        isUp: await gateway.checkHeartbeat(),
      })),
    )
  }
}
