---
title: Android Workflow Wiring and Artifact Downloads
impact: CRITICAL
tags: github-actions, workflow, artifacts, gh-cli, rest-api, android, gradle
---

# Android Workflow Wiring and Artifact Downloads

Use this workflow to run Android Gradle builds in cloud CI and expose artifact metadata for scripted retrieval.

## Minimum Required Inputs

- Android module: Gradle application module, usually `app`.
- Variant: Gradle variant for build artifacts, usually `Debug` for QA APKs.
- Artifact kind: `apk` or `bundle`.
- Branch strategy: branches for `push` and `pull_request` triggers.
- Retention days: artifact retention period.

## Repo-Compat Checklist

- Confirm `./gradlew` is executable.
- Confirm the target module and Gradle task build locally.
- Confirm the repo's required JDK version.
- Confirm signing requirements for release artifacts.

## Workflow Template (`.github/workflows/android-build.yml`)

```yaml
name: Android Cloud Build

on:
  push:
    branches: [main]
  pull_request:
    branches: [main]
  workflow_dispatch:
    inputs:
      module:
        description: Android app module
        required: true
        default: app
        type: string
      variant:
        description: Android Gradle variant
        required: true
        default: Debug
        type: string
      artifact_kind:
        description: apk or bundle
        required: true
        default: apk
        type: choice
        options: [apk, bundle]
      artifact_retention_days:
        description: Artifact retention days
        required: true
        default: "7"
        type: string

permissions:
  contents: read
  actions: read

env:
  ANDROID_MODULE: app
  ANDROID_VARIANT: Debug
  ARTIFACT_KIND: apk
  ARTIFACT_RETENTION_DAYS: "7"

jobs:
  android:
    name: Android build
    runs-on: ubuntu-latest
    outputs:
      artifact_name: ${{ steps.build.outputs.artifact-name }}
      artifact_id: ${{ steps.build.outputs.artifact-id }}
      artifact_url: ${{ steps.build.outputs.artifact-url }}
    steps:
      - uses: actions/checkout@v4

      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: "17"
          cache: gradle

      - uses: android-actions/setup-android@v3

      - name: Resolve Android inputs
        id: android-inputs
        run: |
          if [[ "${{ github.event_name }}" == "workflow_dispatch" ]]; then
            echo "module=${{ inputs.module }}" >> "$GITHUB_OUTPUT"
            echo "variant=${{ inputs.variant }}" >> "$GITHUB_OUTPUT"
            echo "kind=${{ inputs.artifact_kind }}" >> "$GITHUB_OUTPUT"
            echo "retention=${{ inputs.artifact_retention_days }}" >> "$GITHUB_OUTPUT"
          else
            echo "module=${{ env.ANDROID_MODULE }}" >> "$GITHUB_OUTPUT"
            echo "variant=${{ env.ANDROID_VARIANT }}" >> "$GITHUB_OUTPUT"
            echo "kind=${{ env.ARTIFACT_KIND }}" >> "$GITHUB_OUTPUT"
            echo "retention=${{ env.ARTIFACT_RETENTION_DAYS }}" >> "$GITHUB_OUTPUT"
          fi

      - name: Build Android artifact
        id: build
        uses: ./.github/actions/android-build
        with:
          module: ${{ steps.android-inputs.outputs.module }}
          variant: ${{ steps.android-inputs.outputs.variant }}
          artifact-kind: ${{ steps.android-inputs.outputs.kind }}
          artifact-prefix: android
          artifact-retention-days: ${{ steps.android-inputs.outputs.retention }}

      - name: Publish artifact metadata
        run: |
          {
            echo "## Android Cloud Build Artifact"
            echo ""
            echo "- name=${{ steps.build.outputs.artifact-name }}"
            echo "- id=${{ steps.build.outputs.artifact-id }}"
            echo "- url=${{ steps.build.outputs.artifact-url }}"
          } >> "$GITHUB_STEP_SUMMARY"
```

## Download Artifacts with `gh`

```bash
gh run list --workflow "Android Cloud Build" --limit 10
gh run download <run-id> -n <artifact-name> -D ./artifacts
gh api repos/<owner>/<repo>/actions/runs/<run-id>/artifacts \
  --jq '.artifacts[] | {id, name, size_in_bytes, expired}'
```

## Troubleshooting

| Symptom | Likely Cause | Fix |
|---|---|---|
| `Permission denied: ./gradlew` | Wrapper is not executable | `chmod +x ./gradlew` and commit mode change |
| `Task ':app:assembledebug' not found` | Wrong variant casing | Use Gradle-style casing (`Debug`, `Release`, `StagingDebug`) |
| No artifact found | Output path differs by plugin/module | Confirm `module`, `artifact-kind`, and variant output directory |
| Release artifact cannot install | Signing or bundle-vs-apk mismatch | Build a signed APK for QA installs, or publish AAB through Play/internal track |
