# Tomotoru Offline Server

This repository contains the Java loopback HTTP server and gameplay-compatible command handlers embedded in the **Tomotoru** (*Hello Kitty Happy Life*) Android revival APK. It also provides a desktop JVM entry point for integration testing; it is not the Android game client, APK builder, release repository, or separate Node.js server.

## Read the wiki first

Before changing code, read the repository wiki for architecture, routes, persistence, testing, integrations, and known limitations:

**https://github.com/bringbacktomotoru/offline/wiki**

Start with `Home`, `Onboarding`, `Architecture`, `HTTP-API`, `Game-Protocol`, `Repository-Map`, `Testing`, and `Limitations-and-Known-Gaps`. The wiki is onboarding documentation; source and tests are authoritative.

## Practical workflow

- This folder is the Git repository; inspect `git status --short --branch` before work and preserve unrelated changes.
- Java sources are under `src/main/java/com/tomotoru/offline`; self-contained JVM tests are under `src/test/java/com/tomotoru/offline`.
- Use Java 17 to compile with Java 8 source/target compatibility. `org.json` is an external compile-time/runtime dependency; the CI workflow pins version `20231013` and verifies its SHA-256.
- Keep Android-only classes (`OfflineServer`, `AndroidAssetProvider`, `ScreenshotHelper`) out of desktop JVM compilation unless an Android SDK `android.jar` is deliberately supplied.
- Do not introduce dependencies, endpoints, or behavior without checking the client protocol and matching server implementation. Preserve exact response fields, serialization, and protocol framing.
- Run the self-contained Java tests and `/health` smoke test described in the wiki/workflow when tooling and the pinned JSON JAR are available.
- Never commit downloaded JARs, generated classes, player saves, APKs, secrets, or unrelated changes. Do not force-push or rewrite history.
- This project is embedded into APKs by the sibling `tools` repository and is dispatched to the sibling `builds` repository by GitHub Actions. Do not modify sibling repositories as part of offline-server work.
