# Gradle Dependency Verification

Gradle verifies Maven Central artifacts with trusted PGP keys or reviewed SHA-256 checksums. Unsigned Google Maven artifacts are accepted only for groups pinned to `google()` in `build-settings`.

## Routine dependency updates

No verification files should change when the new artifacts are signed by an already trusted publisher key. If verification fails, do not bypass it or add a broad trust rule.

## Adding a dependency or signing key

1. Review the dependency and confirm the expected publisher and repository.
2. Temporarily change `<key-servers enabled="false"/>` to `true` in `verification-metadata.xml`.
3. Bootstrap the dependency graph:

   ```shell
   ./gradlew resolveAllDependencies \
     --no-configuration-cache \
     --refresh-keys \
     --write-verification-metadata pgp,sha256 \
     --export-keys
   ```

4. Run the real Gradle task that originally failed. The bootstrap task is best-effort and cannot discover every detached, IDE, host-specific, or publication-only configuration.
5. Restore `<key-servers enabled="false"/>`.
6. Review the complete diff:
   - Verify new key fingerprints against an independent publisher source or established signature history.
   - Scope each key to the narrowest appropriate Maven group. Do not remove generated artifact/version restrictions without confirming that the key controls the whole group.
   - Independently verify checksums for unsigned executable artifacts and record the review in the `origin` attribute.
   - Confirm that no broad `<trusted-artifacts>` rule was introduced.

CI must remain able to verify dependencies without contacting a keyserver.
