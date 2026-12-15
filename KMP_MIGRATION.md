# FormX 0.2.0 Kotlin Multiplatform migration

FormX 0.2.0 migrates the library from Android to Kotlin Multiplatform. Android, iOS and JVM artifacts are available on [Maven Central](https://central.sonatype.com/artifact/io.github.ahmadrahahleh91/formx-core/0.2.0).

## Targets and scope

| Artifact | Android | iOS (arm64 device & Apple Silicon simulator) | JVM/desktop | Notes |
|---|---|---|---|---|
| `formx-core` | Yes | Yes | Yes | Shared state, validators, groups, lists, flows; native reentrant locks |
| `formx-compose` | Yes | Yes | Yes | Shared Compose state bindings, navigation to errors, form composition |
| `formx-material3` | Yes | Yes | Yes | Shared controls, money, date/time/range widgets, native document pickers on Android/iOS/JVM desktop |
| `formx-testing` | Yes | Yes | Yes | Shared test assertions and async validators |
| `formx-compose-testing` | Yes | No | No | Android Compose JUnit4 rule integration remains Android-only |
| `samples:catalog` | Yes | No | No | Existing Android example remains Android-only |

**Attachment picker update:** `FormAttachmentPicker` now lives in `commonMain`. Android uses Activity Result APIs, iOS uses `UIDocumentPickerViewController`, and JVM desktop uses Swing. The iOS implementation copies selected files into the app's private directory for delayed uploads; see the iOS attachment section below for cleanup responsibilities and required real-device testing.

**API compatibility:** Existing `io.github.ahmadrahahleh91.formx.*` Kotlin package names and existing top-level public declaration names were preserved on **Android**. This has been checked structurally against the uploaded source, but a compiled ABI comparison is still required. Currency parsing was moved to common code and should be regression-tested for edge cases (e.g. scientific notation), precision, and ISO 4217 minor units. Android `formatFormDate(...)`, `formatFormTime(...)`, `formatFormMoney(...)`, `formatFormDateRange(...)` keep their `java.util.Locale` overloads. Native iOS equivalents use the device's regional settings without Java `Locale` parameters.

## Build on macOS

Install a compatible Android SDK, JDK 17+ and **Xcode** (iOS requires macOS). In the root of the extracted repository:

```bash
chmod +x gradlew
./gradlew --version
./gradlew :formx-core:jvmTest :formx-testing:jvmTest
./gradlew :formx-core:compileKotlinIosSimulatorArm64 \
  :formx-compose:compileKotlinIosSimulatorArm64 \
  :formx-material3:compileKotlinIosSimulatorArm64 \
  :formx-testing:compileKotlinIosSimulatorArm64
./gradlew :samples:catalog:assembleDebug
./gradlew -PsignAllPublications=false publishToMavenLocal
```

To compile the Android instrumentation tests on an emulator, use Gradle's `:formx-material3` device-test tasks after completing Android SDK provisioning. The Android-only `formx-compose-testing` module still depends on the original Compose JUnit4 test APIs.

### Gradle versions

- Kotlin `2.4.10`
- Android Gradle Plugin `9.1.0` using `com.android.kotlin.multiplatform.library`
- Gradle wrapper `9.3.1`
- Compose Multiplatform `1.10.3`
- `com.vanniktech.maven.publish` `0.36.0`

These versions were chosen as a more conservative supported combination than the supplied Kotlin `2.4.10` + AGP `9.4.0` + Gradle `9.6.1` combination. If your team needs Android SDK 37 or AGP 9.4, update Kotlin, Gradle and AGP together using the official compatibility guide.

## Use in your app

### During local development

After running `./gradlew -PsignAllPublications=false publishToMavenLocal`, add `mavenLocal()` to your app's repositories **only for local development**. Then add, for example:

```kotlin
commonMain.dependencies {
    implementation("io.github.ahmadrahahleh91:formx-core:0.2.0")
    implementation("io.github.ahmadrahahleh91:formx-compose:0.2.0")
    implementation("io.github.ahmadrahahleh91:formx-material3:0.2.0")
}
```

Or depend on the modules directly if the source is included in the same Gradle build.

The **Android** app can continue using `FormOutlinedTextField`, `FormMoneyField`, `FormAttachmentPicker`, and the same `io.github.ahmadrahahleh91.formx.*` imports. On iOS, the same `FormAttachmentPicker` Composable now presents the native Files picker without a host-app adapter. Uploaded file content must still be read from the platform-specific URI.

### Maven Central release

Publishing requires authenticated namespace ownership, GPG signing and the release built on macOS so iOS target artifacts are available.

- The publishing plugin covers the four multiplatform modules and the Android-only Compose testing module.
- The [publishing guide](PUBLISHING.md) documents the POM, signing and release workflow.
- Supply secrets **outside Git**, e.g. `ORG_GRADLE_PROJECT_mavenCentralUsername`, `ORG_GRADLE_PROJECT_mavenCentralPassword`, `ORG_GRADLE_PROJECT_signingInMemoryKey`, and `ORG_GRADLE_PROJECT_signingInMemoryKeyPassword`.
- Verify the complete artifacts with `publishToMavenLocal` and a separate consumer project first.
- After that run the appropriate Maven Central publishing tasks provided by the plugin, then verify the release in Maven Central and Android/iOS consumers.

Never check signing keys or Maven Central credentials into the archive.

## Verification status

- The [GitHub Actions release](https://github.com/Ahmadrahahleh91/formx-kmp/actions/runs/46172421099) built, signed and published the Android, iOS and JVM artifacts on macOS.
- The [CI run](https://github.com/Ahmadrahahleh91/formx-kmp/actions/runs/46171388340) ran JVM tests and built the Android catalog.
- Device behavior, including iOS file picker interaction, should be tested in the consuming app.

## Important references

- Android-KMP library plugin: https://developer.android.com/kotlin/multiplatform/plugin
- Kotlin Gradle compatibility: https://kotlinlang.org/docs/gradle-configure-project.html
- KMP publishing: https://kotlinlang.org/docs/multiplatform/multiplatform-publish-libraries-to-maven.html
- Vanniktech publishing: https://vanniktech.github.io/gradle-maven-publish-plugin/

## iOS attachment picker implementation (updated build)

`FormAttachmentPicker` now lives in `formx-material3/src/commonMain` and has the **same
public Kotlin signature** on Android, iOS, and JVM desktop. It uses real native pickers:

- Android: `ActivityResultContracts.OpenMultipleDocuments`, persisting readable SAF URI grants where available.
- iOS 14+: `UIDocumentPickerViewController(forOpeningContentTypes:asCopy:)` with UTType filters, multiple selection, native cancellation callbacks, and a retained `UIDocumentPickerDelegate`.
- JVM desktop: Swing `JFileChooser` with file type filtering.

### iOS lifetime and upload details

Apple's Files picker normally provides **temporary URLs** when you request copies. FormX copies
only as many selected files as the form has remaining slots into its own
`Application Support/FormXAttachments` directory. The stored `FormAttachment.uri` is a `file://`
URL for that private persistent copy, rather than the temporary file provider URL. Filenames
are UUID-prefixed to prevent overwrites, while the user-facing `displayName` is preserved.
The library requests exclusion of that directory from iCloud backup (verify it in your host app). The library reads the file size
and MIME type (from its extension when identifiable).

The host app's **upload layer** must read the `file://` URL using iOS file APIs or a multiplatform
file I/O abstraction. Do not pass it to Android's `ContentResolver`. The data model's `uri` field
is deliberately platform-specific (`content://` on Android; `file://` on iOS/desktop).

Files persist until the host app calls:

```kotlin
// Only after upload completes and no feature needs the local copy.
deleteImportedFormAttachment(attachment)
```

This function deletes only FormX-owned private iOS imports and returns false for external Android
and desktop files. Removing a row from the form does **not** delete the on-disk file: the host
app should explicitly release imported files when they are no longer referenced, including when
an unfinished draft is abandoned. Note that accumulated copies use device storage.

### What to verify on your Mac

```bash
./gradlew :formx-material3:jvmTest
./gradlew :formx-material3:compileKotlinIosSimulatorArm64
./gradlew :formx-material3:compileKotlinIosArm64
./gradlew :samples:catalog:assembleDebug
```

Run an iOS host application with Compose Multiplatform and render the **same**
`FormAttachmentPicker` code. Test selecting PDFs and images, selecting several files over the
limit, canceling, deleting a row, navigating back while the picker is visible, a multi-window
iPad situation, and relaunching the app before upload. Test real iPhone and iOS Simulator;
UIKit behavior and file-provider permissions vary across document providers.
