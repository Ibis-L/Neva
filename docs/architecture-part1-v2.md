# Phone AI Assistant: Part 1 Production Architecture Blueprint (v2)

Revision of the Part 1 spec, 1 December 2026. Purpose: an implementable engineering blueprint for the core skeleton, safety brakes and cloud brain.

- **Maturity legend:** `[P]` production-ready and widely deployed. `[C]` usable, but has caveats or needs verification when versions are pinned. `[E]` experimental or research-grade; do not put on the critical path.
- **Provenance note:** Research references are listed in Section 18. Library behaviours that change between releases (FTS5 under SQLCipher, foreground-service limits, Ktor SSE on POST) are listed in the Section 19 verification checklist. Confirm them with a spike before locking the design.

---

## 1. Verdict and what changed from v1

v1 is a sound skeleton: clean module graph, durable plan state machine, risk tiers, audit log, kill switch. It falls short of production grade in eight places, each fixed in this revision.

| # | v1 weakness | v2 fix |
| :--- | :--- | :--- |
| 1 | The Replanner and Planner could read fetched web text, so injected text could steer the plan. | Plan-then-execute with a quarantined reader: the planner never sees untrusted content (sections 3, 4). |
| 2 | One task-level taint flag over-taints every task and under-protects individual calls. | Per-value labels (trust, sensitivity, provenance) propagated through a value store; policy runs on argument labels (sections 5, 6). |
| 3 | `web.fetch` treated as harmless `READ`. | Egress is a tool property. A URL can carry stolen data in its path or query, so fetch is an egress channel (section 6). |
| 4 | Crash recovery could replay a side effect that already happened. | Write-ahead intent, idempotency classes, a `reconcile()` probe and a `NEEDS_RECONCILIATION` state (section 7). |
| 5 | Approvals were not durable or bound to what was approved. | Approval tokens bound to an args hash, with expiry and notification (section 7). |
| 6 | A hash chain detects edits but not tail truncation. | Keystore-keyed HMAC checkpoints and an external head anchor (section 8). |
| 7 | `EncryptedSharedPreferences` is deprecated. | Tink AEAD with a Keystore-wrapped keyset (section 15). |
| 8 | Kill switch latency and FTS5 support were asserted, not specified. | Cancellation contract on every tool with a test; FTS5 created via raw SQL migration (sections 5, 9). |

---

## 2. Requirements and threat model

### 2.1 Non-functional targets (to be validated on a mid-tier device)
- **Cold start to usable chat:** 1.5 s p50
- **Plan persisted (single transaction):** 20 ms p95
- **Step state transition (transaction):** 10 ms p95
- **Kill switch to all task coroutines cancelled:** 100 ms p95; sockets closed within 250 ms
- **Audit chain verify, 100k entries:** 3 s on a background thread
- **After process death: resume or show a decision:** 2 s from next launch
- **Security overhead in LLM cost:** at most one extra small-model call per untrusted read
- **Idle power:** no assistant wakeups when no task or reminder is pending

### 2.2 Threat model
- **T1:** Indirect prompt injection in fetched pages or notifications → Planner isolation, quarantined reader, label-based policy, sanitized rendering
- **T2:** Data exfiltration through egress arguments → Egress rules on argument labels; renderer strips remote images and links
- **T3:** Model error: wrong or hallucinated arguments → JSON-schema validation, verifiers, approvals for irreversible actions
- **T4:** Process death in the middle of a side effect → Write-ahead intent, idempotency keys, reconcile (section 7)
- **T5:** Device theft, adb pull, cloud backup extraction → SQLCipher with a Keystore-wrapped key, `allowBackup=false`, data-extraction rules
- **T6:** Other apps on the device → No exported components except the launcher, immutable `PendingIntent`s, no custom broadcasts
- **T7:** Network adversary or curious provider → TLS only (cleartext disabled), data minimization, PII redactor, provider retention settings
- **T8:** Audit tampering → Hash chain plus signed checkpoints
- **T9:** Runaway loops or cost → Per-task budgets: tool calls, wall time, tokens, currency

Out of scope for Part 1: rooted or compromised OS, a malicious device owner, and attacks on the model provider.

---

## 3. Core Architecture & Implementation Notes

1. **Orchestration (`C`):** PEVR + plan-then-execute + quarantined reader. Control flow cannot be altered by untrusted content.
2. **Database:** Room + SQLCipher + FTS5 via raw SQL in `RoomDatabase.Callback` and migrations.
3. **Networking:** Ktor client (OkHttp engine) with manual line-by-line SSE parsing on POST.
4. **Background execution:** App-scoped `TaskSupervisor`, promoted to expedited `WorkManager` job if backgrounded mid-task.
5. **DI & Serialization:** Hilt + `kotlinx.serialization` with explicit `schemaVersion`.
6. **Cloud Privacy Enforcement:** `ModelRouter` / `BudgetTracker` must enforce the `exclude PRIVATE from cloud calls` toggle across all `ModelRole`s (`PLANNER`, `READER`, `RENDERER`), not only tool egress.
7. **Replanner Idempotency:** Replanned steps insert new `plan_steps` rows with fresh `id` and `idempotency_key` values rather than mutating failed rows in place.
