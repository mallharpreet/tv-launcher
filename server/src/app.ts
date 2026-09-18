import fs from 'node:fs';
import Fastify from 'fastify';
import fastifyStatic from '@fastify/static';
import type { AppConfig } from './config.js';
import { ensureMediaFolder, registerRoutes } from './routes.js';

export async function buildApp(config: AppConfig) {
  const app = Fastify({ logger: true });

  ensureMediaFolder(config.mediaRoot);
  registerRoutes(app, config);

  if (fs.existsSync(config.webDistDir)) {
    await app.register(fastifyStatic, {
      root: config.webDistDir,
      prefix: '/',
    });
  }

  return app;
}
