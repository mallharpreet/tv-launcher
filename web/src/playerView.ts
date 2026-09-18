import { getStreamUrl } from './apiClient';
import type { MediaItem } from './types';

export type PlayerViewCallbacks = {
  onClose: () => void;
};

export function renderPlayer(
  root: HTMLElement,
  item: MediaItem,
  callbacks: PlayerViewCallbacks
): void {
  root.innerHTML = '';

  const page = document.createElement('section');
  page.className = 'player-page';

  const video = document.createElement('video');
  video.className = 'player-video';
  video.src = getStreamUrl(item);
  video.controls = true;
  video.autoplay = true;
  video.setAttribute('playsinline', 'true');

  const closeButton = document.createElement('button');
  closeButton.className = 'close-player';
  closeButton.type = 'button';
  closeButton.textContent = 'Back';

  function handleCloseClick(): void {
    video.pause();
    callbacks.onClose();
  }

  closeButton.addEventListener('click', handleCloseClick);
  page.appendChild(video);
  page.appendChild(closeButton);
  root.appendChild(page);
  closeButton.focus();
  video.play().catch(function handlePlayError(error) {
    console.error(error);
  });
}
