// The hosted services sleep when nobody uses them and take about a minute to wake. This service keeps asking for their
// heartbeat until all of them answer, or gives up after a while so the visitor can be told and try again.
export class WakeUpService {
  constructor(heartbeatService, options = {}) {
    this.heartbeatService = heartbeatService
    this.attemptTimeoutMs = options.attemptTimeoutMs ?? 20_000
    this.retryDelayMs = options.retryDelayMs ?? 3_000
    this.giveUpAfterMs = options.giveUpAfterMs ?? 180_000
    this.now = options.now ?? (() => Date.now())
    this.wait = options.wait ?? ((ms) => new Promise((resolve) => setTimeout(resolve, ms)))
  }

  // onProgress receives each round of statuses: [{ name, isUp }]. Resolves to true once every service is up.
  async waitUntilAllUp(onProgress = () => {}) {
    const startedAt = this.now()
    for (;;) {
      const statuses = await this.checkWithTimeout()
      onProgress(statuses)
      if (statuses.length > 0 && statuses.every((status) => status.isUp)) {
        return true
      }
      if (this.now() - startedAt >= this.giveUpAfterMs) {
        return false
      }
      await this.wait(this.retryDelayMs)
    }
  }

  // A request held by a host that is still waking may take long: past the timeout every service counts as down for
  // this round, and the next round asks again.
  async checkWithTimeout() {
    const timedOut = this.wait(this.attemptTimeoutMs).then(() =>
      this.heartbeatService.services.map(({ name }) => ({ name, isUp: false })),
    )
    return Promise.race([this.heartbeatService.checkAll(), timedOut])
  }
}
