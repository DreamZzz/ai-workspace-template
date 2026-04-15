import React from 'react';
import ReactTestRenderer from 'react-test-renderer';
import { Text } from 'react-native';
import RunDetailScreen from '../../src/features/workflow/screens/RunDetailScreen';
import useRunDetailModel from '../../src/features/workflow/hooks/useRunDetailModel';

jest.mock('../../src/features/workflow/hooks/useRunDetailModel');

describe('RunDetailScreen', () => {
  beforeEach(() => {
    useRunDetailModel.mockReturnValue({
      run: {
        id: 12,
        workflowType: 'async-artifact-generation',
        status: 'RUNNING',
        summary: '正在生成异步产物',
        executionMode: 'ASYNC_TASK',
        taskState: 'queued',
        phase: 'queued',
        requestId: 'run-12',
        events: [
          {
            id: 1,
            type: 'progress',
            status: 'RUNNING',
            taskState: 'polling',
            phase: 'polling',
            requestId: 'run-12',
            message: 'Waiting for async artifact provider',
            createdAt: '2026-04-03T10:01:00Z',
          },
        ],
        artifacts: [],
        startedAt: '2026-04-03T10:00:00Z',
      },
      loading: false,
      refreshing: false,
      streaming: true,
      acting: false,
      error: '',
      refresh: jest.fn(),
      retryRun: jest.fn(),
      cancelRun: jest.fn(),
    });
  });

  it('shows execution mode, task state, phase, and request id for async runs', async () => {
    let renderer;
    await ReactTestRenderer.act(async () => {
      renderer = ReactTestRenderer.create(
        <RunDetailScreen navigation={{ navigate: jest.fn() }} route={{ params: { runId: 12 } }} />
      );
    });

    const textValues = renderer.root.findAllByType(Text).map((node) => node.props.children);
    expect(textValues).toContain('异步任务');
    expect(textValues).toContain('排队中');
    expect(textValues).toContain('queued');
    expect(textValues).toContain('run-12');
    expect(textValues).toContain('轮询中');
  });
});
