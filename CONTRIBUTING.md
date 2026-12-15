# Contributing

1. Keep the core module free of Android and Compose dependencies.
2. Add or update JVM tests for state/validation behavior, and Compose UI tests for UI bindings.
3. Run `./gradlew check` and `./gradlew :formx-material3:connectedAndroidDeviceTest` when a device
   is available.
4. For changes to public APIs, review the tracked historical signatures and include migration notes.
5. Do not commit credentials, signing keys, or Central Portal tokens.

Issues and pull requests should describe the use case, public API impact, test evidence, and any
accessibility semantics that changed.
