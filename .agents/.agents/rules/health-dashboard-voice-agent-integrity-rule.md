---
trigger: health_dashboard_voice_agent_integrity
---

# Health Dashboard Voice Agent Integrity Rule

Apply this rule when a change touches the HealthDashboard voice/chat assistant, including the dock, orb, dialog, prompt launcher, transcript flow, action shortcuts, or shared voice-agent orchestration.

## Canonical sources

Treat these docs as the source of truth for product and architecture intent:

- [`docs/health-dashboard-voice-agent-architecture.md`](../../docs/health-dashboard-voice-agent-architecture.md)
- [`docs/health-dashboard-voice-agent-blueprint.md`](../../docs/health-dashboard-voice-agent-blueprint.md)
- [`docs/health-dashboard-voice-agent-entrance-blueprint.md`](../../docs/health-dashboard-voice-agent-entrance-blueprint.md)

Do not duplicate those documents into code comments, rules, or skills. Point to them and keep them updated when intent changes.

## Why this rule exists

This rule prevents regressions like:

- replacing the dashboard teaching dock with a generic sticky chatbot bubble
- adding a second intermediate launcher instead of opening the real voice dialog directly
- mixing local transcript UX, server transcript authority, and platform-specific audio logic into one fragile component
- changing the voice-agent behavior in code without updating the architecture and blueprint docs that future edits depend on

## Non-negotiable rules

1. The inline dashboard dock remains the primary onboarding and discovery surface unless the canonical docs are intentionally changed.
2. Floating orb, bubble, or pill affordances are secondary re-entry surfaces only. They must not become the dominant first-time entry on this screen.
3. Secondary recall affordances should open the real `VoiceAgentDialog` directly. Do not add extra intermediate launcher layers unless the canonical docs are updated first.
4. Keep voice-agent visibility ownership explicit:
   - dialog state suppresses competing floating voice-agent affordances
   - scroll-driven recall UI stays secondary to in-flow content
   - shared overlays must not drift out of sync across route changes or mounted screens
5. Preserve the shared-core/platform-adapter/server-authority boundary unless the architecture doc is updated in the same change:
   - shared orchestration in hooks/services
   - platform adapters for capture and low-latency transcript
   - authoritative transcript and answer on the server boundary
6. Member context must stay scoped to the active member. Do not let assistant copy, prompts, or actions silently drift into generic support-bot behavior.
7. If a change alters voice-agent product behavior, architecture, or entry hierarchy, update the matching docs in the same task or explicitly explain why the docs still remain correct.

## Implementation guardrails

- Read the canonical docs first, then classify the edit:
  - entry/launcher UX
  - dialog/composer interaction
  - transcript/recording flow
  - orchestration/service architecture
- For entry and floating affordance work, also load:
  - [`.agents/rules/android-cutout-overlay-rule.md`](./android-cutout-overlay-rule.md) when the affordance is near the top cutout or status bar
  - [`.agents/rules/android-navigation-transition-integrity-rule.md`](./android-navigation-transition-integrity-rule.md) when shared overlay state or route switching is involved
  - [`.agents/rules/android-scroll-ownership-rule.md`](./android-scroll-ownership-rule.md) when scroll-driven reveal or bounded dialog behavior changes
- Prefer refining existing dock/dialog/session boundaries over introducing parallel voice-agent surfaces or duplicate state machines.
- Keep the health dashboard mental model task-first and member-aware. Avoid patterns that make the assistant read like generic app support.

## Review checklist

1. Does the code still match the canonical architecture and blueprint docs?
2. Is the dock still the primary discovery surface on the dashboard?
3. Is any sticky orb or bubble clearly secondary and non-dominant?
4. Does the secondary affordance open the actual dialog directly?
5. Are dialog, floating affordance, and route/scroll state ownership still explicit?
6. Does the architecture still preserve local-draft UX with server-authoritative transcript and answer boundaries?
7. If product behavior changed, were the relevant docs updated too?

## Repo anchors

- `screens/HealthDashboard.tsx`
- `components/voice/*.tsx`
- `hooks/useVoiceAgentSession.ts`
- `services/voiceAgent/*`
- `docs/health-dashboard-voice-agent-*.md`
