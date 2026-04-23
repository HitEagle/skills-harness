---
title: Target SDK and Play Policy
impact: HIGH
tags: android, target-sdk, play-policy, permissions
---

# Target SDK and Play Policy

## Quick Pattern

- Read Android behavior changes for every target SDK jump being made.
- Audit runtime permissions, background work, notification permission, foreground services, exact alarms, storage/media access, package visibility, and exported components.
- Update manifests and permission request UX together.
- Treat Play Console SDK warnings, privacy declarations, and blocked SDK versions as release inputs.

## Verification

Run core flows on the target Android API level and one older supported API level. Include notification, background, file/media, login, and health-data flows when touched.
