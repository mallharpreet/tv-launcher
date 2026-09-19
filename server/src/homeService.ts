import type { AppConfig } from './config.js';
import { listDebridItems } from './providers/debridProvider.js';
import { listLocalItems } from './providers/localProvider.js';
import type { HomeResponse, LibraryRow } from './types.js';
import { loadWeather } from './weatherService.js';

export async function buildHome(config: AppConfig): Promise<HomeResponse> {
  const localItems = listLocalItems(config.mediaRoot);
  const rows: LibraryRow[] = [
    {
      id: 'local',
      title: 'On this Mac',
      items: localItems,
    },
  ];

  if (config.debridToken) {
    try {
      const debridItems = await listDebridItems(config.debridToken);
      rows.push({
        id: 'debrid',
        title: 'Debrid',
        items: debridItems,
      });
    } catch (error) {
      console.error(error);
      rows.push({
        id: 'debrid',
        title: 'Debrid (unavailable)',
        items: [],
      });
    }
  }

  let weather = null;

  try {
    weather = await loadWeather(config.weatherCity);
  } catch (error) {
    console.error(error);
  }

  return {
    weather,
    rows,
  };
}
