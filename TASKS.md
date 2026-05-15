# TASKS

## Active

- 完成 `ai-workspace-template` 新仓初始化与迁移收口。

## Next

- 收敛 backend 测试包路径与 provider 相关测试。
- 补一次前端安装依赖后的 lint / jest 验证。
- 如需正式对外分发，再补品牌占位资源和 bundle identifier 批量重命名脚本。
- 创建 GitHub 新仓并补 CI / PR 模板 / 发布流程。

## Recently Done

- 从旧仓拆分出 v2 平台主线的新本地仓。
- 重组后端为 `contexts + platform + shared` 结构。
- 重组前端为 `app + features + shared` 的工作台壳结构。
- 新增根级 bootstrap / env-check / smoke 与迁移说明。
- 从 what-to-eat 抽取一轮平台能力到本仓（详见 [docs/](docs/)）：
  - 统一异常响应 `platform/web/GlobalExceptionHandler` + `RequestIdFilter` + `ApiErrorResponse`
  - AI Text Provider 接口 + Mock + OpenAI-Compatible 真实实现，并接入 `AssistantChatWorkflowTemplate`
  - Prompt 管理框架 `platform/prompt/` + `classpath:prompts/*.yaml`
  - SSE 流封装 `SseStreamWriter` + 前端 `sseClient.js` + nginx 配置示例
  - 幂等键 `IdempotencyKeyFilter` + `InMemoryIdempotentRequestStore`
  - Admin 可观测性新增 `triggerScenario` 维度
