#!/bin/bash
set -euo pipefail

if [[ ! "${MONGO_APP_USERNAME:-}" =~ ^[A-Za-z0-9_-]{3,64}$ ]]; then
  echo "MONGO_APP_USERNAME must contain 3-64 URL-safe characters" >&2
  exit 1
fi

if [[ ! "${MONGO_APP_PASSWORD:-}" =~ ^[A-Za-z0-9_-]{32,}$ ]]; then
  echo "MONGO_APP_PASSWORD must contain at least 32 URL-safe characters" >&2
  exit 1
fi

mongosh --quiet "$MONGO_INITDB_DATABASE" --eval '
  const username = process.env.MONGO_APP_USERNAME;
  const password = process.env.MONGO_APP_PASSWORD;
  const database = process.env.MONGO_INITDB_DATABASE;

  if (!username || !password || !database) {
    throw new Error("MongoDB application user configuration is incomplete");
  }

  db.createUser({
    user: username,
    pwd: password,
    roles: [{ role: "readWrite", db: database }]
  });
'
