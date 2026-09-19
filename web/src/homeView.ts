import { getThumbnailUrl } from './apiClient';
import type { HomeResponse, LibraryRow, MediaItem, WeatherSnapshot } from './types';

export type HomeViewCallbacks = {
  onPlay: (item: MediaItem) => void;
  onRefresh: () => void;
  onOpenServer: () => void;
};

function formatClock(): string {
  return new Date().toLocaleTimeString([], {
    hour: 'numeric',
    minute: '2-digit',
  });
}

let clockTimer = 0;

function startClock(clock: HTMLElement): void {
  function tick(): void {
    clock.textContent = formatClock();
  }

  window.clearInterval(clockTimer);
  clockTimer = window.setInterval(tick, 30000);
}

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

function createWeather(weather: WeatherSnapshot | null): HTMLElement {
  const block = document.createElement('div');
  block.className = 'weather-block';

  if (!weather) {
    block.textContent = '';
    return block;
  }

  const temp = document.createElement('span');
  temp.className = 'weather-temp';
  temp.textContent = `${weather.temperature}°`;

  const meta = document.createElement('span');
  meta.className = 'weather-meta';
  meta.textContent = `${weather.condition} · ${weather.location}`;

  block.appendChild(temp);
  block.appendChild(meta);
  return block;
}

function createRow(row: LibraryRow, onPlay: (item: MediaItem) => void): HTMLElement {
  const section = document.createElement('section');
  section.className = 'shelf';

  const label = document.createElement('h2');
  label.className = 'row-label';
  label.textContent = row.title;

  section.appendChild(label);

  if (row.items.length === 0) {
    const empty = document.createElement('p');
    empty.className = 'empty-state';
    empty.textContent =
      row.id === 'local'
        ? 'Drop videos into the media folder, then refresh.'
        : 'No Debrid files yet.';
    section.appendChild(empty);
    return section;
  }

  const scroller = document.createElement('div');
  scroller.className = 'poster-row';

  row.items.forEach(function appendCard(item) {
    scroller.appendChild(createPosterCard(item, onPlay));
  });

  section.appendChild(scroller);
  return section;
}

export function renderHome(
  root: HTMLElement,
  home: HomeResponse,
  callbacks: HomeViewCallbacks
): void {
  root.innerHTML = '';

  const page = document.createElement('section');
  page.className = 'library-page';

  const header = document.createElement('header');
  header.className = 'library-header';

  const brand = document.createElement('div');
  const heading = document.createElement('h1');
  heading.textContent = 'At Home';
  const subtitle = document.createElement('p');
  subtitle.textContent = 'Your room. Your screen.';
  brand.appendChild(heading);
  brand.appendChild(subtitle);

  const chrome = document.createElement('div');
  chrome.className = 'header-chrome';

  const clock = document.createElement('div');
  clock.className = 'clock';
  clock.textContent = formatClock();

  const refresh = document.createElement('button');
  refresh.className = 'chrome-button';
  refresh.type = 'button';
  refresh.textContent = 'Refresh';

  const server = document.createElement('button');
  server.className = 'chrome-button';
  server.type = 'button';
  server.textContent = 'Server';

  function handleRefreshClick(): void {
    callbacks.onRefresh();
  }

  function handleServerClick(): void {
    callbacks.onOpenServer();
  }

  refresh.addEventListener('click', handleRefreshClick);
  server.addEventListener('click', handleServerClick);

  const chromeRow = document.createElement('div');
  chromeRow.className = 'chrome-row';
  chromeRow.appendChild(refresh);
  chromeRow.appendChild(server);

  chrome.appendChild(createWeather(home.weather));
  chrome.appendChild(clock);
  chrome.appendChild(chromeRow);
  startClock(clock);

  header.appendChild(brand);
  header.appendChild(chrome);
  page.appendChild(header);

  home.rows.forEach(function appendRow(row) {
    page.appendChild(createRow(row, callbacks.onPlay));
  });

  root.appendChild(page);
}
