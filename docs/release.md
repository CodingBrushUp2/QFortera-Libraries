# Release gates — 0.1.0-alpha.1

This repository is a source preview. No release tag or registry artifact is implied.

1. Confirm publication rights, employer policy, dependency and plugin licenses and package identifiers; never copy private repository history.
2. Run Java smoke on JDK 17 and 21 and Maven clean verify. Run .NET build, contract smoke and pack. Test external consumers against the exact JAR and nupkg.
3. Review threat model and security reporting settings. Resolve any failed test or packaging issue before release.
4. Verify Maven namespace and NuGet ownership. Complete Maven SCM, developer, source/Javadoc and signing metadata and NuGet repository/project metadata as applicable. Never commit credentials or signing keys.
5. Produce versioned checksums and verified release artifacts. Publish only through owner-approved accounts.
6. Review website article examples and links against released artifacts before launch.

No paid or hosted CI is configured.
