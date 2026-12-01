# Tomotoru Offline Server

This repository contains the Java loopback HTTP server used by the **Tomotoru**
(*Hello Kitty Happy Life*) offline Android revival APK. The APK can run without
Internet access or a separate server: the embedded server serves game assets
and commands from `127.0.0.1`, while game progress is stored on the device.
This is the server component, not the Android game client, APK builder, or
separate JavaScript server.

Download revival APKs from [Tomotoru Builds](https://github.com/bringbacktomotoru/builds/releases).
The [original APK archive](https://github.com/bringbacktomotoru/builds/releases/tag/v0.0.1)
is unmodified and is neither revival edition.

## Requirements

- Building/testing the standalone server: JDK 17 and the `org.json` 20231013
  JAR. The CI workflow verifies the JAR's SHA-256 before use.
- Building the Android APK: use the Android/build-tool setup documented by
  [Tools](https://github.com/bringbacktomotoru/tools#quick-start). The APK
  builder targets Java 8 bytecode; this server repository does not include an
  independent Android build system.

## How the server is embedded

The [Tools repository](https://github.com/bringbacktomotoru/tools) pins this
repository as the `tomoffline` submodule. Its offline APK builder compiles the
server sources, merges them into `classes.dex`, and invokes
`OfflineServer.start(Context)` from `SakanaApplication.onCreate()` before the
game engine starts. Android-only classes are therefore included in the APK but
excluded from desktop JVM compilation.

To build the offline APK, follow Tools' [Quick Start](https://github.com/bringbacktomotoru/tools#quick-start),
including initializing the submodule, then run the documented offline build:

```bash
python -m tools.build.build_apk --mode offline
```

APK downloads are published by [Builds](https://github.com/bringbacktomotoru/builds/releases);
this repository's [releases](https://github.com/bringbacktomotoru/offline/releases)
are source releases.

## Runtime and configuration

| Runtime | Entry point | Assets and saves |
| --- | --- | --- |
| Android APK | `OfflineServer.start(Context)` | Bundled Android assets; saves in the app-private `files/tomotoru_saves/` directory. |
| Desktop JVM | `StandaloneMain` | Local asset and save directories, primarily for integration testing. |

Both entry points bind to `127.0.0.1:18080` by default. Android optionally
reads `assets/tomotoru_offline.json`, with `port` (integer) and `debug`
(boolean) properties; missing or invalid configuration falls back to defaults.
The desktop entry point accepts `--port`, `--sxr-dir`, `--saves-dir`, and
`--debug`. `GET /health` returns
`{"status":"healthy","embedded":true}` when the server is listening.

Saves belong to the local installation and are not synchronized to a server.
On Android they are private to the app; uninstalling or clearing its data may
remove them. Back up saves before reinstalling or clearing app data.

## Build and test the server

This repository has no Maven/Gradle build file. CI documents the standalone
build and test procedure: compile with JDK 17 using Java 8 source/target
compatibility, the pinned `org.json` JAR, and exclude the Android-only
`AndroidAssetProvider`, `OfflineServer`, and `ScreenshotHelper` classes.
It compiles and runs each self-contained `*Test.java` under
`src/test/java/`, then starts `StandaloneMain` and checks `/health`.

For Android APK building and the broader integration suite, use the Tools
repository's [test setup](https://github.com/bringbacktomotoru/tools#run-tests)
and [embedded-server integration tests](https://github.com/bringbacktomotoru/tools/blob/main/tests/test_embedded_java_server.py).
The integration test command, run from the configured Tools checkout, is:

```bash
python -m pytest -v tests/test_embedded_java_server.py
```

## Troubleshooting

- If the app reports that the server is unavailable, check Android logs for
  `TomotoruOffline` startup errors and confirm that port 18080 is available.
- For desktop runs, check the selected port and asset/save directory arguments;
  confirm startup with `GET http://127.0.0.1:18080/health`.
- The desktop JVM build cannot compile Android-only classes without Android
  SDK classes; exclude them as CI does.
- See the [project wiki](https://github.com/bringbacktomotoru/offline/wiki)
  for architecture, routes, persistence, and known limitations.

## Related projects

- [Game](https://github.com/bringbacktomotoru/game) — preserved Android client and resources.
- [Tools](https://github.com/bringbacktomotoru/tools) — utilities, APK builder, and integration tests.
- [Server](https://github.com/bringbacktomotoru/server) — separate JavaScript game server.
- [Builds](https://github.com/bringbacktomotoru/builds) — revival APK downloads.
- [Bring Back Tomotoru organization](https://github.com/bringbacktomotoru) — project home and repositories.
- [Changelog](CHANGELOG.md) — release history.

## Contributing and security

See the organization-wide [contribution guidelines](https://github.com/bringbacktomotoru/.github/blob/main/CONTRIBUTING.md)
and [security policy](https://github.com/bringbacktomotoru/.github/blob/main/SECURITY.md).
