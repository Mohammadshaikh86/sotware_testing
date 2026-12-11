export type ShipmentStatus =
  | 'CREATED'
  | 'PICKED_UP'
  | 'IN_TRANSIT'
  | 'OUT_FOR_DELIVERY'
  | 'DELIVERED'
  | 'CANCELLED';

export interface DeliveryConfirmation {
  receivedBy: string;
  confirmationCode: string;
}

export interface TrackingEvent {
  id: string;
  status: ShipmentStatus;
  location: string;
  description: string;
  timestamp: string;
  deliveryConfirmation?: DeliveryConfirmation;
}

export interface Shipment {
  trackingId: string;
  senderName: string;
  recipientName: string;
  origin: string;
  destination: string;
  weightKg: number;
  currentStatus: ShipmentStatus;
  createdAt: string;
  updatedAt: string;
  events: TrackingEvent[];
}

export interface CreateShipmentInput {
  senderName: string;
  recipientName: string;
  origin: string;
  destination: string;
  weightKg: number;
}

export interface AddEventInput {
  status: ShipmentStatus;
  location: string;
  description?: string;
  timestamp?: string;
  deliveryConfirmation?: Partial<DeliveryConfirmation>;
}
