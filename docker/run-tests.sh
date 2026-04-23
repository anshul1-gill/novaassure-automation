#!/usr/bin/env bash
set -euo pipefail

SUITE_XML_FILE="${SUITE_XML_FILE:-testng-all.xml}"

REMOTE_URL="${NOVAASSURE_SELENIUM_REMOTE_URL:-${SELENIUM_REMOTE_URL:-}}"
if [[ -n "${REMOTE_URL}" ]]; then
  # Selenium 4 exposes /status; keep it simple and retry for a bit.
  STATUS_URL="${REMOTE_URL%/}/status"
  echo "Waiting for Selenium at ${STATUS_URL} ..."
  for i in $(seq 1 60); do
    if curl -fsS "${STATUS_URL}" >/dev/null 2>&1; then
      echo "Selenium is ready."
      break
    fi
    sleep 2
  done
fi

echo "Running suite: ${SUITE_XML_FILE}"
exec mvn -q clean test -DsuiteXmlFile="${SUITE_XML_FILE}" ${MAVEN_EXTRA_ARGS:-}

