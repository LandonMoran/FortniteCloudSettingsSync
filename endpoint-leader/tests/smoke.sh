#!/usr/bin/env bash
# Local test for leader.py against mock_server.py. Never contacts Epic.
set -uo pipefail
cd "$(dirname "$0")/.."

PORT=8765
export ACCOUNT_BASE="http://127.0.0.1:$PORT"
export PARTY_BASE="http://127.0.0.1:$PORT"
export FORTNITE_BASE="http://127.0.0.1:$PORT"
export LINKS_BASE="http://127.0.0.1:$PORT"
export LEADER_SESSION_DIR="$(mktemp -d)"
LOG="$(mktemp)"
FAILED=0

python3 mock_server.py --port "$PORT" >/dev/null 2>&1 &
MOCK_PID=$!
cleanup() { kill "$MOCK_PID" 2>/dev/null || true; }
trap cleanup EXIT
sleep 1

run() {
  echo "\$ leader.py $*" | tee -a "$LOG"
  python3 leader.py "$@" 2>&1 | tee -a "$LOG"
  local status=${PIPESTATUS[0]}
  if [ "$status" -ne 0 ]; then
    echo "FAIL: leader.py $1 exited $status"
    FAILED=1
  fi
}

check() {
  if grep -q "$1" "$LOG"; then
    echo "ok: found '$1'"
  else
    echo "FAIL: missing '$1'"
    FAILED=1
  fi
}

run login TEST-CODE
run create
run watch --seconds 8 --interval 2
run set-playlist playlist_blastberrynobuildsolo
run invite-name PlayerMock
run invite 33333333333333333333333333333333

# An unknown mnemonic must be refused before any write, with exit code 1.
if python3 leader.py set-playlist playlist_doesnotexist >>"$LOG" 2>&1; then
  echo "FAIL: unknown mnemonic was accepted"
  FAILED=1
else
  echo "ok: unknown mnemonic refused"
fi

run leave
run refresh
run revoke

check "logged in as LeaderMock"
check "created party"
check "you are the leader"
check "PlayerMock"
check "mnemonic playlist_blastberrynobuildsolo resolves"
check "wrote islandSelection LinkId=playlist_blastberrynobuildsolo"
check "wrote party meta playlistName=playlist_blastberrynobuildsolo"
check "party playlistName: playlist_blastberrynobuildsolo"
check "resolved PlayerMock"
check "invited 22222222222222222222222222222222"
check "invited 33333333333333333333333333333333"
check "does not know mnemonic"
check "left party"
check "revoked session"

# A token must never reach the terminal output.
if grep -q "mock-access-\|mock-refresh-" "$LOG"; then
  echo "FAIL: token leaked into output"
  FAILED=1
else
  echo "ok: no token in output"
fi

if [ "$FAILED" -eq 0 ]; then
  echo "SMOKE TEST PASSED"
else
  echo "SMOKE TEST FAILED"
  echo "--- full log ---"
  cat "$LOG"
fi
exit "$FAILED"
