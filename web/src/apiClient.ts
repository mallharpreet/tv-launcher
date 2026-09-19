import type { HomeResponse, MediaItem } from './types';
import type { PublicSettings, SettingsUpdate } from './settingsTypes';

export async function fetchHome(): Promise<HomeResponse> {
  const response = await fetch('/api/home');

  if (!response.ok) {
    throw new Error('Unable to load home');
  }

  return response.json();
}

export async function fetchSettings(): Promise<PublicSettings> {
  const response = await fetch('/api/settings');

  if (!response.ok) {
    throw new Error('Unable to load server settings');
  }

  return response.json();
}

export async function saveSettings(update: SettingsUpdate): Promise<PublicSettings> {
  const response = await fetch('/api/settings', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(update),
  });

  if (!response.ok) {
    throw new Error('Unable to save server settings');
  }

  return response.json();
}

export function getStreamUrl(item: MediaItem): string {
  return item.streamUrl;
}

export function getThumbnailUrl(item: MediaItem): string {
  return item.thumbnailUrl;
}
