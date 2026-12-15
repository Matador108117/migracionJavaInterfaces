<!--
Sync Impact Report
Version change: unversioned template → 1.0.0 (initial adoption; not a semantic
  bump of an existing version).
Modified principles: template placeholders → five concrete migration principles;
  no previously adopted principle titles existed.
Added sections: Target Platform and Migration Boundaries; Gated Migration Workflow;
  substantive Governance rules.
Removed sections: none.
Template and guidance sync:
- ✅ `.specify/templates/spec-template.md` inspected; no conflicting mandatory
  sections identified. Not modified because scope permits only this constitution.
- ⚠ `.specify/templates/plan-template.md` has a generic Constitution Check
  placeholder; not updated due the file-scope restriction.
- ⚠ `.specify/templates/tasks-template.md` says tests are optional unless
  explicitly requested, conflicting with mandatory baseline characterization
  tests; not updated due the file-scope restriction.
- ⚠ `.specify/templates/commands/` does not exist; command files could not be
  reviewed.
- ⚠ `README.md` and `AGENTS.md` reference `docs/migration/MASTER_PLAN.md` and
  `docs/migration/CHANGELOG_POLICY.md`; actual files are under `docs/`. Not
  corrected due the file-scope restriction.
Deferred: TODO(RATIFICATION_DATE) — original adoption date is unknown.
Input limitation: the requested “Pasted text #1” was not present in the
  conversation or workspace; its contents were not inferred or invented.
-->

# Java 17 Migration Constitution

## Core Principles

### I. Preserve Observable Behavior

Migration changes MUST preserve existing externally observable behavior.
Business logic, SQL and schema, user interface, messages, navigation,
permissions, sessions, transactions, and datasource semantics MUST NOT change
as part of platform migration. Any proposed behavior change requires separate,
explicit approval and scope; it MUST NOT be smuggled into a compatibility
change. This constraint protects users and existing integrations from
regressions unrelated to the platform upgrade.

### II. Pin and Verify Platform Compatibility

The target is Java SE/JDK 17, Jakarta EE 10 (API 10.0.0 provided by the
container), GlassFish 7.1.1, Faces 4.0, Servlet 6.0, CDI 4.0, Tags 3.0,
pgJDBC 42.7.15, and Maven 3.10.3 producing a WAR. PostgreSQL compatibility
with pgJDBC 42.7.15 MUST be confirmed against the actual database version
before adoption. Container-provided Jakarta platform APIs MUST NOT be packaged
as duplicate implementations in the WAR. Dependency and API changes MUST be
limited to those required by the approved migration; speculative upgrades or
unrelated API migrations are prohibited. These checks reduce runtime conflicts
and keep the migration reproducible.

### III. Establish a Characterized Baseline

Before migration changes, the team MUST establish characterization tests for
the original application and record their results. The tests MUST cover
observable workflows and behavior in scope for the migration and provide a
comparison point for the migrated application. If the original application
cannot be run to establish that baseline, migration work MUST stop until an
alternative baseline is explicitly approved and documented. Baseline evidence
is mandatory, not an optional task.

### IV. Migrate Incrementally Behind Gates

Work MUST follow an incremental, explicitly gated phase sequence. Every phase
MUST have stated entry criteria, verifiable exit criteria, and recorded
validation results. A phase MUST stop when its gate fails; unresolved failures
MUST be documented rather than waived silently. Execution MUST stop after the
requested phase. The next phase MUST NOT begin without a separate explicit
request or approval. This limits the scope and impact of migration failures.

### V. Keep Changes Traceable and Reviewable

Migration changes MUST be minimal, attributable to an approved phase, and
reviewable against the characterized baseline and target constraints.
Migration-related commits MUST use Conventional Commits and update
`CHANGELOG.md` in the same commit, in accordance with the repository's
changelog policy. A change that does not satisfy its phase gate MUST NOT be
represented as complete. These practices preserve an auditable record of
decisions, validation, and released changes.

## Target Platform and Migration Boundaries

- The application is migrating from Java 6, Java EE 6, and the Ant/NetBeans
  build environment to Java 17, Jakarta EE 10, and GlassFish 7.1.1.
