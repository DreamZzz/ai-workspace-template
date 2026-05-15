# 错误响应契约

所有未被 controller 显式处理的异常由 `platform/web/GlobalExceptionHandler` 拦截，统一返回 `ApiErrorResponse` 形状。

## 响应形状

```json
{
  "code": "VALIDATION_FAILED",
  "message": "请求参数校验失败",
  "requestId": "req-9d3f4e7c-...",
  "fields": [
    { "field": "email", "message": "must be a well-formed email address" }
  ],
  "details": {}
}
```

- `code`：平台级错误码，见下表
- `message`：人类可读的错误描述
- `requestId`：本次请求的关联 ID（同时回写到响应头 `X-Request-ID`）
- `fields`（可选）：参数校验失败时的字段级别错误
- `details`（可选）：业务上下文，比如 `ENTITLEMENT_BLOCKED` 会带上 `blockingReason` 和 `status`

## 错误码

| Code | HTTP 状态 | 来源 |
|---|---|---|
| `VALIDATION_FAILED` | 400 | `@Valid` 失败 / `ConstraintViolationException` |
| `BAD_REQUEST` | 400 | `IllegalArgumentException` / `HttpMessageNotReadableException` / 参数类型错误 |
| `UNAUTHORIZED` | 401 | Spring Security `AuthenticationException` |
| `FORBIDDEN` | 403 | `AccessDeniedException` |
| `NOT_FOUND` | 404 | `NoHandlerFoundException` |
| `ENTITLEMENT_BLOCKED` | 402 | `EntitlementBlockedException`（额度耗尽） |
| `IDEMPOTENCY_CONFLICT` | 保留 | 用于幂等 key 冲突场景（暂未触发） |
| `INTERNAL_ERROR` | 500 | 未捕获 `Exception` 兜底 |

## requestId 来源

- 客户端可主动传入 `X-Request-ID` 请求头（前端 axios 拦截器默认会生成 `rn-<ts>-<rand>`）
- 后端 `RequestIdFilter` 收到请求时优先使用客户端值，缺失时生成 `req-<uuid>` 并回写到响应头
- 同一个 requestId 也会注入到 SLF4J MDC（key `requestId`），日志可串联

## 不会被拦截的场景

业务级 controller 自己显式 catch / 返回的响应，**不会**被 GlobalExceptionHandler 覆盖。例如：
- `AuthController` 中的 `AuthErrorResponse`（包含 `captchaRequired` / `remainingAttempts` 等业务字段）
- `WorkflowRunController.createRun` 中显式 catch `EntitlementBlockedException` 并返回 `RunBlockedResponseDTO`（业务级 quota 详细字段）

`GlobalExceptionHandler` 是**安全网**而非**强制路由**。业务有合理理由维持自有响应形状时，保留即可。

## 客户端处理建议

- 永远以 `code` 而非 `message` 做条件分支
- 把 `requestId` 写入客户端日志，便于客服反查
- 422/409 类业务错误目前由 controller 自定义形状，前端需要按 controller 文档处理
