/** The shapes Logistics' web addresses answer (docs/contracts.md, sections 3.5 and 6). */

export type ShipmentStatus = 'BOOKED' | 'PICKED_UP' | 'IN_TRANSIT' | 'AT_CUSTOMS' | 'DELIVERED' | 'CANCELLED'

/** ShipmentView. `freightMinor` is 0 when there is no charge; `currency` is always the order's. */
export interface Shipment {
  id: string; orderId: string; status: ShipmentStatus; pickupCity: string; pickupCountry: string
  deliveryCity: string; deliveryCountry: string; pickupOn: string; deliverBy: string; weightKg: number
  freightMinor: number; currency: string
}

export interface ShipmentStep { status: ShipmentStatus; place: string | null; happenedAt: string; note: string | null }

/** GET /logistics/shipments/{id} adds the steps so far. */
export interface ShipmentDetail extends Shipment { steps: ShipmentStep[] }
