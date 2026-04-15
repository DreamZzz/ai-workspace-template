# Provider Matrix

| 能力 | 环境变量 | 默认值 | 备选值 | 说明 |
| --- | --- | --- | --- | --- |
| Artifact Storage | `APP_ARTIFACT_STORAGE_PROVIDER` | `local` | `oss` | 本地默认可跑，生产可切对象存储 |
| Password Reset | `APP_AUTH_PASSWORD_RESET_PROVIDER` | `log` | `mail` | 本地写日志，生产走 SMTP |
| SMS Auth | `APP_AUTH_SMS_PROVIDER` | `log` | `aliyun` | 本地写日志，生产走阿里云短信 |
| Workflow Runtime | `APP_WORKFLOW_RUNTIME_MODE` | `in-process` | `queue` | 首版默认进程内异步，后续可接消息队列 |
| Free Daily Quota | `APP_ENTITLEMENT_FREE_DAILY_QUOTA` | `10` | 非负整数 | 当前 workspace 免费日额度默认值 |
| Initial Credits | `APP_ENTITLEMENT_INITIAL_CREDIT_BALANCE` | `0` | 非负整数 | 当前 workspace 初始积分余额 |
| AI Text | `APP_AI_TEXT_PROVIDER` | `mock` | `openai-compatible` | 未接真实模型时走 mock |
| AI Image | `APP_AI_IMAGE_PROVIDER` | `disabled` | `openai-compatible` | 首版默认关闭 |
| Knowledge Retrieval | `APP_KNOWLEDGE_RETRIEVAL_PROVIDER` | `database` | `pgvector` | 默认数据库检索，可升级向量检索 |
| Vector Store | `APP_VECTOR_PROVIDER` | `pgvector` | `disabled` | 作为能力位暴露 |
| Analytics Sink | `APP_ANALYTICS_PROVIDER` | `log` | `noop`, `http` | 失败只写 warn，不阻断主链路 |
| Analytics Endpoint | `APP_ANALYTICS_HTTP_ENDPOINT` | 空 | 实际 HTTP sink | 仅 `http` provider 需要 |
| Admin Debug | `APP_ADMIN_DEBUG_ENABLED` | `false` | `true` | `local/dev` 可通过 bypass 开启 `/api/v1/admin/*` |
| Admin Secret | `APP_ADMIN_SECRET` | 空 | 自定义 secret | 非 bypass 环境访问 admin API 必需 |
| Redis | `SPRING_DATA_REDIS_HOST` | 空 | 实际主机 | 未配置时 integrations 显示 disabled |
| RabbitMQ | `SPRING_RABBITMQ_HOST` | 空 | 实际主机 | 未配置时 integrations 显示 disabled |
