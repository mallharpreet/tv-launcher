import os from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

export type AppConfig = {
  mediaRoot: string;
  port: number;
  host: string;
  webDistDir: string;
  repoRoot: string;
};

const currentFilePath = fileURLToPath(import.meta.url);
const serverSrcDir = path.dirname(currentFilePath);
const serverDir = path.resolve(serverSrcDir, '..');
const repoRoot = path.resolve(serverDir, '..');

function readPort(): number {
  if (!process.env.PORT) {
    return 8787;
  }

  const parsed = Number(process.env.PORT);

  if (Number.isNaN(parsed) || parsed < 1) {
    return 8787;
  }

  return parsed;
}

export function loadConfig(): AppConfig {
  const mediaRoot = process.env.MEDIA_ROOT
    ? path.resolve(process.env.MEDIA_ROOT)
    : path.join(repoRoot, 'media');

  return {
    mediaRoot,
    port: readPort(),
    host: process.env.HOST || '0.0.0.0',
    webDistDir: path.join(repoRoot, 'web', 'dist'),
    repoRoot,
  };
}

export function listLanAddresses(): string[] {
  const interfaces = os.networkInterfaces();
  const addresses: string[] = [];

  Object.values(interfaces).forEach(function collectAddresses(group) {
    if (!group) {
      return;
    }

    group.forEach(function collectAddress(entry) {
      if (entry.family === 'IPv4' && !entry.internal) {
        addresses.push(entry.address);
      }
    });
  });

  return addresses;
}
