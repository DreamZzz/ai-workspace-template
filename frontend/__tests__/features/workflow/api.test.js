import AsyncStorage from '@react-native-async-storage/async-storage';
import { registerUnauthorizedHandler } from '../../../src/shared/api/client';
import {
  extractWorkflowBlock,
  getExecutionModeLabel,
  getRunReadableStatus,
  normalizeIntentAnalysis,
  normalizeRun,
  workflowAPI,
} from '../../../src/features/workflow/api';

class UnauthorizedStreamXHR {
  constructor() {
    this.headers = {};
    this.status = 0;
    this.timeout = 0;
    this.responseText = '';
  }

  open(method, url) {
    this.method = method;
    this.url = url;
  }

  setRequestHeader(key, value) {
    this.headers[key] = value;
  }

  send() {
    this.status = 401;
    if (typeof this.onload === 'function') {
      this.onload();
    }
  }
}

describe('workflowAPI.streamRun', () => {
  const OriginalXHR = global.XMLHttpRequest;

  beforeEach(async () => {
    global.XMLHttpRequest = UnauthorizedStreamXHR;
    registerUnauthorizedHandler(null);
    await AsyncStorage.clear();
  });

  afterAll(() => {
    global.XMLHttpRequest = OriginalXHR;
  });

  it('clears auth and surfaces a friendly error when the stream returns 401', async () => {
    await AsyncStorage.setItem('auth_token', 'expired-stream-token');
    await AsyncStorage.setItem('user', JSON.stringify({ id: 9 }));
    const unauthorizedHandler = jest.fn(async () => undefined);
    const onError = jest.fn();
    registerUnauthorizedHandler(unauthorizedHandler);

    await workflowAPI.streamRun(123, {
      onEvent: jest.fn(),
      onComplete: jest.fn(),
      onError,
    });

    expect(unauthorizedHandler).toHaveBeenCalledTimes(1);
    expect(await AsyncStorage.getItem('auth_token')).toBeNull();
    expect(await AsyncStorage.getItem('user')).toBeNull();
    expect(onError).toHaveBeenCalledWith(expect.objectContaining({ message: '登录已过期，请重新登录。' }));
  });
});

describe('workflow API normalization helpers', () => {
  it('normalizes intent payloads from backend contracts', () => {
    expect(normalizeIntentAnalysis({
      decision: 'clarify',
      suggestedWorkflowType: 'async-artifact-generation',
      normalizedInput: { text: '生成一个异步视频说明' },
      clarificationQuestion: '请确认这会触发异步任务',
      requiresConfirmation: true,
      requestId: 'intent-1',
    })).toEqual(expect.objectContaining({
      decision: 'CLARIFY',
      suggestedWorkflowType: 'async-artifact-generation',
      requiresConfirmation: true,
      requestId: 'intent-1',
    }));
  });

  it('normalizes run task metadata and readable labels', () => {
    const run = normalizeRun({
      id: 21,
      workflowType: 'async-artifact-generation',
      status: 'RUNNING',
      executionMode: 'ASYNC_TASK',
      taskState: 'queued',
      phase: 'queued',
      requestId: 'run-21',
    });

    expect(run.executionMode).toBe('ASYNC_TASK');
    expect(run.taskState).toBe('queued');
    expect(run.phase).toBe('queued');
    expect(run.requestId).toBe('run-21');
    expect(getRunReadableStatus(run)).toBe('排队中');
    expect(getExecutionModeLabel(run.executionMode)).toBe('异步任务');
  });

  it('maps cancelled task state to a readable label', () => {
    const run = normalizeRun({
      id: 22,
      workflowType: 'assistant-chat',
      status: 'CANCELLED',
      taskState: 'CANCELLED',
    });

    expect(getRunReadableStatus(run)).toBe('已取消');
  });

  it('only treats explicit quota responses as entitlement blocks', () => {
    expect(extractWorkflowBlock({
      response: {
        status: 500,
        data: {
          message: 'Session not found',
        },
      },
    })).toEqual(expect.objectContaining({
      isQuotaBlocked: false,
      message: 'Session not found',
    }));

    expect(extractWorkflowBlock({
      response: {
        status: 402,
        data: {
          message: '当前 workspace 额度已用尽，请稍后再试。',
          blockingReason: 'DAILY_QUOTA_EXCEEDED',
          allowed: false,
        },
      },
    })).toEqual(expect.objectContaining({
      isQuotaBlocked: true,
      blockingReason: 'DAILY_QUOTA_EXCEEDED',
    }));
  });
});
