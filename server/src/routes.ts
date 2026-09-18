import fs from 'node:fs';
import type { FastifyInstance, FastifyReply, FastifyRequest } from 'fastify';
import type { AppConfig } from './config.js';
import { findMediaPath, listLibrary, titleFromFileName } from './libraryService.js';
import { sendFileStream } from './streamService.js';
import { createPlaceholderSvg, createThumbnailJpeg } from './thumbnailService.js';
import path from 'node:path';

type IdParams = {
  id: string;
};

function sendHealth(_request: FastifyRequest, reply: FastifyReply): void {
  reply.send({ ok: true });
}

function createSendLibrary(config: AppConfig) {
  function sendLibrary(_request: FastifyRequest, reply: FastifyReply): void {
    reply.send({ items: listLibrary(config.mediaRoot) });
  }

  return sendLibrary;
}

function createSendMediaStream(config: AppConfig) {
  function sendMediaStream(request: FastifyRequest<{ Params: IdParams }>, reply: FastifyReply): void {
    const mediaPath = findMediaPath(config.mediaRoot, request.params.id);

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
    const mediaPath = findMediaPath(config.mediaRoot, request.params.id);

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
  app.get('/api/library', createSendLibrary(config));
  app.get('/api/media/:id/stream', createSendMediaStream(config));
  app.get('/api/media/:id/thumbnail', createSendThumbnail(config));
}

export function ensureMediaFolder(mediaRoot: string): void {
  if (!fs.existsSync(mediaRoot)) {
    fs.mkdirSync(mediaRoot, { recursive: true });
  }
}
