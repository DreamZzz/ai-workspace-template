import React from 'react';
import ReactTestRenderer from 'react-test-renderer';
import { Text, TouchableOpacity } from 'react-native';
import WorkspaceHomeScreen from '../../src/features/workspace/screens/WorkspaceHomeScreen';
import useWorkspaceHomeModel from '../../src/features/workspace/hooks/useWorkspaceHomeModel';

jest.mock('../../src/features/workspace/hooks/useWorkspaceHomeModel');

describe('WorkspaceHomeScreen', () => {
  beforeEach(() => {
    useWorkspaceHomeModel.mockReturnValue({
      workspace: {
        id: 1,
        name: 'Demo Workspace',
        description: 'Workspace description',
      },
      sessions: [
        {
          id: 11,
          title: '最近会话',
          lastEntryPreview: '这里显示最近一次交互摘要',
          messageCount: 3,
          lastActivityAt: '2026-04-03T10:00:00Z',
        },
      ],
      runs: [
        {
          id: 21,
          workflowType: 'assistant-chat',
          status: 'RUNNING',
          summary: '正在生成答案',
          startedAt: '2026-04-03T10:01:00Z',
        },
      ],
      integrations: [
        { capability: 'ai-text', configured: true },
        { capability: 'artifact-storage', configured: false },
      ],
      entitlement: {
        dailyQuota: 5,
        usedToday: 2,
        freeRemaining: 3,
        creditBalance: 1,
        allowed: true,
        blockingReason: '',
      },
      configuredIntegrationCount: 1,
      loading: false,
      refreshing: false,
      creating: false,
      error: '',
      refresh: jest.fn(),
      createSession: jest.fn(async () => ({ id: 31, title: '助手会话' })),
    });
  });

  it('shows the demo hint and navigates after tapping a quick action', async () => {
    const navigation = {
      navigate: jest.fn(),
    };

    let renderer;
    await ReactTestRenderer.act(async () => {
      renderer = ReactTestRenderer.create(<WorkspaceHomeScreen navigation={navigation} />);
    });

    const textValues = renderer.root.findAllByType(Text).map((node) => node.props.children);
    expect(textValues).toContain('这是一个用于演示的产品，默认能力会优先展示平台骨架与 provider 切换效果。');
    expect(textValues).toContain('最近运行');
    expect(textValues).toContain('运行中');
    expect(textValues).toContain('今日额度状态');
    expect(textValues).toContain('允许发起');

    const quickActionButton = renderer.root.findAllByType(TouchableOpacity).find((node) => {
      const children = Array.isArray(node.props.children) ? node.props.children : [node.props.children];
      return children.some((child) => child?.props?.children === '助手会话');
    });

    expect(quickActionButton).toBeTruthy();

    await ReactTestRenderer.act(async () => {
      quickActionButton.props.onPress();
    });

    expect(navigation.navigate).toHaveBeenCalledWith('SessionDetail', {
      sessionId: 31,
      preferredWorkflowType: 'assistant-chat',
    });
  });
});
