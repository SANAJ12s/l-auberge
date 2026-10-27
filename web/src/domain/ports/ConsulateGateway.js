// Port: contract the application layer relies on, fulfilled by an infrastructure adapter.
export class ConsulateGateway {
  async checkHeartbeat() {
    throw new Error('not implemented')
  }

  async getStatus() {
    throw new Error('not implemented')
  }

  async getDimensions() {
    throw new Error('not implemented')
  }

  async submitEntryRules(_dimension, _lanes) {
    throw new Error('not implemented')
  }

  async executeHearing() {
    throw new Error('not implemented')
  }

  async getLastHearing() {
    throw new Error('not implemented')
  }

  async getCurrentPassageFile(_existenceNumber) {
    throw new Error('not implemented')
  }

  async getPassageFile(_existenceNumber, _visit) {
    throw new Error('not implemented')
  }
}
