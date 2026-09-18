import { buildApp } from './app.js';
import { listLanAddresses, loadConfig } from './config.js';

async function startServer(): Promise<void> {
  const config = loadConfig();
  const app = await buildApp(config);

  await app.listen({
    host: config.host,
    port: config.port,
  });

  const lanAddresses = listLanAddresses();
  app.log.info(`Media folder: ${config.mediaRoot}`);
  app.log.info(`Local UI: http://127.0.0.1:${config.port}`);

  lanAddresses.forEach(function logLanAddress(address) {
    app.log.info(`TV URL: http://${address}:${config.port}`);
  });
}

startServer().catch(function handleStartError(error) {
  console.error(error);
  process.exit(1);
});
