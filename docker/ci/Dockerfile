# Image for the local merge gate. scripts/ci-local.sh runs inside it, in place of
# the hosted runner and its Flox environment. See docs/ci.md.
FROM node:22-bookworm

ENV DEBIAN_FRONTEND=noninteractive

# JDK 17 for Gradle; Chromium for the Mermaid render pass in scripts/check-mermaid.sh.
RUN apt-get update \
 && apt-get install -y --no-install-recommends \
      openjdk-17-jdk-headless chromium git make python3 ca-certificates \
 && rm -rf /var/lib/apt/lists/*

# Versions match the Flox lock: markdownlint-cli2 0.23.2, mermaid-cli 11.17.0.
RUN npm install -g markdownlint-cli2@0.23.2 @mermaid-js/mermaid-cli@11.17.0 \
 && npm cache clean --force

# The container runs Chromium as root, where its sandbox cannot start, so this
# wrapper turns the sandbox off. /dev/shm is small in containers, so Chromium
# uses /tmp for shared memory instead.
RUN printf '%s\n' '#!/bin/sh' 'exec /usr/bin/chromium --no-sandbox --disable-dev-shm-usage "$@"' \
      > /usr/local/bin/chromium \
 && chmod 0755 /usr/local/bin/chromium

ENV PUPPETEER_EXECUTABLE_PATH=/usr/local/bin/chromium

WORKDIR /work
