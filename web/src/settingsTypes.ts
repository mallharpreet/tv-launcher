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
