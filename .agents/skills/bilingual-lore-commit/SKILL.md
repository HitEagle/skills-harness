---
name: bilingual-lore-commit
description: Generate bilingual English and Chinese git commit messages and perform the commit for verified repository changes. Use when implementation, refactor, cleanup, or bug-fix work in this repo is complete and should be committed with the repo's Lore protocol, especially when the commit message must be concise, why-first, and bilingual.
---

# Bilingual Lore Commit

## Workflow

1. Confirm a commit is appropriate.
   - Run `git status --short`.
   - Stop if there are no relevant changes to commit.
   - If unrelated changes exist, stage only the files owned by the completed task. Never sweep unrelated edits into the commit.
   - Do not amend or rewrite history unless the user explicitly asks.
2. Read the actual change.
   - Inspect `git diff --stat` plus the relevant file diffs.
   - Reuse verification evidence already gathered for the task.
   - Infer the change type: `Feature`, `Fix`, `Refactor`, `Chore`, `Docs`, or `Test`.
3. Write a bilingual Lore commit message.
   - Make the subject line why-first, not file-inventory-first.
   - Use this subject format:
     - `[Type] <English intent line> | [类型] <中文意图行>`
   - Add two short body lines when context matters:
     - `EN: <brief narrative context>`
     - `ZH: <简短中文背景>`
   - Add Lore trailers after a blank line.
   - Keep trailer keys in English for git-native compatibility.
   - Values may stay English-only or use `English | 中文` when the extra Chinese context is useful.
   - Prefer including `Confidence`, `Scope-risk`, `Reversibility`, and `Tested`.
   - Add `Constraint`, `Rejected`, `Directive`, and `Not-tested` when they materially help future readers.
4. Commit safely.
   - Stage explicit paths instead of using a blind `git add .` when the worktree is mixed.
   - Prefer writing the full message to a temporary file and using `git commit -F <file>` for multiline Lore messages.
   - If the change is not verified yet, verify first and commit second.
5. Report the result.
   - In the final response, include the final subject line and the commit hash.
   - Mention any notable `Not-tested` gaps.

## Message Template

```text
[Fix] Prevent stale saving state after screen return | [修复] 防止页面返回后保存状态残留

EN: Reset the transient save flag on focus so reopened flows return to an idle CTA instead of inheriting stale in-flight UI state.
ZH: 在页面重新聚焦时重置临时保存状态，避免重新进入流程后 CTA 继续显示过期的加载状态。

Constraint: Screen may stay mounted between navigations | 页面在导航切换后可能保持挂载
Confidence: high
Scope-risk: narrow
Reversibility: clean
Directive: Keep transient action flags scoped to their owning async flow | 临时动作状态必须继续由各自异步流程独立持有
Tested: Relevant automated tests for the edited area | 已运行修改区域相关自动化测试
Not-tested: Manual device pass | 未做真机手测
```

## Guardrails

- Never commit unrelated user changes.
- Never fabricate verification. If testing was skipped or failed, say so in `Not-tested`.
- Keep the bilingual subject aligned semantically. The Chinese half should translate the English intent, not introduce a different claim.
- Favor concise commit bodies. If the subject and trailers fully explain the change, keep the body minimal.
