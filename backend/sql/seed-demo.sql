INSERT INTO users (username, display_name, email, phone, password, bio, region)
VALUES
  ('demo_admin', 'Demo Admin', 'demo-admin@example.com', '13800000000', '$2y$10$kPWjg8rS0.C8pkvU4/H2G.K8rkV8HL5jPbelabJC143LgLDKnvnnG', 'Template seed user', 'Shanghai')
ON CONFLICT (username) DO NOTHING;

INSERT INTO workspaces (slug, name, description, personal, owner_id)
SELECT
  'demo-admin-workspace',
  'Demo Admin Workspace',
  'Seeded workspace for the v2 mobile workbench flow.',
  TRUE,
  users.id
FROM users
WHERE users.username = 'demo_admin'
ON CONFLICT (slug) DO NOTHING;

INSERT INTO knowledge_sources (workspace_id, user_id, title, source_type, ingest_status, raw_content, chunk_count)
SELECT
  workspaces.id,
  users.id,
  'QuickStart v2 Primer',
  'TEXT',
  'READY',
  'QuickStart Template v2 提供 workspace、session、workflow、artifact、knowledge 和 integration 六条主链路，默认适合 AI 助手与任务型产品原型。',
  1
FROM users
JOIN workspaces ON workspaces.owner_id = users.id AND workspaces.personal = TRUE
WHERE users.username = 'demo_admin'
  AND NOT EXISTS (
    SELECT 1
    FROM knowledge_sources
    WHERE title = 'QuickStart v2 Primer'
  );

INSERT INTO knowledge_chunks (source_id, chunk_index, content)
SELECT
  knowledge_sources.id,
  0,
  'QuickStart Template v2 提供 workspace、session、workflow、artifact、knowledge 和 integration 六条主链路，默认适合 AI 助手与任务型产品原型。'
FROM knowledge_sources
WHERE knowledge_sources.title = 'QuickStart v2 Primer'
  AND NOT EXISTS (
    SELECT 1
    FROM knowledge_chunks
    WHERE source_id = knowledge_sources.id
      AND chunk_index = 0
  );
