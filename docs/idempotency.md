# 幂等键（Idempotency-Key）

为重试 / 网络重发等场景提供"相同 key 在 TTL 窗口内返回首次响应"的语义，避免重复扣额度、重复创建 run、重复发短信。

## 客户端协议

- 客户端在写请求（`POST` / `PUT` / `PATCH` / `DELETE`）中带 `X-Idempotency-Key` 头
- key 由客户端生成（建议 UUID v4 或业务相关哈希），生命周期 ≥ TTL
- 同一 key 重发：
  - 返回原响应的 status / body / 大部分 headers
  - 多附一个 `X-Idempotency-Replay: true` 响应头，提示这是缓存回放

## 服务端配置

| 属性 | 默认 | 说明 |
|---|---|---|
| `app.idempotency.enabled` | `true` | 关掉则 filter 不注册 |
| `app.idempotency.enabled-paths` | `/api/v1/runs,/api/v1/sessions,/api/v1/auth/` | 逗号分隔的路径前缀白名单 |
| `app.idempotency.default-ttl-seconds` | `300` | 默认缓存窗口 5 分钟 |
| `app.idempotency.in-memory.capacity` | `10000` | 内存实现的最大条目数（超过淘汰最旧） |

## 默认覆盖

只有同时满足以下条件才走幂等逻辑：

1. 方法是 `POST` / `PUT` / `PATCH` / `DELETE`
2. 请求路径以 `app.idempotency.enabled-paths` 之一开头
3. 请求带 `X-Idempotency-Key` 头

例如 `GET /api/v1/runs/{id}/stream`（SSE）即使带 key 也不会被拦截。

## 实现

- 接口 `IdempotentRequestStore`：`lookup(key)` / `store(key, response, ttl)`
- 默认实现 `InMemoryIdempotentRequestStore`：`ConcurrentHashMap` + 后台 30s 一次的 TTL 清理
- Filter `IdempotencyKeyFilter` 用 `ContentCachingResponseWrapper` 捕获响应体
- 失败响应也会被缓存（这是 idempotency-key 的标准语义，避免"重试 → 错误 → 又重试 → 真扣额度"的反例）

## 切到 Redis

替换 `IdempotentRequestStore` 的 Spring `@Bean` 即可（在 `IdempotencyConfig` 上的 `@ConditionalOnMissingBean` 给了让点）。建议序列化为 protobuf / Jackson 字节，TTL 走 Redis 原生过期。

与 [tech-debt.md](tech-debt.md) 中的 T-006 同源：本地无 Redis 时用 ConcurrentHashMap，生产环境用 Redis。

## 不在范围内

- 不做请求体哈希校验（同 key 不同 body 会被视为重放，业务方需保证 key 与 body 的一对一关系）
- 不做分布式锁；如果两个并发请求同 key 同时到达，结果取决于谁先 `store`
- 不在 SSE 流式端点上启用
