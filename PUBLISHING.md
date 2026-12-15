# Publish to Maven Central

The group is `io.github.ahmadrahahleh91`. Each library module has its own artifact ID and POM description. The version comes from `VERSION_NAME` in [gradle.properties](gradle.properties). Sample apps are outside the Maven release.

## Verify the artifacts

Use macOS with Xcode, JDK 21 and the Android compile SDK listed in the README. A single macOS build produces the Android and Apple variants, along with JVM artifacts where a JVM target is configured.

```bash
verification_repo=$(mktemp -d)
./gradlew --no-configuration-cache -PsignAllPublications=false \
  -Dmaven.repo.local="$verification_repo" publishToMavenLocal
```

The command installs unsigned artifacts in an isolated local Maven repository. To try them in a consumer project, add that directory as a Maven repository during testing.

## Publish through GitHub Actions

Confirm that `io.github.ahmadrahahleh91` is verified in the [Central Portal](https://central.sonatype.com/publishing/namespaces). Generate a [Central Portal user token](https://central.sonatype.org/publish/generate-portal-token/) and ensure the [PGP public signing key is available to Central](https://central.sonatype.org/publish/requirements/gpg/).

Set the repository Actions secrets `CENTRAL_USERNAME`, `CENTRAL_PASSWORD`, `SIGNING_KEY` and `SIGNING_PASSWORD`. The first two values come from the Portal token. Use the ASCII-armored private key for `SIGNING_KEY`, its passphrase for `SIGNING_PASSWORD`, and optionally set `SIGNING_KEY_ID` if a particular signing subkey is needed.

Run **Actions → Release → Run workflow** and select a mode:

- `verify` builds and stages unsigned publications in the runner's local Maven repository.
- `stage` uploads a signed deployment for review in the [Central Portal](https://central.sonatype.com/publishing/deployments).
- `release` uploads a signed deployment and requests automatic publication.

For a signed local release, supply the Gradle properties `mavenCentralUsername`, `mavenCentralPassword`, `signingInMemoryKey` and `signingInMemoryKeyPassword` through `ORG_GRADLE_PROJECT_` environment variables or configure signing with your user-level Gradle properties. Run `./gradlew --no-configuration-cache publishToMavenCentral` to stage or `./gradlew --no-configuration-cache publishAndReleaseToMavenCentral` to publish.

Confirm the Portal deployment status and the published version in Maven Central. Published versions are immutable. The GitHub source repository can stay private. The Maven release, including source JARs, is public.
