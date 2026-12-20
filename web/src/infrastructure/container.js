import { HttpInnGateway } from './http/HttpInnGateway.js'
import { HttpConsulateGateway } from './http/HttpConsulateGateway.js'
import { HeartbeatService } from '../application/HeartbeatService.js'
import { InnStateService } from '../application/InnStateService.js'
import { OrderService } from '../application/OrderService.js'
import { NightService } from '../application/NightService.js'
import { PantryService } from '../application/PantryService.js'
import { RoomsService } from '../application/RoomsService.js'
import { SubscriptionService } from '../application/SubscriptionService.js'
import { StayService } from '../application/StayService.js'
import { StaffService } from '../application/StaffService.js'
import { ConsulateService } from '../application/ConsulateService.js'
import { KnownTravellers } from '../application/KnownTravellers.js'
import { AmenityService } from '../application/AmenityService.js'
import { WakeUpService } from '../application/WakeUpService.js'

// Composition root: the only place that wires concrete adapters to the application layer.
const innGateway = new HttpInnGateway('/api/inn')
const consulateGateway = new HttpConsulateGateway('/api/consulate')

export const heartbeatService = new HeartbeatService([
  { name: 'inn', gateway: innGateway },
  { name: 'consulate', gateway: consulateGateway },
])
export const wakeUpService = new WakeUpService(heartbeatService)
export const innStateService = new InnStateService(innGateway)
export const orderService = new OrderService(innGateway)
const knownTravellers = new KnownTravellers()
export const nightService = new NightService(innGateway, knownTravellers)
export const pantryService = new PantryService(innGateway)
export const roomsService = new RoomsService(innGateway)
export const subscriptionService = new SubscriptionService(innGateway)
export const stayService = new StayService(innGateway, knownTravellers)
export const staffService = new StaffService(innGateway)
export const amenityService = new AmenityService(innGateway)
export const consulateService = new ConsulateService(consulateGateway, knownTravellers)
