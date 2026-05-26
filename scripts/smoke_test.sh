#!/usr/bin/env bash
set -euo pipefail

PORT="${1:-6101}"
make build >/dev/null
java -cp build/classes auction.Server "$PORT" >/tmp/bid-server-test.log 2>&1 &
SERVER_PID=$!

cleanup() {
  if kill -0 "$SERVER_PID" 2>/dev/null; then
    kill "$SERVER_PID" 2>/dev/null || true
  fi
}
trap cleanup EXIT

sleep 1

java -cp build/classes auction.Client --port "$PORT" item laptop | grep -q "Success"
java -cp build/classes auction.Client --port "$PORT" bid laptop 100 | grep -q "Accepted"
java -cp build/classes auction.Client --port "$PORT" bid laptop 50 | grep -q "Rejected"
java -cp build/classes auction.Client --port "$PORT" show | grep -q "laptop"
java -cp build/classes auction.Client --port "$PORT" quit | grep -q "Server Shutdown"

sleep 1

echo "Smoke test passed."
