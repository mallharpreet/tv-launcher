import { getThumbnailUrl } from './apiClient';
import type { MediaItem } from './types';

export type LibraryViewCallbacks = {
  onPlay: (item: MediaItem) => void;
};

function createPosterCard(item: MediaItem, onPlay: (item: MediaItem) => void): HTMLButtonElement {
  const button = document.createElement('button');
  button.className = 'poster-card';
  button.type = 'button';
  button.setAttribute('data-id', item.id);

  const image = document.createElement('img');
  image.className = 'poster-image';
  image.alt = item.title;
  image.src = getThumbnailUrl(item);

  const title = document.createElement('span');
  title.className = 'poster-title';
  title.textContent = item.title;

  function handlePlayClick(): void {
    onPlay(item);
  }

  button.appendChild(image);
  button.appendChild(title);
  button.addEventListener('click', handlePlayClick);

  return button;
}

export function renderLibrary(
  root: HTMLElement,
  items: MediaItem[],
  callbacks: LibraryViewCallbacks
): void {
  root.innerHTML = '';

  const page = document.createElement('section');
  page.className = 'library-page';

  const header = document.createElement('header');
  header.className = 'library-header';

  const heading = document.createElement('h1');
  heading.textContent = 'TV Launcher';

  const subtitle = document.createElement('p');
  subtitle.textContent = 'Your movies, on your TV.';

  header.appendChild(heading);
  header.appendChild(subtitle);

  const rowLabel = document.createElement('h2');
  rowLabel.className = 'row-label';
  rowLabel.textContent = 'Movies';

  page.appendChild(header);
  page.appendChild(rowLabel);

  if (items.length === 0) {
    const empty = document.createElement('p');
    empty.className = 'empty-state';
    empty.textContent = 'Add mp4 files to the media folder, then refresh.';
    page.appendChild(empty);
    root.appendChild(page);
    return;
  }

  const row = document.createElement('div');
  row.className = 'poster-row';

  items.forEach(function appendCard(item) {
    row.appendChild(createPosterCard(item, callbacks.onPlay));
  });

  page.appendChild(row);
  root.appendChild(page);
}
