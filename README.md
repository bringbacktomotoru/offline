# Tomotoru Offline Server

The **Tomotoru** (*Hello Kitty Happy Life*) **Offline APK** has a Java HTTP server built into the app. You can play without Internet or a separate server, and progress is saved on your device. The server starts with the Android app, serves bundled assets over loopback, and writes saves in the app’s private storage.

Download the revival APKs from [Tomotoru Builds](https://github.com/bringbacktomotoru/builds/releases). The **official Online APK** needs Internet and connects to the server run by this project's maintainer. That server must be available to play, and it stores your progress. The [v0.0.1 archive](https://github.com/bringbacktomotoru/builds/releases/tag/v0.0.1) contains the unmodified original APK, which is neither revival edition.

## Build an offline APK

Follow the [tools repository’s Quick Start](https://github.com/bringbacktomotoru/tools#quick-start) to install the build tools and initialize the `tomoffline` submodule. From that checkout, build the offline variant:

```bash
python -m tools.build.build_apk --mode offline
```

The tools repository pins this project as a submodule. Its builder compiles the Android sources as Java 8, merges them into `classes.dex`, and calls `OfflineServer.start(Context)` during application startup. This repository’s [releases](https://github.com/bringbacktomotoru/offline/releases) provide source snapshots; download the APKs from [Builds](https://github.com/bringbacktomotoru/builds/releases).

### Build notifications

Pushing to `main` sends a `repository_dispatch` event (`upstream-changed`) to `bringbacktomotoru/builds`. The event’s `client_payload` contains `repo` (this repository’s full name) and `sha` (the pushed commit). Configure the `BUILDS_DISPATCH_TOKEN` Actions secret with a token authorized to dispatch events to `bringbacktomotoru/builds` (fine-grained token with repository access and Contents: read and write, or a classic token with `repo` access).

The dispatch job runs only after the JVM CI job succeeds. CI uses Java 17 to compile the standalone server for Java 8, excluding Android-only classes, verifies the pinned `org.json` JAR checksum, then starts `StandaloneMain` and checks `GET /health` with bounded retries and guaranteed process cleanup. It also discovers optional autonomous Java tests under `src/test/java/**/*Test.java`: each must be a self-contained class whose fully qualified name matches its path and whose `main` method runs assertions and exits nonzero on failure. Tests are compiled against the server classes and org.json, then each is run with a 30-second timeout. No gameplay code is included in this workflow change.

## Runtime and testing

| Environment | Entry point | Assets and saves |
| --- | --- | --- |
| Android APK | `OfflineServer.start(Context)` | Reads bundled assets and writes under the app-private `files/tomotoru_saves/` directory. |
| Desktop JVM | `StandaloneMain` | Reads assets and writes saves in local directories. Used by the tools repository’s integration tests and excluded from APK builds. |

Both entry points listen on `127.0.0.1:18080` by default. `GET /health` returns `{"status":"healthy","embedded":true}` once the server is listening. The desktop runner accepts `--port`, `--sxr-dir`, `--saves-dir`, and `--debug`.

After following the [test setup](https://github.com/bringbacktomotoru/tools#run-tests) in the tools checkout, run its [Java integration tests](https://github.com/bringbacktomotoru/tools/blob/main/tests/test_embedded_java_server.py):

```bash
python -m pytest -v tests/test_embedded_java_server.py
```

The suite compiles the Java sources and exercises the desktop runner, including asset delivery, game protocol responses, and save persistence across restarts.

See the [project wiki](https://github.com/bringbacktomotoru/offline/wiki) for startup configuration, HTTP routes, and troubleshooting.

## Related repositories

- [Game](https://github.com/bringbacktomotoru/game) — preserved Android client code and resources.
- [Tools](https://github.com/bringbacktomotoru/tools) — asset utilities, APK builder, and integration tests.
- [Server](https://github.com/bringbacktomotoru/server) — JavaScript implementation for running a separate Tomotoru game server.
