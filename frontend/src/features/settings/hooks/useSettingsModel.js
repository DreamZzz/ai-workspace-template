import { useEffect, useState } from 'react';
import { useAuth } from '../../../app/providers/AuthContext';
import runtimeConfig from '../../../app/config/runtime';
import { normalizeWorkspace, workspaceAPI } from '../../workspace/api';

export default function useSettingsModel() {
  const { user, logout } = useAuth();
  const [workspace, setWorkspace] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;

    const loadWorkspace = async () => {
      try {
        const response = await workspaceAPI.getDefaultWorkspace();
        if (!cancelled) {
          setWorkspace(normalizeWorkspace(response.data));
        }
      } catch {
        if (!cancelled) {
          setWorkspace(null);
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    };

    loadWorkspace();

    return () => {
      cancelled = true;
    };
  }, []);

  return {
    user,
    workspace,
    loading,
    environment: runtimeConfig.environment || 'local',
    demoModeEnabled: runtimeConfig.demoTestLoginEnabled !== false,
    logout,
  };
}
