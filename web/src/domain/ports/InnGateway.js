// Port: contract the application layer relies on, fulfilled by an infrastructure adapter.
export class InnGateway {
  async checkHeartbeat() {
    throw new Error('not implemented')
  }

  async getCurrentNight() {
    throw new Error('not implemented')
  }

  async placeOrder(_order) {
    throw new Error('not implemented')
  }

  async getOrders() {
    throw new Error('not implemented')
  }

  async getPantry() {
    throw new Error('not implemented')
  }

  async getRooms() {
    throw new Error('not implemented')
  }

  async getRejectedRooms() {
    throw new Error('not implemented')
  }

  async configureRoom(_room) {
    throw new Error('not implemented')
  }

  async reconfigureRoom(_roomNumber, _room) {
    throw new Error('not implemented')
  }

  async getSubscriptions() {
    throw new Error('not implemented')
  }

  async subscribe(_subscription) {
    throw new Error('not implemented')
  }

  async cancelSubscription(_subscriptionName) {
    throw new Error('not implemented')
  }

  async getPresentTravellers() {
    throw new Error('not implemented')
  }

  async getTraveller(_existenceNumber) {
    throw new Error('not implemented')
  }

  async bookStay(_stay) {
    throw new Error('not implemented')
  }

  async getLastNight() {
    throw new Error('not implemented')
  }

  async getStaff() {
    throw new Error('not implemented')
  }

  async hireEmployee(_employee) {
    throw new Error('not implemented')
  }

  async executeNight(_staffingPolicy) {
    throw new Error('not implemented')
  }

  async subscribeAmenity(_existenceNumber, _amenity) {
    throw new Error('not implemented')
  }

  async getRejectedAmenities() {
    throw new Error('not implemented')
  }

  async getStayBreakdown(_existenceNumber) {
    throw new Error('not implemented')
  }
}
