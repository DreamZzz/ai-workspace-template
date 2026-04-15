import React from 'react';
import ReactTestRenderer from 'react-test-renderer';
import useSessionDetailModel from '../../../src/features/assistant/hooks/useSessionDetailModel';
import { sessionAPI } from '../../../src/features/assistant/api';
import { workflowAPI } from '../../../src/features/workflow/api';
import { useAnalytics, EVENTS } from '../../../src/shared/analytics';

jest.mock('@react-navigation/native', () => ({
  useIsFocused: () => true,
}));

jest.mock('../../../src/features/assistant/api', () => ({
  sessionAPI: {
    getSession: jest.fn(),
  },
  normalizeSession: jest.fn((payload) => payload),
}));

jest.mock('../../../src/features/workflow/api', () => ({
  workflowAPI: {
    listRuns: jest.fn(),
    analyzeIntent: jest.fn(),
    createRun: jest.fn(),
  },
  normalizeRunCollection: jest.fn((payload) => ({ items: payload.items || payload })),
  normalizeRun: jest.fn((payload) => payload),
  normalizeIntentAnalysis: jest.fn((payload) => payload),
  extractWorkflowBlock: jest.fn((error) => error.__workflowBlock || { isQuotaBlocked: false }),
}));

jest.mock('../../../src/shared/analytics', () => ({
  EVENTS: {
    INTENT_CLARIFY: 'intent_clarify',
    INTENT_PROCEED: 'intent_proceed',
    RUN_QUOTA_BLOCKED: 'run_quota_blocked',
    RUN_CREATE: 'run_create',
    RUN_QUEUED: 'run_queued',
  },
  useAnalytics: jest.fn(),
}));

describe('useSessionDetailModel', () => {
  const track = jest.fn(async () => undefined);
  let latestModel = null;

  function Harness() {
    const model = useSessionDetailModel(9, 'assistant-chat');
    latestModel = model;
    return null;
  }

  beforeEach(async () => {
    latestModel = null;
    track.mockClear();
    useAnalytics.mockReturnValue({ track });
    sessionAPI.getSession.mockResolvedValue({
      data: {
        id: 9,
        title: 'Architecture Session',
        messages: [],
      },
    });
    workflowAPI.listRuns.mockResolvedValue({ data: [] });

    await ReactTestRenderer.act(async () => {
      ReactTestRenderer.create(<Harness />);
    });
  });

  it('returns a clarification result before creating a run when intent analysis requests confirmation', async () => {
    workflowAPI.analyzeIntent.mockResolvedValue({
      data: {
        decision: 'CLARIFY',
        suggestedWorkflowType: 'async-artifact-generation',
        clarificationQuestion: '系统建议先确认这是一次异步产物生成任务，是否继续？',
        requiresConfirmation: true,
        normalizedInput: { text: '生成一个异步视频说明' },
        requestId: 'intent-1',
      },
    });

    await ReactTestRenderer.act(async () => {
      latestModel.setDraft('生成一个异步视频说明');
    });

    let result;
    await ReactTestRenderer.act(async () => {
      result = await latestModel.sendMessage();
    });

    expect(result).toEqual(expect.objectContaining({
      type: 'clarify',
      analysis: expect.objectContaining({
        decision: 'CLARIFY',
        suggestedWorkflowType: 'async-artifact-generation',
      }),
    }));
    expect(workflowAPI.createRun).not.toHaveBeenCalled();
    expect(track).toHaveBeenCalledWith(EVENTS.INTENT_CLARIFY, expect.objectContaining({
      sessionId: 9,
      suggestedWorkflowType: 'async-artifact-generation',
      requestId: 'intent-1',
    }));
  });

  it('surfaces entitlement blocks as a typed error and emits quota analytics', async () => {
    workflowAPI.analyzeIntent.mockResolvedValue({
      data: {
        decision: 'PROCEED',
        suggestedWorkflowType: 'assistant-chat',
        normalizedInput: { text: '解释一下这套系统' },
        requestId: 'intent-2',
      },
    });
    workflowAPI.createRun.mockRejectedValue({
      __workflowBlock: {
        isQuotaBlocked: true,
        blockingReason: 'DAILY_QUOTA_EXCEEDED',
        requestId: 'run-2',
      },
    });

    await ReactTestRenderer.act(async () => {
      latestModel.setDraft('解释一下这套系统');
    });

    let thrown;
    await ReactTestRenderer.act(async () => {
      try {
        await latestModel.sendMessage();
      } catch (error) {
        thrown = error;
      }
    });

    expect(thrown).toEqual(expect.objectContaining({
      code: 'ENTITLEMENT_BLOCKED',
      isQuotaBlocked: true,
      message: '当前 workspace 额度已用尽，请稍后再试。',
      blockingReason: 'DAILY_QUOTA_EXCEEDED',
      requestId: 'run-2',
    }));
    expect(track).toHaveBeenCalledWith(EVENTS.RUN_QUOTA_BLOCKED, expect.objectContaining({
      sessionId: 9,
      blockingReason: 'DAILY_QUOTA_EXCEEDED',
      requestId: 'run-2',
    }));
  });
});
