import { useCallback, useEffect, useState } from 'react';
import { useIsFocused } from '@react-navigation/native';
import { EVENTS, useAnalytics } from '../../../shared/analytics';
import { normalizeSession, sessionAPI } from '../api';
import { normalizeRunCollection, normalizeRun, workflowAPI } from '../../workflow/api';

export default function useSessionDetailModel(sessionId, preferredWorkflowType = 'assistant-chat') {
  const analytics = useAnalytics();
  const isFocused = useIsFocused();
  const [session, setSession] = useState(null);
  const [runs, setRuns] = useState([]);
  const [workflowType, setWorkflowType] = useState(preferredWorkflowType);
  const [draft, setDraft] = useState('');
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    setWorkflowType(preferredWorkflowType || 'assistant-chat');
  }, [preferredWorkflowType]);

  const load = useCallback(async (mode = 'load') => {
    if (!sessionId) {
      return;
    }

    if (mode === 'refresh') {
      setRefreshing(true);
    } else {
      setLoading(true);
    }

    try {
      const [sessionResponse, runsResponse] = await Promise.all([
        sessionAPI.getSession(sessionId),
        workflowAPI.listRuns(sessionId),
      ]);

      setSession(normalizeSession(sessionResponse.data));
      setRuns(normalizeRunCollection(runsResponse.data).items);
      setError('');
    } catch (loadError) {
      setError(loadError.response?.data?.message || '会话加载失败，请稍后重试。');
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, [sessionId]);

  useEffect(() => {
    if (isFocused) {
      load();
    }
  }, [isFocused, load]);

  const sendMessage = async () => {
    if (!draft.trim()) {
      throw new Error('请输入一条消息后再发起 run。');
    }

    setSubmitting(true);
    try {
      const trimmedDraft = draft.trim();
      const response = await workflowAPI.createRun({
        sessionId,
        workflowType,
        input: {
          text: trimmedDraft,
        },
      });
      const run = normalizeRun(response.data);
      await analytics.track(EVENTS.RUN_CREATE, {
        runId: run?.id ?? null,
        sessionId,
        workflowType,
        inputLength: trimmedDraft.length,
      });
      setDraft('');
      await load('refresh');
      return run;
    } finally {
      setSubmitting(false);
    }
  };

  return {
    session,
    runs,
    workflowType,
    setWorkflowType,
    draft,
    setDraft,
    loading,
    refreshing,
    submitting,
    error,
    refresh: () => load('refresh'),
    sendMessage,
  };
}
