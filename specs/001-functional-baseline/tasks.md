# Tasks: Establish Functional Baseline (MIG-00)

**Inputs**: `specs/001-functional-baseline/spec.md`, `plan.md`, `research.md`, `data-model.md`, `quickstart.md`, `contracts/ui-flows.md`, and `checklists/requirements.md`.

**Scope**: This task plan covers the documentation and preparation work for MIG-00, followed by future, explicitly gated baseline execution. Task-generation itself does not create the referenced baseline artifacts, inspect or modify application files, run the application, execute characterization, alter database state, or change `CHANGELOG.md`.

**Evidence status**: No runtime characterization has been performed. All tasks are unchecked. Source-derived observations must be labeled as such; they are not runtime passes. Every future execution task is blocked until the approved non-production environment and disposable-data/reset procedure are recorded.

**Tests**: No application test code is requested or to be added/run in this documentation-only phase. The required future runtime characterization is manual evidence work and is a MIG-00 pass gate, not a claim that tests have already passed.

## Phase 1: Setup

**Purpose**: Establish the baseline record structure and protect evidence before documenting or executing flows.

- [x] T001 [P] Create `specs/001-functional-baseline/baseline/README.md` with MIG-00 scope, documentation-only limits, source/runtime distinction, and provenance: record `25f69b6` as the MIG-00 spec/plan commit, and keep the `1aadc2b19f9cfa44bba27a3a6ebd3031c8d26d00` hash stated in `data-model.md` separately labeled as an unverified application-baseline reference until verified; check the commit identities with `git show --no-patch --format='%H %s' 25f69b6` and `git show --no-patch --format='%H %s' 1aadc2b19f9cfa44bba27a3a6ebd3031c8d26d00`.
- [x] T002 [P] Define sanitized evidence naming, storage, and redaction rules in `specs/001-functional-baseline/baseline/evidence/README.md`; prohibit credentials, personal data, production data, and unsanitized logs or screenshots.
- [x] T003 [P] Create the reusable case-record template at `specs/001-functional-baseline/baseline/case-record-template.md` with case ID, source references, role/session, preconditions, steps, observations to verify, test data, reset/cleanup, environment, date, status, evidence location, and limitations.

## Phase 2: Foundational

**Purpose**: Define statuses and stop conditions used by all user-story work. Complete this before the story phases.

- [x] T004 Define source/runtime status labels and the environment-approval, data-safety, and stop-on-difference gates in `specs/001-functional-baseline/baseline/gate-checklist.md`; require `passed`, `failed`, `unverified`, or `blocked` outcomes and prohibit inferring runtime passes from source inspection.

**Checkpoint**: The record structure and gates are ready. No application or runtime work is authorized by this checkpoint.

## Phase 3: User Story 1 — Review existing user journeys (Priority: P1) — MVP

**Goal**: Produce a complete source-grounded inventory of views, actions, and destinations without representing source observations as executed behavior.

**Independent test**: A reviewer can account for all 16 checked-in XHTML files, find the source path and classification for each, and trace every identified form, navigation action, and role-dependent control to a case or explicit uncertainty/blocker. No item is represented as runtime-confirmed without execution evidence.

- [x] T005 [P] [US1] **[SOURCE-DERIVED]** Inventory and classify all 16 XHTML views as reachable, duplicated/alternate, orphaned, or unresolved in `specs/001-functional-baseline/baseline/source-inventory.md`, using `proyectoUII/web/**/*.xhtml` and recording each repository path and source evidence; validate statically with `rg --files proyectoUII/web -g '*.xhtml' | sort`.
- [x] T006 [P] [US1] **[SOURCE-DERIVED]** Map source-indicated handlers, roles/session state, validators, build/runtime descriptors, and SQL/data operations to their paths in `specs/001-functional-baseline/baseline/source-evidence-map.md`, inspecting `proyectoUII/src/java/`, `proyectoUII/web/WEB-INF/web.xml`, `proyectoUII/build.xml`, `script/creacion.sql`, and `script/llenado.sql`; label all findings as source-derived and validate references with targeted `rg -n` searches over those paths.
- [x] T007 [US1] **[SOURCE-DERIVED]** Consolidate every view form, link, destination, role-dependent action, and handler into a case ID or unresolved/blocker entry in `specs/001-functional-baseline/baseline/source-journey-matrix.md`; explicitly retain the registration destination, client purchase controls, alternate catalog views, and access-filter mapping as unverified where source evidence does not establish their outcome; statically cross-check with `rg -n 'h:form|h:command|h:link|h:outputLink|action=|outcome=' proyectoUII/web -g '*.xhtml'`.

**Checkpoint**: P1 source inventory is reviewable and complete; it does not establish runtime reachability or pass MIG-00.

