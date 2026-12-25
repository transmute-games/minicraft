# CI

Minicraft has no hosted CI. The merge gate runs locally in a Docker container: [`scripts/ci-local.sh`](../scripts/ci-local.sh), built into an image from [`docker/ci/Dockerfile`](../docker/ci/Dockerfile). Bellows runs it as the merge check, from the profile in [`.bellows.yml`](../.bellows.yml).

## Run the gate

Needs a running Docker engine and the `bellows` command. The first image build takes several minutes.

```bash
bellows verify --repository transmute-games/minicraft --base origin/master --profile local
```

Bellows verifies the committed `HEAD` against `origin/master`. Its `gate` check builds the image and runs the container below; the check fails when the container exits nonzero.

```bash
docker build -t minicraft-ci:local docker/ci
docker run --rm -v "$PWD":/src:ro -v minicraft-ci-gradle:/root/.gradle \
  minicraft-ci:local bash /src/scripts/ci-local.sh
```

Rebuild the image after changing `docker/ci/Dockerfile`. The `minicraft-ci-gradle` volume keeps Gradle downloads between runs; `docker volume rm minicraft-ci-gradle` starts cold.

The source is mounted read-only and copied into the container, so build output stays out of your working tree. The exit status is nonzero when any stage fails.

```mermaid
flowchart LR
  build[docker build] --> run[docker run]
  run --> docs[docs stage]
  run --> publish[publish transmute-core]
  publish --> quality[quality stage]
  publish --> test[test stage]
```

## Stages

Each stage runs even when an earlier one fails, so a docs failure does not hide a Java failure.

| Hosted job (removed) | Local stage | What runs |
|-----|-----|-----|
| `docs` | `docs (markdown + mermaid)` | `markdownlint-cli2`, then `scripts/check-mermaid.sh` (syntax, then the Chromium render pass) |
| `test` | `publish transmute-core` | Clones `transmute-core` from its default branch and runs `:transmute-core:publishToMavenLocal`; quality and test need it |
| `quality` | `quality (format + dead code)` | `./gradlew spotlessCheck deadCodeCheck --no-daemon` |
| `test` | `test (junit + headless)` | `./gradlew test :client:verifyHeadless --no-daemon` |

## Mermaid validation

`scripts/check-mermaid.sh`:

1. **Syntax** — extracts `mermaid` fenced blocks from `README.md`, `AGENTS.md`, and `docs/**/*.md`; checks diagram type and balanced brackets.
2. **Render** — the image includes Chromium and `mmdc`, so each diagram is rendered to SVG. Outside the image, the render pass runs only when Chromium and `mmdc` are on `PATH`; otherwise it is skipped.

## What the move changed

- **Nothing runs automatically.** Pushes and pull requests no longer start checks. Someone runs the gate before merging, and GitHub shows no check result on the pull request.
- **Different base system.** The container is Debian bookworm on `node:22-bookworm`, not Ubuntu 24.04 on Blacksmith runners.
- **Tool versions are pinned separately.** The image pins markdownlint-cli2 0.23.2 and mermaid-cli 11.17.0 to the Flox lock versions. Its JDK is Debian's OpenJDK 17, not Temurin 17.0.20. The jobs no longer run inside Flox; Flox still provides the developer environment.
- **transmute-core is not pinned.** The publish stage clones its default branch, as the hosted job did.

## Local parity

Individual commands, outside the container, after `flox activate`:

```bash
flox activate -- bash -lc 'markdownlint-cli2 && ./scripts/check-mermaid.sh'
flox activate -- ./gradlew spotlessCheck deadCodeCheck
flox activate -- ./gradlew test :client:verifyHeadless
```

Or use aliases after `flox activate`: `mc-docs`, `mc-test`.
