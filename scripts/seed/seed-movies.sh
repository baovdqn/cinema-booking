#!/usr/bin/env bash
# Seed dữ liệu phim mẫu vào PostgreSQL.
#
# Cách dùng (chạy từ thư mục gốc project):
#   ./scripts/seed/seed-movies.sh            # chạy qua container docker "cinema-postgres"
#   ./scripts/seed/seed-movies.sh --local    # chạy bằng psql cài trên máy (dùng POSTGRES_HOST/PORT)
#
# Thông tin kết nối đọc từ file .env (giống docker-compose). Script idempotent,
# chạy lại nhiều lần không sinh dòng trùng.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/../.." && pwd)"
SQL_FILE="$SCRIPT_DIR/seed-movies.sql"

if [[ -f "$ROOT_DIR/.env" ]]; then
  set -a
  # shellcheck disable=SC1091
  source "$ROOT_DIR/.env"
  set +a
fi

POSTGRES_HOST="${POSTGRES_HOST:-localhost}"
POSTGRES_PORT="${POSTGRES_PORT:-5432}"
POSTGRES_DB="${POSTGRES_DB:-cinema_booking}"
POSTGRES_USER="${POSTGRES_USER:-cinema}"
CONTAINER="${POSTGRES_CONTAINER:-cinema-postgres}"

if [[ "${1:-}" == "--local" ]]; then
  echo ">> Seed movie qua psql local: $POSTGRES_USER@$POSTGRES_HOST:$POSTGRES_PORT/$POSTGRES_DB"
  PGPASSWORD="${POSTGRES_PASSWORD:-}" psql -v ON_ERROR_STOP=1 \
    -h "$POSTGRES_HOST" -p "$POSTGRES_PORT" -U "$POSTGRES_USER" -d "$POSTGRES_DB" \
    -f "$SQL_FILE"
else
  echo ">> Seed movie qua docker container '$CONTAINER' (db: $POSTGRES_DB)"
  docker exec -i "$CONTAINER" psql -v ON_ERROR_STOP=1 \
    -U "$POSTGRES_USER" -d "$POSTGRES_DB" < "$SQL_FILE"
fi

echo ">> Xong."