## Phase 4: User Story 2 — Characterize role-based and data-backed flows (Priority: P2)

**Goal**: Obtain environment approval, then plan and execute repeatable cases for the in-scope user journeys using a safe non-production dataset.

**Independent test**: For each source-indicated in-scope flow, a reviewer can find its approved environment, preconditions, role, steps, observations to verify, test-data/reset requirements, outcome, and evidence; missing approval or unresolved behavior remains blocked/unverified.

- [ ] T008 [US2] **[BLOCKED — ORIGINAL BASELINE NOT ESTABLISHED]** SDKMAN, Java 17, and `/home/matador1081/apps/glassfish7/` are identified, and PostgreSQL 18.7 tooling plus the `migradbfinal`/`migradb` identifiers were reported, but exact original JDK/server baseline, datasource/TLS/connection configuration, disposable deployed state, snapshot, restoration procedure, and post-restoration verification remain unverified. Require evidence that the disposable database snapshot was created, identify the snapshot location and date, and do not assume or document an unconfirmed database tool, engine, or environment; if any required approval or safety prerequisite is unavailable, record the blocker there and stop before execution.
- [ ] T009 [US2] **[FUTURE PREPARATION; AFTER T008 APPROVAL]** Build the case matrix in `specs/001-functional-baseline/baseline/characterization-cases.md` from `spec.md`, `quickstart.md`, and `contracts/ui-flows.md`, covering anonymous navigation, login success/failure/error, logout/session/access, catalog and alternate-view reachability, article add/edit/retire, validators, client controls, registration, and the access filter only where demonstrable; use `case-record-template.md` and do not invent expected outcomes.
- [ ] T010 [US2] **[FUTURE PREPARATION; AFTER T009]** Write the execution runbook in `specs/001-functional-baseline/baseline/characterization-runbook.md`, including preflight approval checks, case order, exact commands or procedures copied from the approved environment record, safe test-data setup/reset, snapshot creation evidence, restoration procedure, post-restoration verification, observation capture, and stop-on-failure/difference instructions; do not assume or supply unconfirmed database tools, engine features, or environment commands.
- [ ] T011 [US2] **[FUTURE RUNTIME EXECUTION — BLOCKED UNTIL T008 APPROVAL AND T010]** Execute each required case from `specs/001-functional-baseline/baseline/characterization-cases.md` only in the approved non-production environment and record dated outcomes in `specs/001-functional-baseline/baseline/evidence/case-results.md`; include visible messages/destinations, role and session effects, validation, and observed data effects, execute the documented restoration procedure after writes, verify the restored state against the snapshot, reset disposable data after writes, and mark unavailable or uncertain cases `blocked`/`unverified` rather than pass. Record snapshot creation, restoration execution, and restored-state verification as separate dated evidence entries. No execution is part of the task-generation gate.

**Checkpoint**: P2 requires an approved environment and actual case execution. Source review or a written runbook alone is not runtime characterization.

## Phase 5: User Story 3 — Establish auditable baseline evidence (Priority: P3)

**Goal**: Preserve sanitized, traceable evidence and make blockers and limitations visible to an independent reviewer.

**Independent test**: A reviewer who did not run the cases can trace every result to its case, date, approved environment, and sanitized evidence, and can distinguish failures, unknowns, and blocked flows from passes.

- [ ] T012 [US3] **[FUTURE EVIDENCE CAPTURE; AFTER T011]** Store sanitized, case-linked screenshots/log excerpts or written observations under `specs/001-functional-baseline/baseline/evidence/` and reference each artifact from `specs/001-functional-baseline/baseline/evidence/case-results.md`; include separate evidence for snapshot creation, restoration execution, and restored-state verification, with no assumptions about tools or environments beyond the approved record; exclude secrets, credentials, personal data, and production data.
- [ ] T013 [US3] **[FUTURE BLOCKER REVIEW; AFTER T012]** Reconcile each failed, blocked, unverified, contradictory, or inaccessible flow in `specs/001-functional-baseline/baseline/blockers.md`, with impact, missing evidence, safe next action, and approval needed; treat any behavior difference as a blocker and do not repair application behavior in MIG-00.
- [ ] T014 [US3] **[FUTURE EVIDENCE AUDIT; AFTER T012 AND T013]** Create `specs/001-functional-baseline/baseline/evidence/index.md` linking every required case to its result and sanitized artifact or explicit blocker, confirming environment/date metadata, snapshot/restore/restored-state evidence, and that no sensitive values are present.

**Checkpoint**: Evidence is auditable, but the phase remains blocked if required flows lack approved-environment execution evidence or have unresolved differences.

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Review completeness and make the MIG-00 exit decision without starting MIG-01.

