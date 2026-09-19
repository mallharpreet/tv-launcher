import type { PublicSettings } from './settingsTypes';

export type SettingsViewCallbacks = {
  onBack: () => void;
  onSave: (debridToken: string, weatherCity: string) => void;
};

function createLinkRow(label: string, url: string): HTMLElement {
  const row = document.createElement('div');
  row.className = 'setting-row';

  const caption = document.createElement('p');
  caption.className = 'setting-label';
  caption.textContent = label;

  const link = document.createElement('a');
  link.className = 'setting-link';
  link.href = url;
  link.textContent = url;

  row.appendChild(caption);
  row.appendChild(link);
  return row;
}

function createTextRow(label: string, value: string): HTMLElement {
  const row = document.createElement('div');
  row.className = 'setting-row';

  const caption = document.createElement('p');
  caption.className = 'setting-label';
  caption.textContent = label;

  const text = document.createElement('p');
  text.className = 'setting-value';
  text.textContent = value;

  row.appendChild(caption);
  row.appendChild(text);
  return row;
}

export function renderSettings(
  root: HTMLElement,
  settings: PublicSettings,
  callbacks: SettingsViewCallbacks,
  notice: string
): void {
  root.innerHTML = '';

  const page = document.createElement('section');
  page.className = 'library-page settings-page';

  const heading = document.createElement('h1');
  heading.textContent = 'Server';

  const intro = document.createElement('p');
  intro.textContent = 'Put this TV URL on the Android app. Tokens stay on this Mac, not in git.';

  page.appendChild(heading);
  page.appendChild(intro);
  page.appendChild(createLinkRow('TV / update URL', settings.tvUpdateUrl));
  page.appendChild(createLinkRow('This Mac', settings.localUrl));
  page.appendChild(createLinkRow('This settings page', settings.settingsUrl));

  settings.tvUrls.forEach(function appendExtraTvUrl(url) {
    if (url !== settings.tvUpdateUrl) {
      page.appendChild(createLinkRow('Also on LAN', url));
    }
  });

  page.appendChild(createTextRow('Media folder', settings.mediaRoot));
  page.appendChild(createTextRow('Port', String(settings.port)));
  page.appendChild(
    createTextRow(
      'Real-Debrid token',
      settings.hasDebridToken ? `Saved (${settings.debridTokenHint})` : 'Not set'
    )
  );

  const tokenLinkRow = document.createElement('div');
  tokenLinkRow.className = 'setting-row';
  const tokenCaption = document.createElement('p');
  tokenCaption.className = 'setting-label';
  tokenCaption.textContent = 'Get a token';
  const tokenLink = document.createElement('a');
  tokenLink.className = 'setting-link';
  tokenLink.href = settings.debridTokenPage;
  tokenLink.textContent = settings.debridTokenPage;
  tokenLinkRow.appendChild(tokenCaption);
  tokenLinkRow.appendChild(tokenLink);
  page.appendChild(tokenLinkRow);

  const tokenLabel = document.createElement('label');
  tokenLabel.className = 'setting-label';
  tokenLabel.textContent = 'Paste Real-Debrid token';
  const tokenInput = document.createElement('input');
  tokenInput.className = 'setting-input';
  tokenInput.type = 'password';
  tokenInput.autocomplete = 'off';
  tokenInput.placeholder = settings.hasDebridToken ? 'Leave blank to keep the saved token' : 'Paste token';

  const cityLabel = document.createElement('label');
  cityLabel.className = 'setting-label';
  cityLabel.textContent = 'Weather city';
  const cityInput = document.createElement('input');
  cityInput.className = 'setting-input';
  cityInput.type = 'text';
  cityInput.value = settings.weatherCity;
  cityInput.placeholder = 'Toronto';

  const actions = document.createElement('div');
  actions.className = 'chrome-row';

  const back = document.createElement('button');
  back.className = 'chrome-button';
  back.type = 'button';
  back.textContent = 'Back';

  const save = document.createElement('button');
  save.className = 'chrome-button';
  save.type = 'button';
  save.textContent = 'Save';

  function handleBackClick(): void {
    callbacks.onBack();
  }

  function handleSaveClick(): void {
    callbacks.onSave(tokenInput.value, cityInput.value);
  }

  back.addEventListener('click', handleBackClick);
  save.addEventListener('click', handleSaveClick);
  actions.appendChild(back);
  actions.appendChild(save);

  if (notice) {
    const status = document.createElement('p');
    status.className = 'settings-notice';
    status.textContent = notice;
    page.appendChild(status);
  }

  page.appendChild(tokenLabel);
  page.appendChild(tokenInput);
  page.appendChild(cityLabel);
  page.appendChild(cityInput);
  page.appendChild(actions);
  root.appendChild(page);
  back.focus();
}
