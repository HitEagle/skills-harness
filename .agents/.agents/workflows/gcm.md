---
description: Generate a bilingual commit message for the HealthMgmtForParent Android project.
---

# Generate Bilingual Commit Message (gcm)

This workflow automates generation of a concise bilingual commit message and versioning check according to the `continousintergration.md` and `development.md` rules.

## Steps

1. **Check Status**
   - Run `git status` to see what changed.
   - Analyze the changes to identify new features, fixes, or refinements.

2. **Versioning**
   - Determine if Android `versionCode` / `versionName` needs to be incremented.
   - If a version bump is appropriate, update the Gradle version metadata used by this repo.

3. **Staging**
   - Stage all relevant changes only.

4. **Generate Message**
   - Create a commit message in the following format:
     `[Feature/Fix] <English Overview> | <Chinese Overview>`
   - Follow with a concise list of key changes in both EN and ZH when useful.

5. **Commit Command**
   - Provide or run the exact `git commit -m "[Message]"` command depending on the user's request.
