import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const currentFilePath = fileURLToPath(import.meta.url);
const serverDir = path.resolve(path.dirname(currentFilePath), '..');

function applyEnvLine(line: string): void {
  const trimmed = line.trim();

  if (!trimmed || trimmed.startsWith('#')) {
    return;
  }

  const separator = trimmed.indexOf('=');

  if (separator < 1) {
    return;
  }

  const key = trimmed.slice(0, separator).trim();
  const value = trimmed.slice(separator + 1).trim();

  if (!process.env[key]) {
    process.env[key] = value;
  }
}

export function getEnvPath(): string {
  return path.join(serverDir, '.env');
}

export function loadEnvFile(): void {
  const envPath = getEnvPath();

  if (!fs.existsSync(envPath)) {
    return;
  }

  const content = fs.readFileSync(envPath, 'utf8');
  content.split('\n').forEach(applyEnvLine);
}

export function upsertEnvValues(values: Record<string, string>): void {
  const envPath = getEnvPath();
  const existing = fs.existsSync(envPath) ? fs.readFileSync(envPath, 'utf8') : '';
  const lines = existing ? existing.split('\n') : [];
  const keys = Object.keys(values);
  const seen: Record<string, boolean> = {};

  const nextLines = lines.map(function updateLine(line) {
    const trimmed = line.trim();
    const separator = trimmed.indexOf('=');

    if (!trimmed || trimmed.startsWith('#') || separator < 1) {
      return line;
    }

    const key = trimmed.slice(0, separator).trim();

    if (!(key in values)) {
      return line;
    }

    seen[key] = true;
    return `${key}=${values[key]}`;
  });

  keys.forEach(function appendMissing(key) {
    if (!seen[key]) {
      nextLines.push(`${key}=${values[key]}`);
    }
  });

  fs.writeFileSync(envPath, nextLines.filter(Boolean).join('\n') + '\n');
}
