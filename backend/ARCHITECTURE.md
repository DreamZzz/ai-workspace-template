# Backend Architecture

## Package Rules

- `com.quickstart.template.contexts`
  - Business contexts only.
  - Each context is organized as `api`, `application`, `domain`, `infrastructure`.
- `com.quickstart.template.platform`
  - Cross-cutting technical capabilities such as security, config, and external provider abstractions.
- `com.quickstart.template.shared`
  - Context-agnostic response models and shared helpers.

## Current Contexts

- `account`
  - Owns the `User` aggregate, authentication workflows, and profile management.
- `workspace`
  - Owns personal workspace creation and workspace metadata.
- `session`
  - Owns session containers, message entries, and recent activity state.
- `workflow`
  - Owns workflow runs, events, retry/cancel actions, template registry, and runtime orchestration.
- `artifact`
  - Owns artifact metadata, run outputs, storage provider selection, and artifact retrieval APIs.
- `knowledge`
  - Owns knowledge sources, ingest pipeline, retrieval provider selection, and query responses.
- `integration`
  - Owns capability/provider status views and setup guidance.
- `analytics`
  - Owns event ingest endpoints and event-to-provider mapping.
- `admin`
  - Owns backend-only debug/admin aggregation APIs that future Web tooling can build on.

## Dependency Direction

- `api` -> `application`
- `application` -> `domain` and `infrastructure`
- `domain` must not depend on `api`
- `platform` can be used by any context for technical concerns, but business rules stay inside `contexts/*`

## Notes

- `User` is no longer split across `identity` and `profile`. The aggregate now lives in `account`, and auth/profile entrypoints share the same domain model.
- Cross-context technical concerns stay in `platform`, but capability state exposed to clients belongs in `integration` and admin-facing aggregation belongs in `admin`.
- The default runtime mode is `persisted state + in-process async execution`; Redis/RabbitMQ remain optional extensions rather than required boot blockers.
- The current `workflow` runtime is intentionally split into four parts:
  - `WorkflowRunService`
    Owns API-facing application use cases such as create/list/get/action.
  - `WorkflowRunProcessor`
    Owns state transitions during execution, event emission, artifact creation, and assistant transcript append.
  - `WorkflowTemplateRegistry`
    Owns built-in template lookup and workflow type normalization. Unknown types currently fall back to `assistant-chat`.
  - `WorkflowRuntimeDispatcher`
    Owns async dispatch after commit. The default adapter is `InProcessWorkflowRuntimeDispatcher`.
- Built-in workflow templates are currently:
  - `assistant-chat`
  - `artifact-processing`
  - `knowledge-query`
- The current `artifact` context is intentionally split into:
  - `ArtifactService`
    Owns metadata persistence, owner-scoped retrieval, and content DTO assembly.
  - `ArtifactStorageRegistry`
    Owns `local/oss` provider selection and local fallback when a configured remote provider is unavailable.
  - `ArtifactStorageProvider`
    Owns provider-specific persistence and content retrieval semantics.
- The current `knowledge` context is intentionally split into:
  - `KnowledgeService`
    Owns API-facing use cases such as source list/create orchestration and query orchestration.
  - `KnowledgeIngestService`
    Owns source ingestion, chunk creation, and ingest status transitions.
  - `KnowledgeChunkingService`
    Owns chunking rules, including paragraph-first chunking with fixed-size fallback for long single blocks.
  - `KnowledgeRetrievalRegistry`
    Owns retrieval provider selection and fallback to `database` when the configured provider is unavailable.
  - `KnowledgeRetrievalProvider`
    Owns provider-specific retrieval behavior. The current built-in implementation is `database`.
- The current `integration` context is intentionally split into:
  - `IntegrationService`
    Owns API-facing DTO assembly for `/api/v1/integrations`.
  - `IntegrationStatusRegistry`
    Owns contributor ordering and capability status aggregation.
  - `IntegrationCapabilityContributor`
    Owns one capability's provider/configured/healthy/guidance rules. Each capability is now a dedicated contributor bean rather than a branch inside one service.
- The current `analytics` context is intentionally split into:
  - `AnalyticsEventController`
    Owns authenticated ingest endpoints for single-event and batch-event traffic.
  - `AnalyticsEventService`
    Owns request-to-domain-event mapping and “failure must not break main flow” semantics.
  - `AnalyticsSender`
    Owns provider-specific delivery. Built-in senders are `log`, `noop`, and `http`.
- The current `admin` context is intentionally split into:
  - `AdminDebugController`
    Owns backend-only `/api/v1/admin/*` contracts.
  - `AdminDebugService`
    Owns aggregation across runs, integrations, artifacts, and knowledge sources.
  - `AdminAccessService`
    Owns `APP_ADMIN_SECRET` validation and `local/dev` debug bypass rules.
- The current `session` context is intentionally split into:
  - `SessionService`
    Owns backward-compatible façade methods used by controllers and workflow orchestration.
  - `SessionCommandService`
    Owns session creation inside the caller's personal workspace.
  - `SessionQueryService`
    Owns owner-scoped list/detail queries and message counting.
  - `SessionEntryAppender`
    Owns user/assistant entry persistence plus session activity refresh.
  - `SessionTitlePolicy` and `SessionPreviewPolicy`
    Own generated title and last-entry preview rules, so session naming/preview logic no longer lives inline inside one service.
- The current `workspace` context is intentionally split into:
  - `WorkspaceService`
    Owns backward-compatible façade methods used by controllers and other contexts.
  - `WorkspaceProvisioningService`
    Owns personal workspace creation and concurrent create recovery.
  - `WorkspaceQueryService`
    Owns owner-scoped workspace lookup and DTO assembly entrypoints.
  - `WorkspaceSlugPolicy` and `WorkspaceNamingPolicy`
    Own personal workspace slug/name/description conventions.