- The deliverable is a Maven-built WAR. Jakarta EE APIs supplied by GlassFish
  MUST use provided scope and MUST NOT be duplicated in the WAR.
- The required platform versions are Java SE/JDK 17; Jakarta EE API 10.0.0;
  GlassFish 7.1.1; Faces 4.0; Servlet 6.0; CDI 4.0; Tags 3.0; pgJDBC 42.7.15;
  and Maven 3.10.3.
- Before finalizing pgJDBC 42.7.15, the actual PostgreSQL version and driver
  compatibility MUST be verified and recorded. If compatibility is not
  confirmed, the dependency decision is blocked pending evidence and approval.
- Migration scope excludes changes to business rules, SQL/schema, UI, text or
  messages, navigation, permissions, sessions, transactions, and datasource
  semantics. Necessary compatibility adaptations MUST preserve those contracts.
- No dependency or API migration beyond the stated target is permitted without
  explicit approval and a documented compatibility rationale.j

## Post-Migration Evolution Policy

The project is expected to evolve beyond the Java 17 and Jakarta EE 10 migration.

The behavior-preservation constraints defined in this constitution apply specifically to platform migration work. They MUST NOT be interpreted as a permanent restriction against future functional development.

Once the migration has been formally completed, validated, and approved by the project maintainer:

* New features, business rules, improvements, and functional changes MAY be developed.
* Each new feature MUST have an independently defined specification, implementation plan, tasks, and acceptance criteria.
* Functional changes MUST be explicitly requested or approved by the project maintainer.
* Existing functionality MUST be preserved unless its modification or removal is explicitly included in an approved requirement.
* New functionality MUST include appropriate unit, integration, and regression tests.
* Changes MUST follow the project's architecture, security, documentation, and code quality standards.
* Relevant changes MUST be recorded in CHANGELOG.md.
* Migration constraints MUST NOT be used to reject an independently approved post-migration feature.

Migration work and post-migration feature development MUST remain separate scopes. New features MUST NOT be introduced retroactively into migration phases.

The project maintainer is responsible for approving the transition from migration work to functional evolution.

## Gated Migration Workflow

1. Establish and record the original application's characterization baseline.
   If it cannot be run, stop and obtain approval for a documented alternative.
2. Plan the migration as ordered phases with explicit entry and exit criteria.
   Identify affected behavior, dependencies, and verification evidence before
   changing implementation.
3. Execute only the phase explicitly requested. Run that phase's required
   checks, compare behavior with the baseline, and record pass/fail evidence.
4. If any gate fails, stop the phase, report the failure and its impact, and
   obtain an approved resolution. Do not waive failed checks or proceed to a
   later phase implicitly.
5. Before marking a phase complete, verify target versions, packaging and
   provided-scope rules, behavior preservation, tests, and documentation
   obligations that apply to that phase.
6. For each migration-related commit, use a Conventional Commit message and
   include the corresponding `CHANGELOG.md` update in that same commit.

## Governance

This constitution governs migration planning, implementation, verification, and
review. If another project practice conflicts with it, work MUST stop for
resolution; a template or convenience workflow does not waive these rules.

Amendments require an explicit proposal, rationale, impact assessment on
behavior preservation and in-flight phases, and approval by the project
maintainer before adoption. The constitution change and its Sync Impact Report
MUST be reviewed together. Downstream plans and tasks MUST identify conflicts
with the amended rules; changes to other files remain subject to the applicable
scope and approval.

Versioning follows Semantic Versioning: MAJOR for backward-incompatible
governance or principle removal/redefinition; MINOR for a new principle,
section, or materially expanded requirement; PATCH for clarifications and
non-semantic wording corrections. Initial adoption starts at 1.0.0. Every
amendment MUST update the version, last-amended date, and Sync Impact Report.
The original ratification date MUST be recorded when established and MUST NOT
be guessed.

Each phase plan and review MUST check compliance with all applicable
principles, target constraints, gates, compatibility evidence, test results,
and changelog obligations. Reviewers MUST record exceptions and unresolved
conflicts; exceptions to non-negotiable requirements need an approved
constitution amendment before work proceeds.

**Version**: 1.0.0 | **Ratified**: TODO(RATIFICATION_DATE): original adoption date unknown | **Last Amended**: 2026-12-14
