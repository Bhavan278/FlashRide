#!/bin/sh
set -eu

MAX_ATTEMPTS="${MVN_RETRY_MAX_ATTEMPTS:-5}"
DELAY="${MVN_RETRY_INITIAL_DELAY:-10}"
MAX_DELAY="${MVN_RETRY_MAX_DELAY:-60}"
MIRROR_SETTINGS="${MVN_MIRROR_SETTINGS:-/tmp/maven-mirror-settings.xml}"
M2_REPO="${MVN_LOCAL_REPO:-/root/.m2/repository}"

if [ ! -d "$M2_REPO" ] && [ -n "${HOME:-}" ]; then
  M2_REPO="${HOME}/.m2/repository"
fi

attempt=1
while [ "$attempt" -le "$MAX_ATTEMPTS" ]; do
  echo "[mvn-retry] Attempt ${attempt}/${MAX_ATTEMPTS}: mvn $*"

  if [ "$attempt" -eq 1 ]; then
    if mvn -B -ntp \
      -Daether.connector.http.retryHandler.count=3 \
      -Daether.connector.requestTimeout=60000 \
      "$@"; then
      exit 0
    fi
  else
    if [ -d "$M2_REPO" ]; then
      find "$M2_REPO" -name '*.lastUpdated' -delete 2>/dev/null || true
    fi

    if [ -f "$MIRROR_SETTINGS" ]; then
      echo "[mvn-retry] Retrying via mirror settings (${MIRROR_SETTINGS}) with -U..."
      if mvn -B -ntp -U -s "$MIRROR_SETTINGS" \
        -Daether.connector.http.retryHandler.count=3 \
        -Daether.connector.requestTimeout=60000 \
        "$@"; then
        exit 0
      fi
    else
      if mvn -B -ntp -U \
        -Daether.connector.http.retryHandler.count=3 \
        -Daether.connector.requestTimeout=60000 \
        "$@"; then
        exit 0
      fi
    fi
  fi

  if [ "$attempt" -ge "$MAX_ATTEMPTS" ]; then
    echo "[mvn-retry] ERROR: Maven failed after ${MAX_ATTEMPTS} attempts (command: mvn $*)." >&2
    exit 1
  fi

  echo "[mvn-retry] Attempt ${attempt} failed. Waiting ${DELAY}s before retry..." >&2
  sleep "$DELAY"
  attempt=$((attempt + 1))
  delay_next=$((DELAY * 2))
  if [ "$delay_next" -gt "$MAX_DELAY" ]; then
    DELAY="$MAX_DELAY"
  else
    DELAY="$delay_next"
  fi
done
