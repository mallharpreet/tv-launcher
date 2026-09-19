export type MediaType = 'video' | 'audio' | 'photo';

export type MediaSource = 'local' | 'debrid';

export type MediaItem = {
  id: string;
  source: MediaSource;
  type: MediaType;
  title: string;
  fileName: string;
  thumbnailUrl: string;
  streamUrl: string;
};

export type LibraryRow = {
  id: string;
  title: string;
  items: MediaItem[];
};

export type WeatherSnapshot = {
  location: string;
  temperature: number;
  condition: string;
};

export type HomeResponse = {
  weather: WeatherSnapshot | null;
  rows: LibraryRow[];
};

export type LibraryResponse = {
  items: MediaItem[];
};
