export class PantryItem {
  constructor(foodType, maxCapacity, stockedQuantity, shipments, totalDiscarded, totalOverflowed) {
    this.foodType = foodType
    this.maxCapacity = maxCapacity
    this.stockedQuantity = stockedQuantity
    this.shipments = shipments
    this.totalDiscarded = totalDiscarded
    this.totalOverflowed = totalOverflowed
  }
}
