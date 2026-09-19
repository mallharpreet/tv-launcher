import fs from 'node:fs';
import path from 'node:path';
import {
  createMediaId,
  isInsideMediaRoot,
  readRelativePathFromId,
  resolveMediaRoot,
} from './pathSafety.js';
import type { MediaItem } from './types.js';

const VIDEO_EXTENSIONS = new Set(['.mp4', '.mkv', '.webm', '.m4v']);

export function isVideoFile(fileName: string): boolean {
  return VIDEO_EXTENSIONS.has(path.extname(fileName).toLowerCase());
}

export function titleFromFileName(fileName: string): string {
  return path.parse(fileName).name.replace(/[._-]+/g, ' ');
}

function collectVideoFiles(directory: string, mediaRoot: string, files: string[]): void {
  const entries = fs.readdirSync(directory, { withFileTypes: true });

  entries.forEach(function visitEntry(entry) {
    if (entry.name.startsWith('.')) {
      return;
    }

    const fullPath = path.join(directory, entry.name);

    if (entry.isDirectory()) {
      collectVideoFiles(fullPath, mediaRoot, files);
      return;
    }

    if (!entry.isFile()) {
      return;
    }

    if (!isVideoFile(entry.name)) {
      return;
    }

    if (!isInsideMediaRoot(mediaRoot, fullPath)) {
      return;
    }

    files.push(fullPath);
  });
}

export function createMediaItem(mediaRoot: string, absolutePath: string): MediaItem {
  const relativePath = path.relative(mediaRoot, absolutePath);
  const id = createMediaId(relativePath);

  return {
    id,
    source: 'local',
    type: 'video',
    title: titleFromFileName(path.basename(absolutePath)),
    fileName: path.basename(absolutePath),
    thumbnailUrl: `/api/media/${id}/thumbnail`,
    streamUrl: `/api/media/${id}/stream`,
  };
}

export function listLibrary(mediaRoot: string): MediaItem[] {
  if (!fs.existsSync(mediaRoot)) {
    fs.mkdirSync(mediaRoot, { recursive: true });
  }

  const resolvedRoot = resolveMediaRoot(mediaRoot);
  const files: string[] = [];
  collectVideoFiles(resolvedRoot, resolvedRoot, files);
  files.sort();

  return files.map(function toMediaItem(absolutePath) {
    return createMediaItem(resolvedRoot, absolutePath);
  });
}

export function findMediaPath(mediaRoot: string, id: string): string | null {
  const relativePath = readRelativePathFromId(id);

  if (!relativePath || relativePath.includes('\0')) {
    return null;
  }

  if (path.isAbsolute(relativePath)) {
    return null;
  }

  const resolvedRoot = resolveMediaRoot(mediaRoot);
  const absolutePath = path.join(resolvedRoot, relativePath);

  if (!isInsideMediaRoot(resolvedRoot, absolutePath)) {
    return null;
  }

  if (!fs.existsSync(absolutePath)) {
    return null;
  }

  const realPath = fs.realpathSync(absolutePath);

  if (!isInsideMediaRoot(resolvedRoot, realPath)) {
    return null;
  }

  if (!isVideoFile(realPath)) {
    return null;
  }

  return realPath;
}
