import fs from 'node:fs';
import type { FastifyReply, FastifyRequest } from 'fastify';

type ByteRange = {
  start: number;
  end: number;
};

function parseRange(rangeHeader: string | undefined, fileSize: number): ByteRange | null {
  if (!rangeHeader) {
    return null;
  }

  const match = /^bytes=(\d*)-(\d*)$/.exec(rangeHeader);

  if (!match) {
    return null;
  }

  const startText = match[1];
  const endText = match[2];

  if (startText === '' && endText === '') {
    return null;
  }

  if (startText === '') {
    const suffixLength = Number(endText);
    const start = Math.max(fileSize - suffixLength, 0);
    return { start, end: fileSize - 1 };
  }

  const start = Number(startText);
  const end = endText === '' ? fileSize - 1 : Number(endText);

  if (Number.isNaN(start) || Number.isNaN(end) || start > end || start >= fileSize) {
    return null;
  }

  return {
    start,
    end: Math.min(end, fileSize - 1),
  };
}

function contentTypeForPath(filePath: string): string {
  if (filePath.endsWith('.webm')) {
    return 'video/webm';
  }

  if (filePath.endsWith('.mkv')) {
    return 'video/x-matroska';
  }

  return 'video/mp4';
}

export function sendFileStream(
  request: FastifyRequest,
  reply: FastifyReply,
  filePath: string
): void {
  const stat = fs.statSync(filePath);
  const fileSize = stat.size;
  const range = parseRange(request.headers.range, fileSize);
  const contentType = contentTypeForPath(filePath);

  reply.header('Accept-Ranges', 'bytes');
  reply.header('Content-Type', contentType);

  if (!range) {
    reply.header('Content-Length', fileSize);
    reply.code(200);
    reply.send(fs.createReadStream(filePath));
    return;
  }

  const chunkSize = range.end - range.start + 1;

  reply.header('Content-Range', `bytes ${range.start}-${range.end}/${fileSize}`);
  reply.header('Content-Length', chunkSize);
  reply.code(206);
  reply.send(
    fs.createReadStream(filePath, {
      start: range.start,
      end: range.end,
    })
  );
}
