type GeocodeResult = {
  name: string;
  latitude: number;
  longitude: number;
};

type WeatherSnapshot = {
  location: string;
  temperature: number;
  condition: string;
};

const WEATHER_LABELS: Record<number, string> = {
  0: 'Clear',
  1: 'Mostly clear',
  2: 'Partly cloudy',
  3: 'Overcast',
  45: 'Fog',
  48: 'Fog',
  51: 'Drizzle',
  61: 'Rain',
  63: 'Rain',
  65: 'Heavy rain',
  71: 'Snow',
  80: 'Showers',
  95: 'Thunder',
};

function labelForCode(code: number): string {
  if (WEATHER_LABELS[code]) {
    return WEATHER_LABELS[code];
  }

  return 'Outside';
}

async function geocodeCity(city: string): Promise<GeocodeResult | null> {
  const url = `https://geocoding-api.open-meteo.com/v1/search?name=${encodeURIComponent(city)}&count=1`;
  const response = await fetch(url);

  if (!response.ok) {
    return null;
  }

  const payload = (await response.json()) as { results?: GeocodeResult[] };

  if (!payload.results || payload.results.length === 0) {
    return null;
  }

  return payload.results[0];
}

async function locateFromIp(): Promise<GeocodeResult | null> {
  const response = await fetch('https://ipwho.is/');

  if (!response.ok) {
    return null;
  }

  const payload = (await response.json()) as {
    success?: boolean;
    city?: string;
    latitude?: number;
    longitude?: number;
  };

  if (!payload.success || !payload.latitude || !payload.longitude) {
    return null;
  }

  return {
    name: payload.city || 'Home',
    latitude: payload.latitude,
    longitude: payload.longitude,
  };
}

export async function loadWeather(city: string): Promise<WeatherSnapshot | null> {
  const place = city ? await geocodeCity(city) : await locateFromIp();

  if (!place) {
    return null;
  }

  const forecastUrl =
    `https://api.open-meteo.com/v1/forecast?latitude=${place.latitude}` +
    `&longitude=${place.longitude}&current=temperature_2m,weather_code`;
  const response = await fetch(forecastUrl);

  if (!response.ok) {
    return null;
  }

  const payload = (await response.json()) as {
    current?: { temperature_2m?: number; weather_code?: number };
  };

  if (!payload.current || typeof payload.current.temperature_2m !== 'number') {
    return null;
  }

  return {
    location: place.name,
    temperature: Math.round(payload.current.temperature_2m),
    condition: labelForCode(payload.current.weather_code || 0),
  };
}
