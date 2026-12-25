<h1>
  <img src="brand/logo.svg" width="44" height="44" align="absmiddle" alt=""> Minicraft
</h1>

<p>
  <picture>
    <source media="(prefers-reduced-motion: reduce)" srcset="brand/banner.png">
    <img src="brand/banner.gif" width="800" alt="Minicraft: explore, chop, craft, farm, fish, mine, fight and beat the boss. A menu of the eight features beside the game, which plays each one.">
  </picture>
</p>

<p>
  <a href="client/src"><img src="https://img.shields.io/badge/Java%2017-code-C9CFF2?style=flat-square&labelColor=0F0F5A&logo=openjdk&logoColor=C9CFF2" alt="Written in Java 17"></a>
  <a href="docs/architecture.md"><img src="https://img.shields.io/badge/transmute--core-engine-C9CFF2?style=flat-square&labelColor=0F0F5A" alt="Runs on the transmute-core engine"></a>
  <a href="build.gradle"><img src="https://img.shields.io/badge/Gradle-build-C9CFF2?style=flat-square&labelColor=0F0F5A&logo=gradle&logoColor=C9CFF2" alt="Built with Gradle"></a>
  <a href=".flox/env/manifest.toml"><img src="https://img.shields.io/badge/Flox-dev%20env-C9CFF2?style=flat-square&labelColor=0F0F5A" alt="Developed with Flox"></a>
  <a href="docs/development.md"><img src="https://img.shields.io/badge/google--java--format-format-C9CFF2?style=flat-square&labelColor=0F0F5A" alt="Formatted with google-java-format"></a>
  <a href="docs/architecture.md"><img src="https://img.shields.io/badge/Mermaid-docs-C9CFF2?style=flat-square&labelColor=0F0F5A&logo=mermaid&logoColor=C9CFF2" alt="Diagrams in Mermaid"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/GPL--3.0-license-C9CFF2?style=flat-square&labelColor=0F0F5A" alt="GPL-3.0 license"></a>
</p>

Private adaptation of [Minicraft+](https://github.com/MinicraftPlus/minicraft-plus-revived) onto [transmute-core](https://github.com/transmute-games/transmute-core): single-player survival, with a LAN server that the game can't join yet.

## Status

Playable transmute-backed client with headless verify, Spotless formatting, dead-code gates, and a LAN `GameServer` / `GameClient`.

## Quick start

```bash
flox activate # JDK 17 + docs/dev tools
# publish Java transmute-core once if needed:
#   (cd ../transmute-core && ./gradlew :transmute-core:publishToMavenLocal)
./gradlew :client:run
```

```bash
./gradlew :server:run --args='--port 4225'
bellows verify --repository transmute-games/minicraft --base origin/master --profile local
```

## Modules

| Module | Role |
|--------|------|
| `:common` | Protocol + LAN server/client |
| `:client` | Transmute-backed game |
| `:server` | Dedicated headless server |

## Docs

| Doc | Topic |
|-----|--------|
| [Getting started](docs/getting-started.md) | Install, Flox, first run |
| [Architecture](docs/architecture.md) | Platform vs game domain |
| [Development](docs/development.md) | Format, pre-commit, workflows |
| [Multiplayer](docs/multiplayer.md) | Protocol and LAN host/join |
| [Testing](docs/testing.md) | Headless playtests |
| [CI](docs/ci.md) | Pipelines and doc validation |

## License

Game code: GPL-3.0 (see `LICENSE`, `NOTICE`, `Credits.md`). Engine: transmute-core (PolyForm Shield).
