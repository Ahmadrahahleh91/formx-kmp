## 0.2.1

- Updated installation instructions, module documentation, and catalog links.
- Published the existing Kotlin Multiplatform API under the new version.

## 0.2.0 Kotlin Multiplatform release

- Moved `formx-core`, `formx-compose`, `formx-material3`, and `formx-testing` into shared KMP source sets.
- Added Android, iOS device, iOS Apple Silicon simulator, and JVM/desktop targets.
- Preserved the existing package namespaces and public form state APIs.
- Introduced native reentrant synchronization for form state and validation.
- Shared Compose Material 3 fields, dates, monetary values, and attachment metadata.
- Kept the Android document-picker integration and Compose instrumentation testing Android-specific.
- Configured Maven publishing using the Gradle Maven Publish Plugin.

Built the Android, iOS and JVM artifacts on macOS and published them to [Maven Central](https://central.sonatype.com/artifact/io.github.ahmadrahahleh91/formx-core/0.2.0).

# Changelog

All notable changes are documented here. This project follows semantic versioning once 1.0 is
released.

## Unreleased

- Lowered the Compose dependency baseline to 1.10.3 for compatibility with Dynatrace Android
  Gradle plugin instrumentation.
- Initial multi-module headless FormX Compose implementation.
- Core fields, groups, scalar/group lists, sync and async validation, server errors, snapshots,
  Compose bindings, Material3 adapters, testing helpers, and catalog sample.
- Group-list items can now contain nested groups, scalar lists, and group lists; their submit
  values, snapshots, save/restore payloads, and Compose bindings preserve the full descendant tree.
- Saved-state encoding is versioned and flat, preserving empty dynamic lists without storing
  arbitrary runtime objects.

### Additional 0.2.0 KMP picker changes

- Shared `FormAttachmentPicker` UI in `commonMain`, with native Android, iOS, and JVM file pickers.
- iOS file copies persist in private Application Support and can be released using `deleteImportedFormAttachment`.
- Honors `mimeTypes`, multiple selection and `maxAttachments` including pre-copy limits on iOS.
- Added platform-neutral attachment selection tests and improved error reporting.
