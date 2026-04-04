import apiClient, { generateRequestId } from '../../shared/api/client';
import { API_BASE_URL } from '../../app/config/api';
import { normalizeArtifact } from '../artifact/api';

export const normalizeRunEvent = (payload = {}) => ({
  id: payload.id ?? null,
  type: payload.type || 'STATUS',
  step: payload.step || 'run',
  status: payload.status || null,
  message: payload.message || '',
  delta: payload.delta || '',
  output: payload.output ?? null,
  createdAt: payload.createdAt || null,
});

export const normalizeRun = (payload = {}) => ({
  id: payload.id ?? null,
  workspaceId: payload.workspaceId ?? null,
  sessionId: payload.sessionId ?? null,
  workflowType: payload.workflowType || payload.type || 'assistant-chat',
  status: payload.status || 'PENDING',
  input: payload.input ?? {},
  summary: payload.summary || '',
  error: payload.error || payload.errorMessage || '',
  startedAt: payload.startedAt || payload.createdAt || null,
  completedAt: payload.completedAt || null,
  artifacts: Array.isArray(payload.artifacts) ? payload.artifacts.map(normalizeArtifact) : [],
  events: Array.isArray(payload.events) ? payload.events.map(normalizeRunEvent) : [],
});

export const normalizeRunCollection = (payload = {}) => {
  const items = Array.isArray(payload)
    ? payload
    : Array.isArray(payload.items)
    ? payload.items
    : Array.isArray(payload.content)
      ? payload.content
      : Array.isArray(payload.runs)
        ? payload.runs
        : [];

  return {
    items: items.map(normalizeRun),
  };
};

const processSsePayload = (bufferState, incoming, handlers) => {
  const state = bufferState;
  state.buffer += incoming;
  const chunks = state.buffer.split('\n\n');
  state.buffer = chunks.pop() ?? '';

  for (const chunk of chunks) {
    const lines = chunk.split('\n').map((line) => line.trim()).filter(Boolean);
    let eventName = 'message';
    const dataLines = [];

    lines.forEach((line) => {
      if (line.startsWith('event:')) {
        eventName = line.slice(6).trim();
      } else if (line.startsWith('data:')) {
        dataLines.push(line.slice(5).trim());
      }
    });

    if (dataLines.length === 0) {
      continue;
    }

    const payloadText = dataLines.join('\n');
    try {
      const parsed = JSON.parse(payloadText);
      if (eventName === 'error') {
        handlers.onError?.(Object.assign(new Error(parsed.message || 'Stream error'), { response: { data: parsed } }));
      } else {
        handlers.onEvent?.(normalizeRunEvent(parsed));
      }
    } catch (error) {
      handlers.onError?.(error);
    }
  }
};

export const workflowAPI = {
  listRuns: (sessionId) => apiClient.get('/v1/runs', { params: sessionId ? { sessionId } : undefined }),
  createRun: (payload) => apiClient.post('/v1/runs', payload),
  getRun: (runId) => apiClient.get(`/v1/runs/${runId}`),
  applyAction: (runId, action) => apiClient.post(`/v1/runs/${runId}/actions`, { action }),
  streamRun: async (runId, { onEvent, onComplete, onError }) => {
    const token = await (async () => {
      try {
        const storage = require('@react-native-async-storage/async-storage').default;
        return await storage.getItem('auth_token');
      } catch {
        return null;
      }
    })();

    return new Promise((resolve) => {
      const xhr = new XMLHttpRequest();
      xhr.open('GET', `${API_BASE_URL}/v1/runs/${runId}/stream`);
      xhr.setRequestHeader('Accept', 'text/event-stream');
      xhr.setRequestHeader('X-Request-ID', generateRequestId());
      if (token) {
        xhr.setRequestHeader('Authorization', `Bearer ${token}`);
      }

      const state = { buffer: '', processedLength: 0, receivedData: false };
      let completed = false;

      xhr.onprogress = () => {
        state.receivedData = true;
        const delta = xhr.responseText.slice(state.processedLength);
        state.processedLength = xhr.responseText.length;
        processSsePayload(state, delta, { onEvent, onError });
      };

      xhr.onload = () => {
        completed = true;
        if (state.buffer.trim()) {
          processSsePayload(state, '\n\n', { onEvent, onError });
        }
        onComplete?.();
        resolve();
      };

      xhr.onerror = () => {
        if (completed) {
          resolve();
          return;
        }
        if (state.receivedData) {
          onComplete?.();
        } else {
          onError?.(new Error('Network error'));
        }
        resolve();
      };

      xhr.ontimeout = () => {
        onError?.(new Error('Run stream timed out'));
        resolve();
      };

      xhr.timeout = 120000;
      xhr.send();
    });
  },
};
