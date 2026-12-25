#!/usr/bin/env bash
# Local merge gate. Runs the checks the hosted CI ran, in the same three groups
# (docs, quality, test), inside the minicraft-ci container:
#
#   docker build -t minicraft-ci:local docker/ci
#   docker run --rm -v "$PWD":/src:ro -v minicraft-ci-gradle:/root/.gradle \
#     minicraft-ci:local bash /src/scripts/ci-local.sh
#
# The source is mounted read-only and copied to /work, so build output never
# lands in the working tree. Every stage runs even when an earlier one fails,
# so one failure does not hide another; the exit status is nonzero if any failed.
set -uo pipefail

src=/src
work=/work
failed=()

run_stage() {
  local name="$1"
  shift
  echo "== ${name}"
  if "$@"; then
    echo "== ${name}: passed"
  else
    echo "== ${name}: FAILED"
    failed+=("${name}")
  fi
}

prepare_tree() {
  rm -rf "${work}"
  mkdir -p "${work}"
  # build/ and .gradle/ are excluded so a stale local build cannot leak into the run.
  tar -C "${src}" --exclude=./build --exclude='*/build' --exclude=./.gradle -cf - . \
    | tar -C "${work}" -xf -
}

docs() {
  markdownlint-cli2 && ./scripts/check-mermaid.sh
}

quality() {
  ./gradlew spotlessCheck deadCodeCheck --no-daemon
}

publish_transmute_core() {
  # Chained with && because errexit does not apply inside a function that run_stage calls.
  rm -rf /tmp/transmute-core \
    && git clone --depth 1 https://github.com/transmute-games/transmute-core.git /tmp/transmute-core \
    && (cd /tmp/transmute-core && ./gradlew :transmute-core:publishToMavenLocal --no-daemon)
}

test_suite() {
  ./gradlew test :client:verifyHeadless --no-daemon
}

prepare_tree || { echo "== prepare: FAILED"; exit 1; }
cd "${work}" || exit 1

run_stage "docs (markdown + mermaid)" docs
# quality and test both resolve transmute-core from mavenLocal, so it is published first.
run_stage "publish transmute-core" publish_transmute_core
run_stage "quality (format + dead code)" quality
run_stage "test (junit + headless)" test_suite

if [[ ${#failed[@]} -gt 0 ]]; then
  echo "== local CI failed: ${failed[*]}"
  exit 1
fi
echo "== local CI passed"
