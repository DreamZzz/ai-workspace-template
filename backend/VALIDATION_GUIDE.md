# Backend Validation Guide

## 本地最小验证

```bash
cd backend
./start.sh local
```

另开终端：

```bash
./ops/scripts/smoke-api.sh
```

## provider 验证建议

- 存储：切 `APP_ARTIFACT_STORAGE_PROVIDER=oss` 后，验证 artifact 仍可列出和访问。
- 邮件：切 `APP_AUTH_PASSWORD_RESET_PROVIDER=mail` 后，验证找回密码验证码投递。
- 短信：切 `APP_AUTH_SMS_PROVIDER=aliyun` 后，验证短信登录验证码投递。
- AI：切 `APP_AI_TEXT_PROVIDER=openai-compatible` 后，验证 run 输出来自真实模型。
- Workflow：切 `APP_WORKFLOW_RUNTIME_MODE=queue` 后，验证 run 仍能异步推进到完成态。
- Knowledge：切 `APP_KNOWLEDGE_RETRIEVAL_PROVIDER=pgvector` 后，验证 query 结果仍返回引用。

## 回归接口

- `GET /api/v1/auth/captcha`
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/demo-login`
- `GET /api/v1/workspaces/me`
- `POST /api/v1/sessions`
- `POST /api/v1/runs`
- `GET /api/v1/runs/{runId}`
- `GET /api/v1/artifacts`
- `POST /api/v1/knowledge/query`
- `GET /api/v1/integrations`
