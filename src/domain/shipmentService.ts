import crypto from 'crypto';
import {
  AddEventInput,
  CreateShipmentInput,
  DeliveryConfirmation,
  Shipment,
  ShipmentStatus,
  TrackingEvent,
} from './types';

/**
 * Typed domain error carrying an HTTP status code and machine-readable error code.
 */
export class ShipmentError extends Error {
  readonly statusCode: number;
  readonly code: string;

  constructor(statusCode: number, code: string, message: string) {
    super(message);
    this.name = 'ShipmentError';
    this.statusCode = statusCode;
    this.code = code;
  }
}

/**
 * Valid state transitions for a courier parcel lifecycle.
 */
export const ALLOWED_TRANSITIONS: Record<ShipmentStatus, readonly ShipmentStatus[]> = {
  CREATED: ['PICKED_UP', 'CANCELLED'],
  PICKED_UP: ['IN_TRANSIT', 'CANCELLED'],
  IN_TRANSIT: ['OUT_FOR_DELIVERY'],
  OUT_FOR_DELIVERY: ['DELIVERED'],
  DELIVERED: [],
  CANCELLED: [],
};

export const ALL_STATUSES: readonly ShipmentStatus[] = [
  'CREATED',
  'PICKED_UP',
  'IN_TRANSIT',
  'OUT_FOR_DELIVERY',
  'DELIVERED',
  'CANCELLED',
];

const DEFAULT_DESCRIPTIONS: Record<ShipmentStatus, string> = {
  CREATED: 'Shipment order created and label generated.',
  PICKED_UP: 'Parcel picked up by courier.',
  IN_TRANSIT: 'Parcel in transit to destination hub.',
  OUT_FOR_DELIVERY: 'Parcel is out for delivery with local courier.',
  DELIVERED: 'Parcel delivered to recipient.',
  CANCELLED: 'Shipment cancelled prior to transit.',
};

/**
 * In-memory Courier Shipment Tracking service enforcing strict state-machine rules.
 */
export class ShipmentService {
  private readonly shipments = new Map<string, Shipment>();

  /**
   * Generates a unique demo tracking ID in the format TRK-YYYYMMDD-XXXXXX.
   */
  generateTrackingId(now = new Date()): string {
    const datePart = now.toISOString().slice(0, 10).replace(/-/g, '');
    let candidate = '';
    do {
      const randomPart = crypto.randomBytes(3).toString('hex').toUpperCase();
      candidate = `TRK-${datePart}-${randomPart}`;
    } while (this.shipments.has(candidate));
    return candidate;
  }

  /**
   * Creates a new shipment in CREATED state with an initial tracking timeline event.
   */
  createShipment(input: CreateShipmentInput): Shipment {
    const senderName = input.senderName?.trim();
    const recipientName = input.recipientName?.trim();
    const origin = input.origin?.trim();
    const destination = input.destination?.trim();
    const weightKg = Number(input.weightKg);

    if (!senderName || !recipientName || !origin || !destination) {
      throw new ShipmentError(
        400,
        'INVALID_SHIPMENT_DATA',
        'senderName, recipientName, origin, and destination are required.'
      );
    }
    if (!Number.isFinite(weightKg) || weightKg <= 0) {
      throw new ShipmentError(
        400,
        'INVALID_WEIGHT',
        'weightKg must be a positive number.'
      );
    }

    const nowIso = new Date().toISOString();
    const trackingId = this.generateTrackingId();
    const initialEvent: TrackingEvent = {
      id: crypto.randomUUID(),
      status: 'CREATED',
      location: origin,
      description: DEFAULT_DESCRIPTIONS.CREATED,
      timestamp: nowIso,
    };

    const shipment: Shipment = {
      trackingId,
      senderName,
      recipientName,
      origin,
      destination,
      weightKg,
      currentStatus: 'CREATED',
      createdAt: nowIso,
      updatedAt: nowIso,
      events: [initialEvent],
    };

    this.shipments.set(trackingId, shipment);
    return this.cloneShipment(shipment);
  }

  /**
   * Retrieves a shipment and its chronological tracking timeline by tracking ID.
   */
  getShipment(trackingId: string): Shipment {
    const normalizedId = trackingId.trim().toUpperCase();
    const shipment = this.shipments.get(normalizedId);
    if (!shipment) {
      throw new ShipmentError(
        404,
        'TRACKING_ID_NOT_FOUND',
        `No shipment found for tracking ID "${trackingId}".`
      );
    }
    return this.cloneShipment(shipment);
  }

