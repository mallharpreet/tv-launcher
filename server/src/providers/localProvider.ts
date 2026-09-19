import { findMediaPath, listLibrary } from '../libraryService.js';
import type { MediaItem } from '../types.js';

export function listLocalItems(mediaRoot: string): MediaItem[] {
  return listLibrary(mediaRoot);
}

export function findLocalPath(mediaRoot: string, id: string): string | null {
  return findMediaPath(mediaRoot, id);
}
