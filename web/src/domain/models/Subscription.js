export class Subscription {
  constructor(subscriptionName, foodType, quantity, period, status, refusalReason, nextDeliveryNight) {
    this.subscriptionName = subscriptionName
    this.foodType = foodType
    this.quantity = quantity
    this.period = period
    this.status = status
    this.refusalReason = refusalReason
    this.nextDeliveryNight = nextDeliveryNight
  }
}
