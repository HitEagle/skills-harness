---
name: health-dashboard-voice-agent
description: Product and implementation guidance for the HealthDashboard voice/chat assistant. Use when working on the dashboard voice agent, chatbot entry patterns, dock/orb/dialog behavior, transcript-first UX, assistant prompts/actions, or the shared voice-agent architecture and docs in this repo.
---

# Health Dashboard Voice Agent

Use this skill when a task touches the dashboard assistant as a product surface or architecture topic.

This skill is a map, not the source of truth. Keep the detailed product and architecture rationale in the canonical docs and use this skill to load the right references and checks quickly.

## Canonical references

Read the relevant docs first:

- Architecture and shared boundaries:
  - [`docs/health-dashboard-voice-agent-architecture.md`](../../../docs/health-dashboard-voice-agent-architecture.md)
- Full experience and component blueprint:
  - [`docs/health-dashboard-voice-agent-blueprint.md`](../../../docs/health-dashboard-voice-agent-blueprint.md)
- Dashboard entry hierarchy and sticky-affordance guidance:
  - [`docs/health-dashboard-voice-agent-entrance-blueprint.md`](../../../docs/health-dashboard-voice-agent-entrance-blueprint.md)
- Non-negotiable invariants for this area:
  - [`.agents/rules/health-dashboard-voice-agent-integrity-rule.md`](../../../.agents/rules/health-dashboard-voice-agent-integrity-rule.md)

## Quick workflow

1. Classify the request:
   - entry and discoverability
   - dock/orb/dialog interaction
   - transcript/recording flow
   - orchestration/service architecture
   - assistant copy, prompts, or action shortcuts
2. Load the minimum matching references from the canonical docs above.
3. Load adjacent repo rules only when the task needs them:
   - top-floating Android overlay placement -> [`.agents/rules/android-cutout-overlay-rule.md`](../../../.agents/rules/android-cutout-overlay-rule.md)
   - shared overlay state or navigation transitions -> [`.agents/rules/android-navigation-transition-integrity-rule.md`](../../../.agents/rules/android-navigation-transition-integrity-rule.md)
   - bounded dialog or scroll-driven reveal -> [`.agents/rules/android-scroll-ownership-rule.md`](../../../.agents/rules/android-scroll-ownership-rule.md)
4. Prefer extending the existing voice-agent surfaces and boundaries instead of inventing parallel ones.
5. Verify code and docs still agree before finishing.

## Working rules

- Keep the dashboard voice agent member-aware and health-task-oriented, not generic support-chat oriented.
- Treat the inline dock as the primary dashboard teaching surface unless the docs intentionally change.
- Treat floating orb/pill affordances as secondary recall only.
- Open the real `VoiceAgentDialog` directly from secondary recall affordances instead of layering an extra launcher.
- Preserve the shared-core/platform-adapter/server-authority split unless the architecture doc is updated in the same task.
- If code changes invalidate the docs, update the docs in the same task rather than leaving drift behind.

## Verification

- For UI and interaction work:
  - verify entry hierarchy still matches the entrance blueprint
  - verify dialog visibility suppresses competing floating affordances
  - verify scroll/route behavior keeps shared overlay state coherent
- For architecture work:
  - verify the session hook, platform adapters, and server boundary responsibilities remain explicit
  - verify local draft transcript UX and server-authoritative final answer ownership still match the architecture doc
- For copy/prompt/action work:
  - verify member scope and health-dashboard context remain explicit
  - verify new user-facing copy goes through i18n where applicable