- [ ] T015 Review `specs/001-functional-baseline/baseline/README.md`, `source-inventory.md`, `source-evidence-map.md`, `source-journey-matrix.md`, `characterization-cases.md`, `evidence/case-results.md`, `blockers.md`, and `evidence/index.md` for path accuracy, source/runtime labeling, required-flow coverage, and secret/PII leakage; record any corrections in the relevant baseline document and do not modify application files or `CHANGELOG.md`.
- [ ] T016 Conduct the final acceptance review in `specs/001-functional-baseline/baseline/acceptance-review.md` against SC-001–SC-005 and `checklists/requirements.md`; report pass only if every required in-scope flow was executed and recorded in the approved non-production environment with auditable evidence, snapshot creation, restoration execution, restored-state verification, and no unapproved behavior difference, otherwise report blocked with outstanding items. Record explicitly that **MIG-01 must not start** until MIG-00 passes and a separate explicit request/approval authorizes the next phase.

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: T001–T003 have no prerequisites and can be prepared in parallel.
- **Foundational (Phase 2)**: T004 follows the record setup and defines gates for every story.
- **User Story 1 (P1)**: T005 and T006 can proceed in parallel after T004; T007 depends on both inventories.
- **User Story 2 (P2)**: T008 follows the completed P1 source inventory. T009 requires recorded environment approval; T010 follows T009; T011 requires T008 approval and T010. If approval is absent, T011 remains blocked.
- **User Story 3 (P3)**: T012 follows actual T011 execution; T013 follows evidence capture; T014 depends on T012 and T013.
- **Polish/acceptance**: T015 follows evidence and blocker review; T016 is the final gate and explicitly prohibits starting MIG-01 without a MIG-00 pass and separate approval.

### Dependency Graph

```text
(T001 || T002 || T003) ─> T004 ─> (T005 || T006) ─> T007 ─> T008
T008 ─> T009 ─> T010 ─> T011 ─> T012 ─> T013 ─> T014 ─> T015 ─> T016
```

T011 is a future task and remains blocked until T008 documents actual human approval and all non-production data-safety prerequisites. If the approval gate fails, record the blocker and stop; do not simulate evidence or mark a dependent task complete.

### Parallel Opportunities

- **Setup**: T001, T002, and T003 write distinct files and can be prepared independently.
- **P1 source inventory**: T005 (XHTML inventory) and T006 (Java/configuration/SQL evidence map) write separate files and can proceed in parallel after the foundational gate.
- No runtime characterization, evidence capture, blocker closure, or acceptance task is parallelizable with its prerequisites incomplete.

## MVP Scope and Implementation Strategy

**MVP (P1)**: Complete Setup, Foundational, and User Story 1 only: produce the source-grounded view inventory, source evidence map, and journey matrix. This provides a reviewable source baseline but **does not pass MIG-00** and does not authorize MIG-01.

**Incremental strategy**:

1. Prepare the documentation and status/safety gates (T001–T004).
2. Complete and review P1 source-derived inventories (T005–T007); preserve unresolved items as blockers.
3. Obtain human approval for the non-production environment and disposable data (T008). Stop if not approved.
4. Prepare cases and runbook (T009–T010), then execute only in the approved environment (T011).
5. Capture sanitized evidence, review blockers, and index all results (T012–T014).
6. Audit scope and evidence, then make the final MIG-00 acceptance decision (T015–T016). Do not begin MIG-01 in this workflow.

**Execution boundary**: This plan does not authorize application/build/dependency/SQL/database/view/configuration/test changes, application startup, deployment, or runtime characterization during task generation. Future runtime tasks remain gated as stated above. No commit or changelog update is part of this documentation-only MIG-00 task set.

## Report Summary

- **Total tasks**: 16.
- **By phase**: Setup 3; Foundational 1; P1 3; P2 4; P3 3; Polish/acceptance 2.
- **By user story**: US1/P1 3; US2/P2 4; US3/P3 3.
- **Parallel opportunities**: T001–T003; then T005 and T006 after T004.
- **Independent acceptance criteria**:
  - **US1/P1**: All 16 XHTML views classified with source paths; every identified action maps to a case or explicit unresolved/blocker; no source-only claim is runtime-confirmed.
  - **US2/P2**: Each source-indicated flow has an approved environment, reproducible case steps, safe data/reset requirements, and an executed outcome; absent approval or execution is blocked/unverified.
  - **US3/P3**: Each outcome is dated, traceable to sanitized evidence and environment details, and limitations/blockers are recorded for independent review.
- **MVP**: P1 source inventory only; runtime characterization remains mandatory for MIG-00 pass.
- **Format validation**: All 16 task lines use the required unchecked checkbox, sequential TaskID, `[P]` only for independent work, a story label only in user-story phases, and an explicit repository path. No task is marked complete.
- **MIG-01 boundary**: Explicitly recorded as prohibited until MIG-00 passes and separate authorization is given.
