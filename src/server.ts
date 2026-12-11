import { createApp } from './app';

const PORT = Number(process.env.PORT) || 3000;
const { app } = createApp();

app.listen(PORT, () => {
  console.log(`Courier Shipment Tracking server running at http://localhost:${PORT}`);
});
