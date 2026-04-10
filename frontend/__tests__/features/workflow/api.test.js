import AsyncStorage from '@react-native-async-storage/async-storage';
import { registerUnauthorizedHandler } from '../../../src/shared/api/client';
import { workflowAPI } from '../../../src/features/workflow/api';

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
