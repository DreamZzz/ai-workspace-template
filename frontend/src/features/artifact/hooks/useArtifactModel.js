import { useEffect, useState } from 'react';
import { artifactAPI, normalizeArtifactCollection } from '../api';

export default function useArtifactModel() {
  const [artifacts, setArtifacts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState('');

  const load = async (mode = 'load') => {
    if (mode === 'refresh') {
      setRefreshing(true);
    } else {
      setLoading(true);
    }

    try {
      const response = await artifactAPI.listArtifacts();
      setArtifacts(normalizeArtifactCollection(response.data).items);
      setError('');
    } catch (loadError) {
      setError(loadError.response?.data?.message || '产物列表加载失败，请稍后重试。');
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  return {
    artifacts,
    loading,
    refreshing,
    error,
    refresh: () => load('refresh'),
  };
}
