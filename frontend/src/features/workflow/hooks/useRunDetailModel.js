import { useCallback, useEffect, useState } from 'react';
import { normalizeRun, normalizeRunEvent, workflowAPI } from '../api';

const TERMINAL_STATUSES = ['COMPLETED', 'FAILED', 'CANCELLED'];

const mergeRunEvent = (currentRun, event) => {
  const existingEvents = currentRun?.events || [];
  const dedupedEvents = existingEvents.some((item) => item.id === event.id)
    ? existingEvents
    : [...existingEvents, normalizeRunEvent(event)];

  const nextRun = {
    ...(currentRun || {}),
    events: dedupedEvents,
  };

  if (event.status) {
    nextRun.status = event.status;
  }

  if (event.output?.summary) {
    nextRun.summary = event.output.summary;
  }

  return nextRun;
};

export default function useRunDetailModel(runId) {
  const [run, setRun] = useState(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [streaming, setStreaming] = useState(false);
  const [acting, setActing] = useState(false);
  const [error, setError] = useState('');

  const load = useCallback(async (mode = 'load') => {
    if (mode === 'refresh') {
      setRefreshing(true);
    } else {
      setLoading(true);
    }

    try {
      const response = await workflowAPI.getRun(runId);
      setRun(normalizeRun(response.data));
      setError('');
    } catch (loadError) {
      setError(loadError.response?.data?.message || '运行详情加载失败，请稍后重试。');
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, [runId]);

  useEffect(() => {
    load();
  }, [load]);

  useEffect(() => {
    if (!run || TERMINAL_STATUSES.includes(run.status)) {
      return undefined;
    }

    let cancelled = false;
    setStreaming(true);

    workflowAPI.streamRun(runId, {
      onEvent: (event) => {
        if (cancelled) {
          return;
        }
        setRun((current) => mergeRunEvent(current, event));
      },
      onComplete: async () => {
        if (cancelled) {
          return;
        }
        setStreaming(false);
        await load('refresh');
      },
      onError: (streamError) => {
        if (cancelled) {
          return;
        }
        setStreaming(false);
        setError(streamError.message || '运行事件流读取失败。');
      },
    });

    return () => {
      cancelled = true;
      setStreaming(false);
    };
  }, [load, run, runId]);

  const applyAction = async (action) => {
    setActing(true);
    try {
      const response = await workflowAPI.applyAction(runId, action);
      setRun(normalizeRun(response.data));
      setError('');
    } finally {
      setActing(false);
    }
  };

  return {
    run,
    loading,
    refreshing,
    streaming,
    acting,
    error,
    refresh: () => load('refresh'),
    retryRun: () => applyAction('retry'),
    cancelRun: () => applyAction('cancel'),
  };
}
