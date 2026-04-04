import { useEffect, useState } from 'react';
import { normalizeWorkspace, workspaceAPI } from '../api';
import { normalizeSessionCollection, sessionAPI } from '../../assistant/api';
import { normalizeRunCollection, workflowAPI } from '../../workflow/api';
import { normalizeIntegrationCollection, integrationAPI } from '../../integrations/api';

export default function useWorkspaceHomeModel() {
  const [workspace, setWorkspace] = useState(null);
  const [sessions, setSessions] = useState([]);
  const [runs, setRuns] = useState([]);
  const [integrations, setIntegrations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [creating, setCreating] = useState(false);
  const [error, setError] = useState('');

  const load = async (mode = 'load') => {
    if (mode === 'refresh') {
      setRefreshing(true);
    } else {
      setLoading(true);
    }

    try {
      const [workspaceResponse, sessionsResponse, runsResponse, integrationsResponse] = await Promise.all([
        workspaceAPI.getDefaultWorkspace(),
        sessionAPI.listSessions(),
        workflowAPI.listRuns(),
        integrationAPI.listIntegrations(),
      ]);

      setWorkspace(normalizeWorkspace(workspaceResponse.data));
      setSessions(normalizeSessionCollection(sessionsResponse.data).items);
      setRuns(normalizeRunCollection(runsResponse.data).items.slice(0, 6));
      setIntegrations(normalizeIntegrationCollection(integrationsResponse.data));
      setError('');
    } catch (loadError) {
      setError(loadError.response?.data?.message || '工作台数据加载失败，请稍后重试。');
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const createSession = async ({ title, initialMessage } = {}) => {
    setCreating(true);
    try {
      const response = await sessionAPI.createSession({ title, initialMessage });
      const nextSession = normalizeSessionCollection({ items: [response.data] }).items[0];
      setSessions((current) => [nextSession, ...current]);
      return nextSession;
    } finally {
      setCreating(false);
    }
  };

  const configuredIntegrationCount = integrations.filter((item) => item.configured).length;

  return {
    workspace,
    sessions,
    runs,
    integrations,
    configuredIntegrationCount,
    loading,
    refreshing,
    creating,
    error,
    refresh: () => load('refresh'),
    createSession,
  };
}
