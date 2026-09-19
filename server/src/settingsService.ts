import type { AppConfig } from './config.js';
import { listLanAddresses } from './config.js';
import { upsertEnvValues } from './loadEnv.js';

export type PublicSettings = {
  localUrl: string;
  tvUrls: string[];
  tvUpdateUrl: string;
  settingsUrl: string;
  mediaRoot: string;
  port: number;
  weatherCity: string;
  hasDebridToken: boolean;
  debridTokenHint: string;
  debridTokenPage: string;
};

export type SettingsUpdate = {
  debridToken?: string;
  weatherCity?: string;
};

function maskToken(token: string): string {
  if (!token) {
    return '';
  }

  if (token.length < 8) {
    return 'saved';
  }

  return `ending ${token.slice(-4)}`;
}

export function readPublicSettings(config: AppConfig): PublicSettings {
  const tvUrls = listLanAddresses().map(function toTvUrl(address) {
    return `http://${address}:${config.port}`;
  });
  const localUrl = `http://127.0.0.1:${config.port}`;
  const tvUpdateUrl = tvUrls[0] || localUrl;

  return {
    localUrl,
    tvUrls,
    tvUpdateUrl,
    settingsUrl: `${localUrl}/#settings`,
    mediaRoot: config.mediaRoot,
    port: config.port,
    weatherCity: config.weatherCity,
    hasDebridToken: Boolean(config.debridToken),
    debridTokenHint: maskToken(config.debridToken),
    debridTokenPage: 'https://real-debrid.com/apitoken',
  };
}

export function applySettings(config: AppConfig, update: SettingsUpdate): PublicSettings {
  if (typeof update.weatherCity === 'string') {
    config.weatherCity = update.weatherCity.trim();
  }

  if (typeof update.debridToken === 'string' && update.debridToken.trim()) {
    config.debridToken = update.debridToken.trim();
  }

  upsertEnvValues({
    REAL_DEBRID_TOKEN: config.debridToken,
    WEATHER_CITY: config.weatherCity,
    PORT: String(config.port),
    HOST: config.host,
    MEDIA_ROOT: config.mediaRoot,
  });

  process.env.REAL_DEBRID_TOKEN = config.debridToken;
  process.env.WEATHER_CITY = config.weatherCity;

  return readPublicSettings(config);
}
