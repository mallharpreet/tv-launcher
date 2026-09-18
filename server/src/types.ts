export type MediaType = 'video' | 'audio' | 'photo';

export type MediaItem = {
  id: string;
  type: MediaType;
  title: string;
  fileName: string;
  thumbnailUrl: string;
  streamUrl: string;
};

export type LibraryResponse = {
  items: MediaItem[];
};
