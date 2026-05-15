# Prompt 管理框架

模板侧把 prompt 定义抽到 `platform/prompt/`，不绑死任何业务上下文。`workflow`、`knowledge`、`artifact` 等都可复用。

## 组件

| 组件 | 职责 |
|---|---|
| `PromptTemplate` | 不可变模板：`id`、`systemTemplate`、`userTemplate`、`variants`、默认模型/温度/最大 token |
| `PromptComposer` | 变量插值（`{{var}}`） + variant 选择 → 返回 `RenderedPrompt` |
| `PromptVariantSelector` | 变体选择策略：`roundRobin()` / `hashBy(hintKey)` / `fixed(index)` |
| `PromptRegistry` | 启动时从 `classpath:prompts/*.yaml` 加载，提供 `find(id)` / `getOrThrow(id)` / runtime `register(...)` |
| `YamlPromptLoader` | 解析 YAML 文件 → `PromptTemplate` |

## YAML 格式

`backend/src/main/resources/prompts/assistant-chat.yaml`:

```yaml
id: assistant-chat
description: Short, neutral assistant reply to free-form user input.
system: |
  You are a helpful assistant inside a scaffold template.
  Reply briefly (one to two sentences), in the same language as the user's message.
user: "{{userInput}}"
temperature: 0.7
maxTokens: 256
```

带 variants（多样性角度）：

```yaml
id: artifact-generation
system: ...
variants:
  - "Draft a brief artifact for: {{userInput}}"
  - "Write a concise output for: {{userInput}}"
  - "Produce a short response to: {{userInput}}"
```

## 使用范式

```java
PromptTemplate template = promptRegistry.getOrThrow("assistant-chat");
RenderedPrompt rendered = promptComposer.render(template, Map.of("userInput", userText));

TextGenerationRequest request = TextGenerationRequest.builder()
        .systemPrompt(rendered.getSystemPrompt())
        .userPrompt(rendered.getUserPrompt())
        .temperature(rendered.getDefaultTemperature())
        .maxTokens(rendered.getDefaultMaxTokens())
        .build();
textGenerationProvider.generate(request);
```

## 何时新建 prompt 文件

- 新增 workflow template / 新业务能力需要 LLM 时 → 起一个独立 YAML
- prompt 改动是配置变更，不该混入 Java 代码 PR
- 同一能力的多种话术 → 用 `variants`，让 `roundRobin` 或 `hashBy(userId)` 分流

## 配置

| 属性 | 默认 | 说明 |
|---|---|---|
| `app.prompts.path` | `classpath:prompts/*.yaml` | 加载路径（支持 `file:/etc/...` 等远端挂载） |

## 排除项

- 不强制把所有 controller 直接调用 prompt，业务可以自己决定是否需要 prompt 化
- 不内置 prompt 版本管理（A/B、灰度），如有需要走外部配置中心
