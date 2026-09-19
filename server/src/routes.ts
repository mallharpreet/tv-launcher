import fs from 'node:fs';
import path from 'node:path';
import type { FastifyInstance, FastifyReply, FastifyRequest } from 'fastify';
import type { AppConfig } from './config.js';
import { buildHome } from './homeService.js';
import { findMediaPath, titleFromFileName } from './libraryService.js';
import { isDebridId, resolveDebridStreamUrl } from './providers/debridProvider.js';
import { sendFileStream } from './streamService.js';
import { applySettings, readPublicSettings } from './settingsService.js';
import type { SettingsUpdate } from './settingsService.js';
import { createPlaceholderSvg, createThumbnailJpeg } from './thumbnailService.js';

type IdParams = {
  id: string;
};

function sendHealth(_request: FastifyRequest, reply: FastifyReply): void {
  reply.send({ ok: true });
}

function createSendSettings(config: AppConfig) {
  function sendSettings(_request: FastifyRequest, reply: FastifyReply): void {
    reply.send(readPublicSettings(config));
  }

  return sendSettings;
}

function createSaveSettings(config: AppConfig) {
  function saveSettings(request: FastifyRequest<{ Body: SettingsUpdate }>, reply: FastifyReply): void {
    const body = request.body || {};
    reply.send(applySettings(config, body));
  }

  return saveSettings;
}

function createSendHome(config: AppConfig) {
  async function sendHome(_request: FastifyRequest, reply: FastifyReply): Promise<void> {
    const home = await buildHome(config);
    reply.send(home);
  }

  return sendHome;
}

function createSendLibrary(config: AppConfig) {
  async function sendLibrary(_request: FastifyRequest, reply: FastifyReply): Promise<void> {
    const home = await buildHome(config);
    const items = home.rows.flatMap(function collectItems(row) {
      return row.items;
    });
    reply.send({ items });
  }

  return sendLibrary;
}

function createSendMediaStream(config: AppConfig) {
  async function sendMediaStream(
    request: FastifyRequest<{ Params: IdParams }>,
    reply: FastifyReply
  ): Promise<void> {
    const id = decodeURIComponent(request.params.id);

    if (isDebridId(id)) {
      try {
        const streamUrl = await resolveDebridStreamUrl(config.debridToken, id);

        if (!streamUrl) {
          reply.code(404).send({ error: 'Debrid media not found' });
          return;
        }

        reply.redirect(streamUrl);
        return;
      } catch (error) {
        console.error(error);
        reply.code(502).send({ error: 'Debrid stream failed' });
        return;
      }
    }

    const mediaPath = findMediaPath(config.mediaRoot, id);

    if (!mediaPath) {
      reply.code(404).send({ error: 'Media not found' });
      return;
    }

    sendFileStream(request, reply, mediaPath);
  }

  return sendMediaStream;
}

function createSendThumbnail(config: AppConfig) {
  function sendThumbnail(request: FastifyRequest<{ Params: IdParams }>, reply: FastifyReply): void {
    const id = decodeURIComponent(request.params.id);

    if (isDebridId(id)) {
      reply.header('Content-Type', 'image/svg+xml');
      reply.send(createPlaceholderSvg('Debrid'));
      return;
    }

    const mediaPath = findMediaPath(config.mediaRoot, id);

    if (!mediaPath) {
      reply.code(404).send({ error: 'Media not found' });
      return;
    }

    const jpeg = createThumbnailJpeg(mediaPath);

    if (jpeg) {
      reply.header('Content-Type', 'image/jpeg');
      reply.send(jpeg);
      return;
    }

    const title = titleFromFileName(path.basename(mediaPath));
    reply.header('Content-Type', 'image/svg+xml');
    reply.send(createPlaceholderSvg(title));
  }

  return sendThumbnail;
}

export function registerRoutes(app: FastifyInstance, config: AppConfig): void {
  app.get('/api/health', sendHealth);
  app.get('/api/home', createSendHome(config));
  app.get('/api/library', createSendLibrary(config));
  app.get('/api/settings', createSendSettings(config));
  app.post('/api/settings', createSaveSettings(config));
  app.get('/api/media/:id/stream', createSendMediaStream(config));
  app.get('/api/media/:id/thumbnail', createSendThumbnail(config));
}

export function ensureMediaFolder(mediaRoot: string): void {
  if (!fs.existsSync(mediaRoot)) {
    fs.mkdirSync(mediaRoot, { recursive: true });
  }
}
