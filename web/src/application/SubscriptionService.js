export class SubscriptionService {
  constructor(innGateway) {
    this.innGateway = innGateway
  }

  async getSubscriptions() {
    return this.innGateway.getSubscriptions()
  }

  async subscribe(subscription) {
    return this.innGateway.subscribe(subscription)
  }

  async cancel(subscriptionName) {
    return this.innGateway.cancelSubscription(subscriptionName)
  }
}
