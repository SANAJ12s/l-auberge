export class RoomInfo {
  constructor(roomNumber, atmosphere, gravity, temperature, capacity, freePlaces, cleanedLastNight, occupants) {
    this.roomNumber = roomNumber
    this.atmosphere = atmosphere
    this.gravity = gravity
    this.temperature = temperature
    this.capacity = capacity
    this.freePlaces = freePlaces
    this.cleanedLastNight = cleanedLastNight // true / false, or null when the inn has not said
    this.occupants = occupants
  }
}
