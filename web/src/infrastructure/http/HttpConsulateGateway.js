import { ConsulateGateway } from '../../domain/ports/ConsulateGateway.js'

export class HttpConsulateGateway extends ConsulateGateway {
  constructor(baseUrl) {
    super()
    this.baseUrl = baseUrl
  }

  async checkHeartbeat() {
    try {
      const response = await fetch(`${this.baseUrl}/heartbeat?token=web`)
      return response.ok
    } catch {
      return false
    }
  }
}
