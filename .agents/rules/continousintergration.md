---
trigger: always_on
---

- always keep my Android project healthy as a git project
- add necessary generated, local, secret, or machine-specific files to `.gitignore`
- keep a local staged-file quality gate in the repo; `ktlint` / `detekt` / `Spotless` plus focused Gradle checks are the preferred Android implementation when supported
- keep CI quality gates authoritative by rerunning lint, formatting, tests, and targeted build checks before release stages
- decide whether Android `versionCode` / `versionName` should increase when user-facing features or release-worthy behavior changes land
- decide whether to create a git commit when feature work is complete and verified
- either update commit message or Android version metadata; the message should contain concise and important feature info, written in English & Chinese
