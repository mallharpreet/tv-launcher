import type { LibraryResponse, MediaItem } from './types';

export async function fetchLibrary(): Promise<LibraryResponse> {
  const response = await fetch('/api/library');

  if (!response.ok) {
    throw new Error('Unable to load the library');
  }

  return response.json();
}

export function getStreamUrl(item: MediaItem): string {
  return item.streamUrl;
}

export function getThumbnailUrl(item: MediaItem): string {
  return item.thumbnailUrl;
}
