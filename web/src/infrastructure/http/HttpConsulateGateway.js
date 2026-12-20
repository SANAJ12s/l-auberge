import { ConsulateGateway } from '../../domain/ports/ConsulateGateway.js'
import { ConsulateStatus } from '../../domain/models/ConsulateStatus.js'
import { Dimension } from '../../domain/models/Dimension.js'
import { HearingReport } from '../../domain/models/HearingReport.js'
import { PassageFile } from '../../domain/models/PassageFile.js'

// The consulate explains its refusals in the body ({ error, description } or { message, validations }).
async function failure(response, fallback) {
  try {
    const body = await response.json()
    return new Error(body.description ?? body.validations?.join('; ') ?? body.message ?? fallback)
  } catch {
    return new Error(fallback)
  }
}

export class HttpConsulateGateway extends ConsulateGateway {
  constructor(baseUrl) {
    super()
    this.baseUrl = baseUrl
  }

  async checkHeartbeat() {
    try {
      const response = await fetch(`${this.baseUrl}/heartbeat?token=web`)
      if (!response.ok) {
        return false
      }
      // A sleeping host can answer with a "waking up" page of its own: only the service echoing the token counts.
      const body = await response.json()
      return body.token === 'web'
    } catch {
      return false
    }
  }

  async getStatus() {
    const response = await fetch(`${this.baseUrl}/consulate`)
    if (!response.ok) {
      throw await failure(response, 'Failed to fetch consulate status')
    }
    const body = await response.json()
    return new ConsulateStatus(body.currentHearing, body.lastReceivedNight, body.lastReadNight)
  }

  async getDimensions() {
    const response = await fetch(`${this.baseUrl}/dimensions`)
    if (!response.ok) {
      throw await failure(response, 'Failed to fetch dimensions')
    }
    const body = await response.json()
    return body.map((d) => new Dimension(d.dimension, d.lanes))
  }

  async submitEntryRules(dimension, lanes) {
    const response = await fetch(`${this.baseUrl}/dimensions/${encodeURIComponent(dimension)}/entry-rules`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        lanes: lanes.map((l) => ({ lane: l.lane, entryQuota: l.entryQuota, crossingFee: l.crossingFee })),
      }),
    })
    if (!response.ok) {
      throw await failure(response, 'Failed to submit entry rules')
    }
  }

  async executeHearing() {
    const response = await fetch(`${this.baseUrl}/hearings`, { method: 'POST' })
    if (!response.ok) {
      throw await failure(response, 'Failed to hold the hearing')
    }
    const body = await response.json()
    return body.number
  }

  async getLastHearing() {
    const response = await fetch(`${this.baseUrl}/hearings/last`)
    if (response.status === 404) {
      return null // no hearing held yet
    }
    if (!response.ok) {
      throw await failure(response, 'Failed to fetch the last hearing')
    }
    const body = await response.json()
    return new HearingReport(body.number, body.nightsRead, body.crossings, body.totalCollected)
  }

  async getCurrentPassageFile(existenceNumber) {
    return this.fetchPassageFile(`${this.baseUrl}/files/${encodeURIComponent(existenceNumber)}/current`)
  }

  async getPassageFile(existenceNumber, visit) {
    return this.fetchPassageFile(`${this.baseUrl}/files/${encodeURIComponent(existenceNumber)}/visits/${visit}`)
  }

  // Null when the consulate has no such file.
  async fetchPassageFile(url) {
    const response = await fetch(url)
    if (response.status === 404) {
      return null
    }
    if (!response.ok) {
      throw await failure(response, 'Failed to fetch the passage file')
    }
    const f = await response.json()
    return new PassageFile(f.existenceNumber, f.visit, f.dimension, f.species, f.lane, f.massKg, f.status, f.openedAtHearing, f.boardedAtHearing, f.feePaid)
  }
}
