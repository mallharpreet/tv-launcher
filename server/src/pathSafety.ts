import fs from 'node:fs';
import path from 'node:path';

export function resolveMediaRoot(mediaRoot: string): string {
  return fs.realpathSync(mediaRoot);
}

export function isInsideMediaRoot(mediaRoot: string, candidatePath: string): boolean {
  const root = path.resolve(mediaRoot);
  const candidate = path.resolve(candidatePath);
  const relative = path.relative(root, candidate);

  if (relative.startsWith('..')) {
    return false;
  }

  if (path.isAbsolute(relative)) {
    return false;
  }

  return true;
}

export function createMediaId(relativePath: string): string {
  return Buffer.from(relativePath, 'utf8').toString('base64url');
}

export function readRelativePathFromId(id: string): string {
  return Buffer.from(id, 'base64url').toString('utf8');
}
