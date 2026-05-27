#!/usr/bin/env bash
# Compares a fresh fan-out benchmark result against the committed baseline floor.
# Fails when measured throughput drops below baseline_moves_per_sec * (1 - tolerance).
set -euo pipefail

dir="$(cd "$(dirname "$0")" && pwd)"
result="${1:-$dir/fanout-result.txt}"

if [ ! -f "$result" ]; then
  echo "no benchmark result at $result"
  exit 1
fi

# shellcheck disable=SC1090
baseline=$(grep '^baseline_moves_per_sec=' "$dir/baseline.txt" | cut -d= -f2)
tolerance=$(grep '^tolerance=' "$dir/baseline.txt" | cut -d= -f2)
measured=$(grep -o 'moves_per_sec=[0-9]*' "$result" | cut -d= -f2)

floor=$(awk -v b="$baseline" -v t="$tolerance" 'BEGIN { printf "%.0f", b * (1 - t) }')

echo "measured_moves_per_sec=$measured floor=$floor (baseline=$baseline tolerance=$tolerance)"

if [ "$measured" -lt "$floor" ]; then
  echo "regression: $measured below floor $floor"
  exit 1
fi
echo "ok"
