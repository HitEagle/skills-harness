---
title: Android Gradle Composite Action
impact: HIGH
tags: android, github-actions, gradle, apk, aab, artifact
---

# Android Gradle Composite Action

Composite action template for building native Android Gradle APK/AAB artifacts in GitHub Actions and uploading the resulting artifact.

## Quick Config

1. Create `.github/actions/android-build/action.yml`.
2. Copy the template below.
3. Set `module`, `variant`, and `artifact-kind`.
4. Use action outputs (`artifact-name`, `artifact-id`, `artifact-url`) in downstream jobs.

## Prerequisites

- Linux runner with a supported JDK for the repo.
- Android SDK available through `android-actions/setup-android` or runner defaults.
- Gradle wrapper available and executable.

## Template (`.github/actions/android-build/action.yml`)

```yaml
name: Android Gradle Build
description: Build Android APK/AAB artifacts and upload them

inputs:
  working-directory:
    description: Project root
    required: false
    default: "."
  module:
    description: Gradle app module without leading colon
    required: false
    default: app
  variant:
    description: Build variant in Gradle task casing
    required: false
    default: Debug
  artifact-kind:
    description: apk or bundle
    required: false
    default: apk
  artifact-prefix:
    description: Prefix for artifact naming
    required: false
    default: android
  custom-identifier:
    description: Optional stable identifier (PR number, channel, etc.)
    required: false
  artifact-retention-days:
    description: GitHub artifact retention
    required: false
    default: "7"

outputs:
  artifact-name:
    description: Uploaded artifact name
    value: ${{ steps.names.outputs.artifact_name }}
  artifact-id:
    description: Uploaded artifact id
    value: ${{ steps.upload.outputs.artifact-id }}
  artifact-url:
    description: Uploaded artifact URL
    value: ${{ steps.upload.outputs.artifact-url }}

runs:
  using: composite
  steps:
    - name: Build Android artifact
      id: build
      shell: bash
      working-directory: ${{ inputs.working-directory }}
      run: |
        set -euo pipefail

        MODULE="${{ inputs.module }}"
        VARIANT="${{ inputs.variant }}"
        KIND="${{ inputs.artifact-kind }}"
        VARIANT_LOWER="$(echo "$VARIANT" | tr '[:upper:]' '[:lower:]')"

        if [[ "$KIND" == "bundle" ]]; then
          TASK=":${MODULE}:bundle${VARIANT}"
          OUTPUT_ROOT="${MODULE}/build/outputs/bundle"
          EXT="aab"
        else
          TASK=":${MODULE}:assemble${VARIANT}"
          OUTPUT_ROOT="${MODULE}/build/outputs/apk"
          EXT="apk"
        fi

        ./gradlew "$TASK" --stacktrace

        SEARCH_DIR="$OUTPUT_ROOT"
        if [[ -d "$OUTPUT_ROOT/$VARIANT_LOWER" ]]; then
          SEARCH_DIR="$OUTPUT_ROOT/$VARIANT_LOWER"
        fi

        ARTIFACT_PATH="$(find "$SEARCH_DIR" -type f -name "*.${EXT}" ! -name "*androidTest*" | sort | head -n1 || true)"
        if [[ -z "$ARTIFACT_PATH" ]]; then
          ARTIFACT_PATH="$(find "$OUTPUT_ROOT" -type f -name "*.${EXT}" ! -name "*androidTest*" | sort | head -n1 || true)"
        fi

        if [[ -z "$ARTIFACT_PATH" ]]; then
          echo "No Android ${EXT} artifact found"
          exit 1
        fi

        echo "artifact_path=$ARTIFACT_PATH" >> "$GITHUB_OUTPUT"

    - name: Build artifact name
      id: names
      shell: bash
      run: |
        set -euo pipefail

        IDENTIFIER="${{ inputs.custom-identifier }}"
        if [[ -z "$IDENTIFIER" ]]; then
          if [[ "${{ github.event_name }}" == "pull_request" ]]; then
            IDENTIFIER="pr-${{ github.event.pull_request.number }}"
          else
            IDENTIFIER="${GITHUB_SHA::7}"
          fi
        fi

        VARIANT="$(echo "${{ inputs.variant }}" | tr '[:upper:]' '[:lower:]')"
        KIND="${{ inputs.artifact-kind }}"
        NAME="${{ inputs.artifact-prefix }}-${KIND}-${VARIANT}-${IDENTIFIER}"
        echo "artifact_name=$NAME" >> "$GITHUB_OUTPUT"

    - name: Upload artifact
      id: upload
      uses: actions/upload-artifact@v4
      with:
        name: ${{ steps.names.outputs.artifact_name }}
        path: ${{ steps.build.outputs.artifact_path }}
        if-no-files-found: error
        retention-days: ${{ inputs.artifact-retention-days }}
```

## Common Pitfalls

- Lowercase `variant` values causing wrong Gradle task names.
- Missing JDK or Android SDK setup in the caller workflow.
- Hardcoding module name to `app` when the Android application module differs.
- Trying to upload unsigned release artifacts as installable QA APKs without confirming signing strategy.
