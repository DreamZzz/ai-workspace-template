import React, { useEffect, useState } from 'react';
import {
  Alert,
  Image,
  Keyboard,
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
  TouchableWithoutFeedback,
  View,
} from 'react-native';
import { useHeaderHeight } from '@react-navigation/elements';
import { useAuth } from '../../../app/providers/AuthContext';
import { authAPI } from '../api';
import { API_BASE_URL } from '../../../app/config/api';
import runtimeConfig from '../../../app/config/runtime';
import { maybeShowDemoServiceSetupAlert } from '../../../shared/utils/demoServiceSetup';
import { getRequestErrorMessage, getResponseErrorMessage } from '../../../shared/utils/apiError';

const LOGIN_MODES = {
  password: 'password',
  sms: 'sms',
};

const LoginScreen = ({ navigation }) => {
  const [loginMode, setLoginMode] = useState(LOGIN_MODES.password);
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');
  const [phone, setPhone] = useState('');
  const [smsCode, setSmsCode] = useState('');
  const [captcha, setCaptcha] = useState(null);
  const [captchaCode, setCaptchaCode] = useState('');
  const [loading, setLoading] = useState(false);
  const [sendingCode, setSendingCode] = useState(false);
  const [countdown, setCountdown] = useState(0);
  const { login } = useAuth();
  const headerHeight = useHeaderHeight();
  const demoTestLoginEnabled = runtimeConfig.demoTestLoginEnabled !== false;

  useEffect(() => {
    if (countdown <= 0) {
      return undefined;
    }

    const timer = setInterval(() => {
      setCountdown((value) => (value > 0 ? value - 1 : 0));
    }, 1000);

    return () => clearInterval(timer);
  }, [countdown]);

  const fetchCaptcha = async () => {
    try {
      const response = await authAPI.requestCaptcha();
      setCaptcha(response.data);
      setCaptchaCode('');
    } catch (error) {
      Alert.alert('错误', '获取图形验证码失败，请稍后再试');
    }
  };

  const persistAuth = async (payload) => {
    const { token, id, username, displayName, email, phone: userPhone, avatarUrl } = payload;
    await login(
      {
        id,
        username,
        displayName,
        email,
        phone: userPhone,
        avatarUrl,
      },
      token
    );
  };

  const handlePasswordLogin = async () => {
    if (!identifier.trim() || !password.trim()) {
      Alert.alert('错误', '请填写账号和密码');
      return;
    }

    if (captcha && !captchaCode.trim()) {
      Alert.alert('错误', '请输入图形验证码');
      return;
    }

    setLoading(true);
    try {
      const response = await authAPI.login(
        identifier.trim(),
        password,
        captcha?.captchaId,
        captchaCode.trim()
      );
      setCaptcha(null);
      setCaptchaCode('');
      await persistAuth(response.data);
    } catch (error) {
      const responseData = error.response?.data;

      if (!error.response) {
        Alert.alert(
          '登录失败',
          getRequestErrorMessage(error, '登录失败', {
            apiBaseUrl: API_BASE_URL,
            includeRequestUrl: true,
            includeErrorCode: true,
            networkFallbackMessage: '无法连接到后端服务',
          })
        );
        return;
      }

      if (responseData?.captchaRequired) {
        await fetchCaptcha();
      }

      if (error.response.status === 401) {
        Alert.alert('登录失败', getResponseErrorMessage(error, '用户名、邮箱或密码错误'));
        return;
      }

      Alert.alert('登录失败', getResponseErrorMessage(error, '服务器异常，请稍后重试'));
    } finally {
      setLoading(false);
    }
  };

  const handleSendSmsCode = async () => {
    if (!phone.trim()) {
      Alert.alert('错误', '请输入手机号');
      return;
    }

    setSendingCode(true);
    try {
      const response = await authAPI.sendLoginSmsCode(phone.trim());
      const handled = maybeShowDemoServiceSetupAlert(response.data, {
        fallbackService: 'sms',
      });
      if (!handled) {
        Alert.alert('验证码已发送', response.data?.message || '请查收短信验证码');
      }
      setCountdown(60);
    } catch (error) {
      if (maybeShowDemoServiceSetupAlert(error?.response?.data, { fallbackService: 'sms' })) {
        return;
      }
      Alert.alert('发送失败', getRequestErrorMessage(error, '验证码发送失败'));
    } finally {
      setSendingCode(false);
    }
  };

  const handleSmsLogin = async () => {
    if (!phone.trim() || !smsCode.trim()) {
      Alert.alert('错误', '请填写手机号和验证码');
      return;
    }

    setLoading(true);
    try {
      const response = await authAPI.loginWithSms(phone.trim(), smsCode.trim());
      await persistAuth(response.data);
    } catch (error) {
      Alert.alert('登录失败', getRequestErrorMessage(error, '服务器异常，请稍后重试'));
    } finally {
      setLoading(false);
    }
  };

  const handleLogin = () => {
    if (loginMode === LOGIN_MODES.password) {
      return handlePasswordLogin();
    }
    return handleSmsLogin();
  };

  const handleDemoLogin = async () => {
    setLoading(true);
    try {
      const response = await authAPI.demoLogin();
      await persistAuth(response.data);
    } catch (error) {
      Alert.alert('测试模式登录失败', getResponseErrorMessage(error, '测试模式暂不可用，请稍后重试'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <KeyboardAvoidingView
      style={styles.container}
      behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
      keyboardVerticalOffset={Platform.OS === 'ios' ? headerHeight : 0}
    >
      <TouchableWithoutFeedback onPress={Keyboard.dismiss} accessible={false}>
        <ScrollView
          style={styles.container}
          contentContainerStyle={styles.scrollContent}
          keyboardShouldPersistTaps="handled"
          keyboardDismissMode="interactive"
          contentInsetAdjustmentBehavior="always"
          showsVerticalScrollIndicator={false}
        >
          <View style={styles.formContainer}>
            <Text style={styles.title}>AI 工作台</Text>
            <Text style={styles.subtitle}>登录后即可体验会话、工作流、知识库与产物链路</Text>
            <Text style={styles.demoHint}>这是一个用于演示的产品，默认能力会优先走 Mock / Demo 模式。</Text>

            <View style={styles.modeSwitcher}>
              <TouchableOpacity
                style={[styles.modeButton, loginMode === LOGIN_MODES.password && styles.modeButtonActive]}
                onPress={() => setLoginMode(LOGIN_MODES.password)}
              >
                <Text style={[styles.modeButtonText, loginMode === LOGIN_MODES.password && styles.modeButtonTextActive]}>
                  密码登录
                </Text>
              </TouchableOpacity>
              <TouchableOpacity
                style={[styles.modeButton, loginMode === LOGIN_MODES.sms && styles.modeButtonActive]}
                onPress={() => setLoginMode(LOGIN_MODES.sms)}
              >
                <Text style={[styles.modeButtonText, loginMode === LOGIN_MODES.sms && styles.modeButtonTextActive]}>
                  手机验证码
                </Text>
              </TouchableOpacity>
            </View>

            {loginMode === LOGIN_MODES.password ? (
              <>
                <View style={styles.inputContainer}>
                  <Text style={styles.label}>用户名或邮箱</Text>
                  <TextInput
                    style={styles.input}
                    placeholder="请输入用户名或邮箱"
                    value={identifier}
                    onChangeText={setIdentifier}
                    autoCapitalize="none"
                  />
                </View>

                <View style={styles.inputContainer}>
                  <Text style={styles.label}>密码</Text>
                  <TextInput
                    style={styles.input}
                    placeholder="请输入密码"
                    value={password}
                    onChangeText={setPassword}
                    secureTextEntry
                  />
                </View>

                {captcha ? (
                  <View style={styles.inputContainer}>
                    <Text style={styles.label}>图形验证码</Text>
                    <View style={styles.captchaRow}>
                      <Image source={{ uri: captcha.imageBase64 }} style={styles.captchaImage} />
                      <TextInput
                        style={[styles.input, styles.captchaInput]}
                        placeholder="请输入图形验证码"
                        value={captchaCode}
                        onChangeText={setCaptchaCode}
                        autoCapitalize="none"
                      />
                    </View>
                  </View>
                ) : null}
              </>
            ) : (
              <>
                <View style={styles.inputContainer}>
                  <Text style={styles.label}>手机号</Text>
                  <TextInput
                    style={styles.input}
                    placeholder="请输入手机号"
                    value={phone}
                    onChangeText={setPhone}
                    keyboardType="phone-pad"
                  />
                </View>

                <View style={styles.inputContainer}>
                  <Text style={styles.label}>验证码</Text>
                  <View style={styles.codeRow}>
                    <TextInput
                      style={[styles.input, styles.codeInput]}
                      placeholder="请输入验证码"
                      value={smsCode}
                      onChangeText={setSmsCode}
                      keyboardType="number-pad"
                    />
                    <TouchableOpacity
                      style={[styles.codeButton, (sendingCode || countdown > 0) && styles.buttonDisabled]}
                      onPress={handleSendSmsCode}
                      disabled={sendingCode || countdown > 0}
                    >
                      <Text style={styles.codeButtonText}>
                        {countdown > 0 ? `${countdown}s` : sendingCode ? '发送中...' : '发送验证码'}
                      </Text>
                    </TouchableOpacity>
                  </View>
                </View>
              </>
            )}

            <TouchableOpacity
              style={[styles.primaryButton, loading && styles.buttonDisabled]}
              onPress={handleLogin}
              disabled={loading}
            >
              <Text style={styles.primaryButtonText}>{loading ? '登录中...' : '登录'}</Text>
            </TouchableOpacity>

            {demoTestLoginEnabled ? (
              <TouchableOpacity
                style={[styles.secondaryButton, loading && styles.buttonDisabled]}
                onPress={handleDemoLogin}
                disabled={loading}
              >
                <Text style={styles.secondaryButtonText}>测试模式免密登录</Text>
              </TouchableOpacity>
            ) : null}

            <View style={styles.footerLinks}>
              <TouchableOpacity onPress={() => navigation.navigate('Register')}>
                <Text style={styles.footerLink}>注册新账号</Text>
              </TouchableOpacity>
              <TouchableOpacity onPress={() => navigation.navigate('ForgotPassword')}>
                <Text style={styles.footerLink}>找回密码</Text>
              </TouchableOpacity>
            </View>
          </View>
        </ScrollView>
      </TouchableWithoutFeedback>
    </KeyboardAvoidingView>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F3F5F7',
  },
  scrollContent: {
    flexGrow: 1,
    justifyContent: 'center',
    paddingVertical: 24,
  },
  formContainer: {
    paddingHorizontal: 28,
    paddingVertical: 40,
  },
  title: {
    fontSize: 34,
    fontWeight: '700',
    color: '#16324F',
    marginBottom: 10,
    textAlign: 'center',
  },
  subtitle: {
    fontSize: 16,
    color: '#48607A',
    marginBottom: 12,
    textAlign: 'center',
    lineHeight: 24,
  },
  demoHint: {
    color: '#7A3E10',
    backgroundColor: '#FFF3E7',
    borderRadius: 14,
    paddingHorizontal: 14,
    paddingVertical: 12,
    lineHeight: 20,
    marginBottom: 26,
  },
  modeSwitcher: {
    flexDirection: 'row',
    backgroundColor: '#E4EAF0',
    borderRadius: 14,
    padding: 4,
    marginBottom: 24,
  },
  modeButton: {
    flex: 1,
    borderRadius: 10,
    paddingVertical: 11,
    alignItems: 'center',
  },
  modeButtonActive: {
    backgroundColor: '#FFFFFF',
  },
  modeButtonText: {
    color: '#5C6F82',
    fontWeight: '600',
  },
  modeButtonTextActive: {
    color: '#16324F',
  },
  inputContainer: {
    marginBottom: 18,
  },
  label: {
    fontSize: 14,
    color: '#425466',
    marginBottom: 8,
    fontWeight: '600',
  },
  input: {
    backgroundColor: '#FFFFFF',
    borderRadius: 14,
    paddingHorizontal: 16,
    paddingVertical: 13,
    fontSize: 16,
    color: '#1C2C3A',
    borderWidth: 1,
    borderColor: '#D8E1EA',
  },
  captchaRow: {
    flexDirection: 'row',
    alignItems: 'center',
  },
  captchaImage: {
    width: 116,
    height: 46,
    borderRadius: 10,
    marginRight: 12,
    backgroundColor: '#E9EEF2',
  },
  captchaInput: {
    flex: 1,
  },
  codeRow: {
    flexDirection: 'row',
    alignItems: 'center',
  },
  codeInput: {
    flex: 1,
    marginRight: 10,
  },
  codeButton: {
    backgroundColor: '#16324F',
    borderRadius: 12,
    paddingHorizontal: 14,
    paddingVertical: 13,
  },
  codeButtonText: {
    color: '#FFFFFF',
    fontWeight: '600',
  },
  primaryButton: {
    backgroundColor: '#16324F',
    borderRadius: 14,
    paddingVertical: 15,
    alignItems: 'center',
    marginTop: 4,
  },
  primaryButtonText: {
    color: '#FFFFFF',
    fontSize: 16,
    fontWeight: '700',
  },
  secondaryButton: {
    backgroundColor: '#FFFFFF',
    borderRadius: 14,
    paddingVertical: 15,
    alignItems: 'center',
    marginTop: 12,
    borderWidth: 1,
    borderColor: '#D8E1EA',
  },
  secondaryButtonText: {
    color: '#16324F',
    fontSize: 15,
    fontWeight: '600',
  },
  buttonDisabled: {
    opacity: 0.6,
  },
  footerLinks: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    marginTop: 28,
  },
  footerLink: {
    color: '#49648C',
    fontWeight: '600',
  },
});

export default LoginScreen;
