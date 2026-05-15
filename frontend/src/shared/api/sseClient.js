import AsyncStorage from '@react-native-async-storage/async-storage';
import { API_BASE_URL } from '../../app/config/api';
import { generateRequestId, handleUnauthorized } from './client';

const parseSseLines = (chunk, cursor) => {
  const events = [];
  let eventName = null;
  const dataLines = [];

  let position = cursor;
  while (position < chunk.length) {
    const newlineIndex = chunk.indexOf('\n', position);
    if (newlineIndex === -1) {
      break;
    }
    const rawLine = chunk.slice(position, newlineIndex).replace(/\r$/, '');
    position = newlineIndex + 1;

    if (rawLine === '') {
      if (dataLines.length > 0 || eventName) {
        events.push({
          event: eventName || 'message',
          data: dataLines.join('\n'),
        });
      }
      eventName = null;
      dataLines.length = 0;
      continue;
    }

    if (rawLine.startsWith(':')) {
      continue;
    }

    if (rawLine.startsWith('event:')) {
      eventName = rawLine.slice(6).trim();
    } else if (rawLine.startsWith('data:')) {
      dataLines.push(rawLine.slice(5).trim());
    }
  }

  return { events, nextCursor: position };
};

const safeJsonParse = (text) => {
  if (!text) {
    return null;
  }
  try {
    return JSON.parse(text);
  } catch (err) {
    return text;
  }
};

export const streamServerEvents = ({
  path,
  method = 'GET',
  body = null,
  onEvent,
  onError,
  onComplete,
  signal,
}) => {
  if (!path) {
    throw new Error('streamServerEvents: path is required');
  }
  if (typeof onEvent !== 'function') {
    throw new Error('streamServerEvents: onEvent callback is required');
  }

  const url = path.startsWith('http') ? path : `${API_BASE_URL}${path}`;
  const xhr = new XMLHttpRequest();
  let cursor = 0;
  let aborted = false;

  const cleanup = () => {
    if (signal && typeof signal.removeEventListener === 'function') {
      signal.removeEventListener('abort', abort);
    }
  };

  const abort = () => {
    if (aborted) {
      return;
    }
    aborted = true;
    try {
      xhr.abort();
    } catch (err) {
      // ignore
    }
    cleanup();
  };

  if (signal) {
    if (signal.aborted) {
      cleanup();
      return { abort };
    }
    if (typeof signal.addEventListener === 'function') {
      signal.addEventListener('abort', abort);
    }
  }

  xhr.open(method, url, true);
  xhr.setRequestHeader('Accept', 'text/event-stream');
  xhr.setRequestHeader('Cache-Control', 'no-cache');
  if (body) {
    xhr.setRequestHeader('Content-Type', 'application/json');
  }
  xhr.setRequestHeader('X-Request-ID', generateRequestId());

  AsyncStorage.getItem('auth_token')
    .then((token) => {
      if (aborted) {
        return;
      }
      if (token) {
        xhr.setRequestHeader('Authorization', `Bearer ${token}`);
      }

      xhr.onprogress = () => {
        const text = xhr.responseText || '';
        const { events, nextCursor } = parseSseLines(text, cursor);
        cursor = nextCursor;
        events.forEach((evt) => {
          onEvent({ event: evt.event, data: safeJsonParse(evt.data) });
        });
      };

      xhr.onerror = () => {
        cleanup();
        if (typeof onError === 'function') {
          onError(new Error('SSE network error'));
        }
      };

      xhr.onload = () => {
        cleanup();
        if (xhr.status === 401 && !aborted) {
          handleUnauthorized().catch(() => {});
        }
        if (typeof onComplete === 'function') {
          onComplete({ status: xhr.status });
        }
      };

      xhr.ontimeout = () => {
        cleanup();
        if (typeof onError === 'function') {
          onError(new Error('SSE timed out'));
        }
      };

      xhr.send(body ? JSON.stringify(body) : null);
    })
    .catch((err) => {
      cleanup();
      if (typeof onError === 'function') {
        onError(err);
      }
    });

  return { abort };
};

export default streamServerEvents;
