import express, { NextFunction, Request, Response } from 'express';
import path from 'path';
import { ShipmentError, ShipmentService } from './domain/shipmentService';

export function createApp(service = new ShipmentService()) {
  const app = express();
  app.use(express.json());
  app.use(express.static(path.resolve(__dirname, 'public')));

  app.get('/api/health', (_req: Request, res: Response) => {
    res.json({ status: 'ok' });
  });

  app.get('/api/shipments', (_req: Request, res: Response) => {
    res.json({ shipments: service.listShipments() });
  });

  app.post('/api/shipments', (req: Request, res: Response, next: NextFunction) => {
    try {
      const shipment = service.createShipment(req.body ?? {});
      res.status(201).json(shipment);
    } catch (err) {
      next(err);
    }
  });

  app.get('/api/shipments/:trackingId', (req: Request, res: Response, next: NextFunction) => {
    try {
      const shipment = service.getShipment(String(req.params.trackingId));
      res.json(shipment);
    } catch (err) {
      next(err);
    }
  });

  app.post('/api/shipments/:trackingId/events', (req: Request, res: Response, next: NextFunction) => {
    try {
      const shipment = service.addShipmentEvent(String(req.params.trackingId), req.body ?? {});
      res.status(200).json(shipment);
    } catch (err) {
      next(err);
    }
  });

  app.use((err: unknown, _req: Request, res: Response, _next: NextFunction) => {
    if (err instanceof ShipmentError) {
      res.status(err.statusCode).json({
        error: {
          code: err.code,
          message: err.message,
        },
      });
      return;
    }

    res.status(500).json({
      error: {
        code: 'INTERNAL_SERVER_ERROR',
        message: 'An unexpected error occurred.',
      },
    });
  });

  return { app, service };
}
