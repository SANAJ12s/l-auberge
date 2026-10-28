export class RoomsService {
  constructor(innGateway) {
    this.innGateway = innGateway
  }

  async getRooms() {
    return this.innGateway.getRooms()
  }

  async getRejectedRooms() {
    return this.innGateway.getRejectedRooms()
  }

  async configureRoom(room) {
    return this.innGateway.configureRoom(room)
  }

  async reconfigureRoom(roomNumber, room) {
    return this.innGateway.reconfigureRoom(roomNumber, room)
  }
}
