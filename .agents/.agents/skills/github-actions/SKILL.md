---
name: github-actions
description: GitHub Actions workflow patterns for native Android Gradle builds, emulator-test jobs, downloadable APK/AAB artifacts, and artifact retrieval via gh CLI or GitHub API. Use when setting up Android CI build pipelines or downloading Android build artifacts.
license: MIT
metadata:
  tags: github-actions, github, ci, android, gradle, emulator, apk, aab, artifacts, gh-cli
---

# GitHub Actions Android Build Artifacts

## Overview

Reusable GitHub Actions patterns to build native Android APK/AAB artifacts in cloud CI, optionally run emulator tests, and publish artifacts retrievable via `gh` CLI or GitHub API.

## When to Apply

Use this skill when:

- Creating CI workflows that build Android Gradle artifacts.
- Uploading debug APK, release APK, or AAB artifacts from PRs or manual dispatch runs.
- Replacing local-only Android builds with downloadable CI artifacts.
- Needing stable artifact IDs/names for scripted retrieval with `gh` or REST API.

## Quick Reference

1. Add the composite Android action from [gha-android-composite-action.md][gha-android-composite-action].
2. Wire it into `.github/workflows/android-build.yml` from [gha-workflow-and-downloads.md][gha-workflow-and-downloads].
3. Upload with `actions/upload-artifact@v4` and capture `artifact-id` output.
4. Download with `gh run download` or `GET /repos/{owner}/{repo}/actions/artifacts/{artifact_id}/{archive_format}`.

## References

| File | Description |
|---|---|
| [gha-android-composite-action.md][gha-android-composite-action] | Composite `action.yml` for Android Gradle APK/AAB builds and artifact upload |
| [gha-workflow-and-downloads.md][gha-workflow-and-downloads] | End-to-end workflow wiring plus `gh` and REST download commands |

## Problem -> Skill Mapping

| Problem | Start With |
|---|---|
| Need CI Android APK/AAB artifact | [gha-android-composite-action.md][gha-android-composite-action] |
| Need Android workflow trigger and artifact summary | [gha-workflow-and-downloads.md][gha-workflow-and-downloads] |
| Need scripted artifact download | [gha-workflow-and-downloads.md][gha-workflow-and-downloads] |

[gha-android-composite-action]: references/gha-android-composite-action.md
[gha-workflow-and-downloads]: references/gha-workflow-and-downloads.md
