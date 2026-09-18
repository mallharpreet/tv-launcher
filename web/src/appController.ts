import { fetchLibrary } from './apiClient';
import { focusFirstCard, moveFocus } from './focus';
import { renderLibrary } from './libraryView';
import { renderPlayer } from './playerView';
import type { MediaItem } from './types';

function getRoot(): HTMLElement {
  const root = document.getElementById('app');

  if (!root) {
    throw new Error('Missing app root');
  }

  return root;
}

async function showLibrary(): Promise<void> {
  const root = getRoot();
  const library = await fetchLibrary();

  function handlePlay(item: MediaItem): void {
    showPlayer(item);
  }

  renderLibrary(root, library.items, { onPlay: handlePlay });
  focusFirstCard();
}

function showPlayer(item: MediaItem): void {
  const root = getRoot();

  function handleClose(): void {
    showLibrary().catch(function handleLibraryReloadError(error) {
      console.error(error);
    });
  }

  renderPlayer(root, item, { onClose: handleClose });
}

function handleKeydown(event: KeyboardEvent): void {
  if (event.key === 'ArrowRight') {
    event.preventDefault();
    moveFocus('next');
    return;
  }

  if (event.key === 'ArrowLeft') {
    event.preventDefault();
    moveFocus('previous');
    return;
  }

  if (event.key === 'Escape' || event.key === 'Backspace') {
    const closeButton = document.querySelector<HTMLButtonElement>('.close-player');

    if (closeButton) {
      event.preventDefault();
      closeButton.click();
    }
  }
}

export function startApp(): void {
  document.addEventListener('keydown', handleKeydown);
  showLibrary().catch(function handleStartError(error) {
    const root = getRoot();
    root.textContent = error instanceof Error ? error.message : 'Unable to start';
  });
}
