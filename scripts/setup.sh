#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
chmod +x mvnw scripts/*.sh
node scripts/tasks.cjs setup
