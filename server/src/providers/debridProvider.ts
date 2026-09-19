import { isVideoFile, titleFromFileName } from '../libraryService.js';
import type { MediaItem } from '../types.js';

const API_BASE = 'https://api.real-debrid.com/rest/1.0';
const DOWNLOAD_PREFIX = 'debrid-dl-';
const TORRENT_PREFIX = 'debrid-tr-';

type DebridDownload = {
  id: string;
  filename: string;
  mimeType?: string;
  link: string;
  download?: string;
};

type DebridTorrent = {
  id: string;
  filename: string;
  status: string;
  links?: string[];
};

export function isDebridId(id: string): boolean {
  return id.startsWith(DOWNLOAD_PREFIX) || id.startsWith(TORRENT_PREFIX);
}

function isVideoName(fileName: string): boolean {
  if (isVideoFile(fileName)) {
    return true;
  }

  return fileName.toLowerCase().includes('video');
}

async function debridGet(token: string, path: string): Promise<unknown> {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  if (!response.ok) {
    throw new Error(`Real-Debrid request failed: ${response.status}`);
  }

  return response.json();
}

async function unrestrictLink(token: string, link: string): Promise<string> {
  const body = new URLSearchParams();
  body.set('link', link);

  const response = await fetch(`${API_BASE}/unrestrict/link`, {
    method: 'POST',
    headers: {
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/x-www-form-urlencoded',
    },
    body,
  });

  if (!response.ok) {
    throw new Error(`Real-Debrid unrestrict failed: ${response.status}`);
  }

  const payload = (await response.json()) as { download?: string };

  if (!payload.download) {
    throw new Error('Real-Debrid did not return a stream URL');
  }

  return payload.download;
}

function toDownloadItem(entry: DebridDownload): MediaItem {
  const id = `${DOWNLOAD_PREFIX}${entry.id}`;

  return {
    id,
    source: 'debrid',
    type: 'video',
    title: titleFromFileName(entry.filename),
    fileName: entry.filename,
    thumbnailUrl: `/api/media/${id}/thumbnail`,
    streamUrl: `/api/media/${id}/stream`,
  };
}

function toTorrentItem(entry: DebridTorrent): MediaItem {
  const id = `${TORRENT_PREFIX}${entry.id}`;

  return {
    id,
    source: 'debrid',
    type: 'video',
    title: titleFromFileName(entry.filename),
    fileName: entry.filename,
    thumbnailUrl: `/api/media/${id}/thumbnail`,
    streamUrl: `/api/media/${id}/stream`,
  };
}

export async function listDebridItems(token: string): Promise<MediaItem[]> {
  if (!token) {
    return [];
  }

  const [downloads, torrents] = await Promise.all([
    debridGet(token, '/downloads?limit=50'),
    debridGet(token, '/torrents?limit=50'),
  ]);

  const downloadItems = Array.isArray(downloads)
    ? (downloads as DebridDownload[]).filter(function keepVideoDownload(entry) {
        return isVideoName(entry.filename);
      }).map(toDownloadItem)
    : [];

  const torrentItems = Array.isArray(torrents)
    ? (torrents as DebridTorrent[])
        .filter(function keepFinishedTorrent(entry) {
          return entry.status === 'downloaded';
        })
        .map(toTorrentItem)
    : [];

  return downloadItems.concat(torrentItems);
}

export async function resolveDebridStreamUrl(token: string, id: string): Promise<string | null> {
  if (!token) {
    return null;
  }

  if (id.startsWith(DOWNLOAD_PREFIX)) {
    const downloadId = id.slice(DOWNLOAD_PREFIX.length);
    const downloads = (await debridGet(token, '/downloads?limit=50')) as DebridDownload[];
    const match = downloads.find(function findDownload(entry) {
      return entry.id === downloadId;
    });

    if (!match) {
      return null;
    }

    if (match.download) {
      return match.download;
    }

    return unrestrictLink(token, match.link);
  }

  if (id.startsWith(TORRENT_PREFIX)) {
    const torrentId = id.slice(TORRENT_PREFIX.length);
    const info = (await debridGet(token, `/torrents/info/${torrentId}`)) as DebridTorrent;
    const firstLink = info.links && info.links[0];

    if (!firstLink) {
      return null;
    }

    return unrestrictLink(token, firstLink);
  }

  return null;
}

export function debridTitleFromId(items: MediaItem[], id: string): string {
  const match = items.find(function findItem(item) {
    return item.id === id;
  });

  return match ? match.title : 'Debrid';
}
