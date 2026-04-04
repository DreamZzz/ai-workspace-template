#!/usr/bin/env bash

set -euo pipefail

BASE_URL="${1:-http://127.0.0.1:8080}"
BASE_URL="${BASE_URL%/}"

json_string_field() {
  local json="$1"
  local field="$2"
  printf '%s' "$json" | node -e '
const field = process.argv[1];
let input = "";
process.stdin.on("data", (chunk) => {
  input += chunk;
});
process.stdin.on("end", () => {
  try {
    const payload = JSON.parse(input);
    const value = payload?.[field];
    if (typeof value === "string") {
      process.stdout.write(value);
    }
  } catch {
    process.exit(1);
  }
});
' "$field"
}

json_number_field() {
  local json="$1"
  local field="$2"
  printf '%s' "$json" | node -e '
const field = process.argv[1];
let input = "";
process.stdin.on("data", (chunk) => {
  input += chunk;
});
process.stdin.on("end", () => {
  try {
    const payload = JSON.parse(input);
    const value = payload?.[field];
    if (typeof value === "number") {
      process.stdout.write(String(value));
    }
  } catch {
    process.exit(1);
  }
});
' "$field"
}

require_value() {
  local name="$1"
  local value="$2"
  if [[ -z "$value" ]]; then
    echo "[smoke-api] missing $name in response" >&2
    exit 1
  fi
}

echo "[smoke-api] checking captcha"
curl -fsS "$BASE_URL/api/v1/auth/captcha" >/dev/null

echo "[smoke-api] requesting demo token"
LOGIN_JSON="$(curl -fsS -X POST "$BASE_URL/api/v1/auth/demo-login" \
  -H 'Content-Type: application/json' \
  -d '{}')"
TOKEN="$(json_string_field "$LOGIN_JSON" token)"
require_value "token" "$TOKEN"
AUTH_HEADER="Authorization: Bearer $TOKEN"

echo "[smoke-api] checking workspace"
curl -fsS "$BASE_URL/api/v1/workspaces/me" -H "$AUTH_HEADER" >/dev/null

echo "[smoke-api] creating session"
SESSION_JSON="$(curl -fsS -X POST "$BASE_URL/api/v1/sessions" \
  -H "$AUTH_HEADER" \
  -H 'Content-Type: application/json' \
  -d '{"title":"Smoke Session","initialMessage":"Smoke hello"}')"
SESSION_ID="$(json_number_field "$SESSION_JSON" id)"
require_value "session id" "$SESSION_ID"

echo "[smoke-api] creating run"
RUN_JSON="$(curl -fsS -X POST "$BASE_URL/api/v1/runs" \
  -H "$AUTH_HEADER" \
  -H 'Content-Type: application/json' \
  -d "{\"sessionId\":$SESSION_ID,\"workflowType\":\"assistant-chat\",\"input\":{\"message\":\"smoke run\"}}")"
RUN_ID="$(json_number_field "$RUN_JSON" id)"
require_value "run id" "$RUN_ID"

RUN_STATUS=""
for attempt in $(seq 1 10); do
  RUN_DETAIL="$(curl -fsS "$BASE_URL/api/v1/runs/$RUN_ID" -H "$AUTH_HEADER")"
  RUN_STATUS="$(json_string_field "$RUN_DETAIL" status)"
  if [[ "$RUN_STATUS" == "COMPLETED" ]]; then
    break
  fi
  sleep 1
done

if [[ "$RUN_STATUS" != "COMPLETED" ]]; then
  echo "[smoke-api] run $RUN_ID did not complete, last status: ${RUN_STATUS:-unknown}" >&2
  exit 1
fi

echo "[smoke-api] checking artifacts"
curl -fsS "$BASE_URL/api/v1/artifacts" -H "$AUTH_HEADER" >/dev/null

echo "[smoke-api] checking knowledge"
curl -fsS -X POST "$BASE_URL/api/v1/knowledge/query" \
  -H "$AUTH_HEADER" \
  -H 'Content-Type: application/json' \
  -d '{"query":"What can this platform do?"}' >/dev/null

echo "[smoke-api] checking integrations"
curl -fsS "$BASE_URL/api/v1/integrations" -H "$AUTH_HEADER" >/dev/null

echo "[smoke-api] success for $BASE_URL"
