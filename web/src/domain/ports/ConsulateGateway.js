// Port: contract the application layer relies on, fulfilled by an infrastructure adapter.
export class ConsulateGateway {
  async checkHeartbeat() {
    throw new Error('not implemented')
  }
}