  /**
   * Lists all shipments sorted newest-first.
   */
  listShipments(): Shipment[] {
    return Array.from(this.shipments.values())
      .map((s) => this.cloneShipment(s))
      .sort((a, b) => b.createdAt.localeCompare(a.createdAt));
  }

  /**
   * Appends a new tracking event after enforcing duplicate, transition, timestamp,
   * and delivery confirmation validations.
   */
  addShipmentEvent(trackingId: string, input: AddEventInput): Shipment {
    const normalizedId = trackingId.trim().toUpperCase();
    const shipment = this.shipments.get(normalizedId);
    if (!shipment) {
      throw new ShipmentError(
        404,
        'TRACKING_ID_NOT_FOUND',
        `No shipment found for tracking ID "${trackingId}".`
      );
    }

    if (!ALL_STATUSES.includes(input.status)) {
      throw new ShipmentError(
        400,
        'UNKNOWN_STATUS',
        `Unsupported shipment status "${String(input.status)}".`
      );
    }

    const location = input.location?.trim();
    if (!location) {
      throw new ShipmentError(400, 'MISSING_LOCATION', 'Event location is required.');
    }

    // Reject duplicate event if the same status was already recorded on this shipment.
    const alreadyRecorded = shipment.events.some((ev) => ev.status === input.status);
    if (alreadyRecorded) {
      throw new ShipmentError(
        409,
        'DUPLICATE_EVENT',
        `Duplicate event: status "${input.status}" has already been recorded for "${normalizedId}".`
      );
    }

    // Reject out-of-order or invalid state transitions.
    const allowedNext = ALLOWED_TRANSITIONS[shipment.currentStatus];
    if (!allowedNext.includes(input.status)) {
      throw new ShipmentError(
        400,
        'INVALID_STATE_TRANSITION',
        `Invalid transition from "${shipment.currentStatus}" to "${input.status}". Allowed next states: ${
          allowedNext.length > 0 ? allowedNext.join(', ') : 'none (terminal state)'
        }.`
      );
    }

    // Enforce chronological event timestamp ordering when an explicit timestamp is supplied.
    const lastEvent = shipment.events[shipment.events.length - 1];
    let eventTimestamp = new Date().toISOString();
    if (input.timestamp !== undefined) {
      const parsedMs = Date.parse(input.timestamp);
      if (Number.isNaN(parsedMs)) {
        throw new ShipmentError(
          400,
          'INVALID_TIMESTAMP',
          `Invalid ISO timestamp "${input.timestamp}".`
        );
      }
      if (parsedMs < Date.parse(lastEvent.timestamp)) {
        throw new ShipmentError(
          400,
          'OUT_OF_ORDER_TIMESTAMP',
          `Out-of-order event timestamp "${input.timestamp}" precedes latest event "${lastEvent.timestamp}".`
        );
      }
      eventTimestamp = new Date(parsedMs).toISOString();
    }

    // Ensure timestamp stays strictly >= lastEvent even within the same millisecond.
    if (Date.parse(eventTimestamp) < Date.parse(lastEvent.timestamp)) {
      eventTimestamp = lastEvent.timestamp;
    }

    // Require delivery confirmation when transitioning to DELIVERED.
    let confirmation: DeliveryConfirmation | undefined;
    if (input.status === 'DELIVERED') {
      const receivedBy = input.deliveryConfirmation?.receivedBy?.trim();
      const confirmationCode = input.deliveryConfirmation?.confirmationCode?.trim();
      if (!receivedBy || !confirmationCode) {
        throw new ShipmentError(
          400,
          'MISSING_DELIVERY_CONFIRMATION',
          'Transition to DELIVERED requires deliveryConfirmation with non-empty receivedBy and confirmationCode.'
        );
      }
      confirmation = { receivedBy, confirmationCode };
    }

    const newEvent: TrackingEvent = {
      id: crypto.randomUUID(),
      status: input.status,
      location,
      description: input.description?.trim() || DEFAULT_DESCRIPTIONS[input.status],
      timestamp: eventTimestamp,
      ...(confirmation ? { deliveryConfirmation: confirmation } : {}),
    };

    shipment.events.push(newEvent);
    shipment.currentStatus = input.status;
    shipment.updatedAt = eventTimestamp;

    return this.cloneShipment(shipment);
  }

  /**
   * Clears all stored shipments (used by automated test isolation).
   */
  clear(): void {
    this.shipments.clear();
  }

  private cloneShipment(shipment: Shipment): Shipment {
    return {
      ...shipment,
      events: shipment.events.map((ev) => ({
        ...ev,
        ...(ev.deliveryConfirmation
          ? { deliveryConfirmation: { ...ev.deliveryConfirmation } }
          : {}),
      })),
    };
  }
}
