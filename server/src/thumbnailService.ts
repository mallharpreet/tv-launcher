import { spawnSync } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';

function ffmpegExists(): boolean {
  const result = spawnSync('ffmpeg', ['-version'], { encoding: 'utf8' });
  return result.status === 0;
}

function escapeXml(value: string): string {
  return value
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

export function createPlaceholderSvg(title: string): string {
  const safeTitle = escapeXml(title);

  return `<svg xmlns="http://www.w3.org/2000/svg" width="480" height="270" viewBox="0 0 480 270">
  <rect width="480" height="270" fill="#1a1f2b"/>
  <rect x="16" y="16" width="448" height="238" rx="18" fill="#11141c" stroke="#f5c15c" stroke-width="3"/>
  <text x="240" y="145" text-anchor="middle" font-family="Georgia, serif" font-size="28" fill="#f3efe6">${safeTitle}</text>
</svg>`;
}

export function createThumbnailJpeg(filePath: string): Buffer | null {
  if (!ffmpegExists()) {
    return null;
  }

  const outputPath = path.join(os.tmpdir(), `tv-launcher-thumb-${process.pid}.jpg`);
  const result = spawnSync(
    'ffmpeg',
    ['-y', '-ss', '00:00:03', '-i', filePath, '-frames:v', '1', '-q:v', '4', outputPath],
    { encoding: 'utf8' }
  );

  if (result.status !== 0 || !fs.existsSync(outputPath)) {
    return null;
  }

  const image = fs.readFileSync(outputPath);
  fs.unlinkSync(outputPath);
  return image;
}
