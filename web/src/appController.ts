import { fetchHome, fetchSettings, saveSettings } from './apiClient';
import { focusFirstCard, moveFocus } from './focus';
import { renderHome } from './homeView';
import { renderPlayer } from './playerView';
import { renderSettings } from './settingsView';
import type { MediaItem } from './types';

function getRoot(): HTMLElement {
  const root = document.getElementById('app');

  if (!root) {
    throw new Error('Missing app root');
  }

  return root;
}

function setHash(value: string): void {
  window.location.hash = value;
}

async function showHome(): Promise<void> {
  const root = getRoot();
  const home = await fetchHome();

  function handlePlay(item: MediaItem): void {
    showPlayer(item);
  }

  function handleRefresh(): void {
    showHome().catch(function handleRefreshError(error) {
      console.error(error);
    });
  }

  function handleOpenServer(): void {
    setHash('settings');
  }

  renderHome(root, home, {
    onPlay: handlePlay,
    onRefresh: handleRefresh,
    onOpenServer: handleOpenServer,
  });
  focusFirstCard();
}

async function showSettings(notice: string): Promise<void> {
  const root = getRoot();
  const settings = await fetchSettings();

  function handleBack(): void {
    setHash('');
  }

  function handleSave(debridToken: string, weatherCity: string): void {
    saveSettings({
      debridToken,
      weatherCity,
    })
      .then(function afterSave() {
        return showSettings('Saved on this Mac. Press Refresh on home to load Debrid.');
      })
      .catch(function handleSaveError(error) {
        console.error(error);
      });
  }

  renderSettings(root, settings, {
    onBack: handleBack,
    onSave: handleSave,
  }, notice);
}

function showPlayer(item: MediaItem): void {
  const root = getRoot();

  function handleClose(): void {
    showHome().catch(function handleHomeReloadError(error) {
      console.error(error);
    });
  }

  renderPlayer(root, item, { onClose: handleClose });
}

function routeFromHash(): void {
  if (window.location.hash === '#settings') {
    showSettings('').catch(function handleSettingsError(error) {
      console.error(error);
    });
    return;
  }

  showHome().catch(function handleStartError(error) {
    const root = getRoot();
    root.textContent = error instanceof Error ? error.message : 'Unable to start';
  });
}

function handleKeydown(event: KeyboardEvent): void {
  if (event.key === 'ArrowRight') {
    event.preventDefault();
    moveFocus('right');
    return;
  }

  if (event.key === 'ArrowLeft') {
    event.preventDefault();
    moveFocus('left');
    return;
  }

  if (event.key === 'ArrowDown') {
    event.preventDefault();
    moveFocus('down');
    return;
  }

  if (event.key === 'ArrowUp') {
    event.preventDefault();
    moveFocus('up');
    return;
  }

  if (event.key === 'Escape' || event.key === 'Backspace') {
    const closeButton = document.querySelector<HTMLButtonElement>('.close-player');

    if (closeButton) {
      event.preventDefault();
      closeButton.click();
      return;
    }

    if (window.location.hash === '#settings') {
      event.preventDefault();
      setHash('');
    }
  }
}

export function startApp(): void {
  document.addEventListener('keydown', handleKeydown);
  window.addEventListener('hashchange', routeFromHash);
  routeFromHash();
}
