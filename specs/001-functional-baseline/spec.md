# Feature Specification: Establish Functional Baseline

**Feature Branch**: `[001-mig-00-specification]`

**Created**: 2026-12-14

**Status**: Draft

**Input**: User description: "MIG-00: Establish Functional Baseline."

## Clarifications

### Session 2026-12-14

- Q: What is required for MIG-00 to pass? → A: MIG-00 passes only after required in-scope flows are executed and recorded in an approved non-production environment.
- Q: Do Spec Kit planning artifacts require a changelog entry? → A: The creation or modification of MIG-00 planning artifacts (`spec.md`, `plan.md`, `tasks.md`, and checklists) is documentation-internal and does not itself require a `CHANGELOG.md` entry. The general changelog policy continues to apply to relevant technical or functional project changes outside these planning-only artifacts.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Review existing user journeys (Priority: P1)

As a maintainer preparing a behavior-preserving migration, I need a source-grounded inventory of the application's user-visible journeys so that existing behavior is not guessed or accidentally changed.

**Why this priority**: Without an agreed account of current journeys, later migration checks cannot distinguish regressions from pre-existing behavior or incomplete features.

**Independent Test**: A reviewer can take each identified page, form, navigation action, role-dependent control, and persistence operation and find its source evidence and a corresponding baseline case or explicit blocker.

**Acceptance Scenarios**:

1. **Given** the checked-in application source and views, **When** the inventory is reviewed, **Then** every identified page and action is classified as reachable, duplicated/alternate, orphaned, or unresolved, with evidence paths.
2. **Given** a behavior that is visible in source but not confirmed at runtime, **When** it is recorded, **Then** it is labeled unverified and is not presented as established application behavior.

### User Story 2 - Characterize role-based and data-backed flows (Priority: P2)

As a baseline tester, I need repeatable cases for sign-in/out, catalog viewing, administrator article maintenance, client-facing controls, and registration so that the observable behavior and data effects can be compared later.

**Why this priority**: Authentication, access, catalog, and data changes are the central user-visible and persistent flows indicated by the checked-in application.

**Independent Test**: For each source-indicated flow, a reviewer can identify its preconditions, steps, expected observations to confirm, safe test-data requirements, and a result status; gaps are recorded as blockers rather than inferred.

**Acceptance Scenarios**:

1. **Given** the baseline protocol, **When** a tester follows a confirmed flow in an approved non-production environment, **Then** the tester can record its visible result, navigation/session state, and any data effect without relying on undocumented expectations.
2. **Given** a source-indicated action has no confirmed server-side handling or matching destination, **When** the protocol is reviewed, **Then** that action is listed as unresolved and is not described as working.

### User Story 3 - Establish auditable baseline evidence (Priority: P3)

As a migration reviewer, I need environment details, case outcomes, and limitations recorded in a consistent form so that later validation can compare against evidence instead of memory.

**Why this priority**: A repeatable record is necessary for the behavior-preservation gate, but it depends on first identifying the journeys and their verification conditions.

**Independent Test**: A reviewer who did not perform the baseline can locate the environment record, case steps, result status, evidence, and unresolved limitations for every listed case.

**Acceptance Scenarios**:

1. **Given** a baseline run, **When** its record is reviewed, **Then** each case has a dated outcome of passed, failed, unverified, or blocked and the supporting evidence or reason is recorded.
2. **Given** an environment or dependency is unavailable, **When** a case cannot be run, **Then** the exact limitation and the evidence still needed are recorded without claiming a pass.

### Edge Cases

- The working copy contains source and seeded SQL but no confirmed live database state; seed data must not be treated as the current deployed data.
- Multiple or alternate catalog views may expose conflicting journeys or point to missing outcomes; each remains separately identified until runtime behavior is confirmed.
- A page or action may appear in a view but have no matching managed action, filter mapping, or destination in the checked-in application.
- Administrator and client controls may render differently depending on session state; cases must distinguish anonymous, client, and administrator states.
- Database operations that create, modify, or remove records require an approved disposable/non-production data set and documented reset procedure; no production data may be used.
- Credentials, personal information, and other sensitive values must not be copied into baseline evidence.
- If the original application cannot be started with an approved environment, the baseline remains blocked; source inspection alone is not a runtime characterization.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The baseline record MUST inventory all checked-in user-facing views, shared templates, navigation links, forms, and role-dependent actions in scope, and identify their source locations.
- **FR-002**: The baseline record MUST distinguish source-derived observations from behavior confirmed by execution.
- **FR-003**: The baseline protocol MUST include reproducible cases for anonymous navigation, sign-in success and failure, sign-out, session/access behavior, catalog display, administrator article add/edit/retire actions, client-facing catalog controls, and client registration where source evidence indicates those journeys.
- **FR-004**: Each case MUST state its preconditions, user role, steps, expected observations to verify, test-data needs, cleanup/reset needs, result status, and evidence location.
- **FR-005**: The baseline MUST record messages, destinations, role visibility, validation behavior, session effects, and persistent data effects only when directly observed; uncertain behavior MUST remain marked unverified or blocked.
- **FR-006**: The baseline MUST inventory the existing schema and SQL operations relevant to the identified flows without changing SQL, schema, database contents, or connection configuration.
- **FR-007**: The baseline MUST record the exact original execution environment and test conditions when available, including runtime, server, database version/state, and build/run procedure; unavailable values MUST be explicitly marked unverified.
- **FR-008**: Baseline evidence MUST omit credentials and personal data and MUST use only an approved non-production environment for any future test that writes data.
- **FR-009**: This MIG-00 specification workflow MUST remain documentation-only: it MUST NOT modify application source, build configuration, SQL/database state, views, or tests. Creating or updating Spec Kit planning artifacts such as `spec.md`, `plan.md`, `tasks.md`, and checklists does not require a `CHANGELOG.md` entry; relevant technical or functional project changes remain subject to the general changelog policy.
- **FR-010**: Any flow that appears incomplete or contradictory in source MUST be documented as an uncertainty or blocker, not repaired or silently treated as supported behavior.

### Key Entities *(include if data involved)*

- **Baseline case**: A reproducible description of one observable journey, its preconditions, steps, expected observations, evidence, and status.
- **Application role and session state**: The anonymous, client, or administrator context relevant to visibility, navigation, and access.
- **Catalog article**: A catalog item whose displayed attributes, availability, and administrator maintenance behavior may be observable.
- **Baseline environment**: The original application runtime, server, database version/state, build procedure, and test-data/reset conditions.
- **Evidence record**: A dated observation or artifact supporting a case result, with sensitive values excluded.

### Repository Evidence and Known Uncertainties

The following are source-derived observations from the inspected checkout, not runtime findings:

- The application has 14 checked-in Java source files and 16 XHTML files, including content pages and shared templates. Content pages include home, login, registration, article editing, and three catalog variants.
- Build metadata is Ant/NetBeans based and targets Java 1.6 / a Java EE 6-era web platform; the NetBeans project names Tomcat and references local JSF, JSTL, and PostgreSQL libraries. No Maven descriptor, wrapper, or checked-in application tests were found.
- `web.xml` declares a Faces servlet, `/faces/*` mapping, a `faces/index.xhtml` welcome page, and a 30-minute session timeout. The checked-in access filter has no filter mapping in that descriptor.
- The source contains login/logout and session-role objects, article catalog and administrator maintenance operations, three validators, and JDBC operations. The checked-in schema script defines article, customer, sale, address, and user tables. Source inspection does not establish that these operations work in a running environment.
- The client registration view submits to `clienteRegistrado`; no matching destination or registration action was found in the checked-in application files. The main catalog exposes client-facing controls, but no purchase/reservation processing action was confirmed in the inspected source.
- The alternate catalog views differ from the main catalog; one is static and another references action/property names that do not match the inspected editing bean. Their intended status and runtime reachability are unverified.
- The migration guidance under `AGENTS.md` now references the checked-in documents at `docs/MASTER_PLAN.md` and `docs/CHANGELOG_POLICY.md`; those paths were used for this specification.
- Commit `25f69b688fead21a4e13d669cc43f4a92613e6a4` added the MIG-00 specification and plan and modified `CHANGELOG.md` to record those documentation artifacts. Under the clarified interpretation of FR-009, that changelog modification was redundant for planning-only documentation; no changelog or Git history change is made here. If the repository maintainer wants to keep the entry, it is historical documentation; if not, changing or removing it requires separate approval and an explicit Git/change procedure.
- No baseline run was performed for this documentation-only request. The actual JDK, application server/runtime, PostgreSQL version, deployed database state, and ability to run the original application are unverified. The source includes connection settings, but sensitive values are intentionally not reproduced here.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: All 16 checked-in XHTML files are inventoried and each is classified by purpose and reachability status.
- **SC-002**: Every form, navigation destination, and role-dependent action found in the inventoried views is mapped to a baseline case or an explicitly recorded uncertainty/blocker.
- **SC-003**: 100% of baseline cases have preconditions, steps, expected observations to verify, and a result status; no source-only assumption is recorded as a runtime pass.
- **SC-004**: The baseline record identifies the original environment and data-reset requirements, or marks each unavailable value and its evidence gap as unverified.
- **SC-005**: MIG-00 passes only after every required in-scope flow is executed and its outcome is recorded in an approved non-production environment. Source inspection or an unexecuted case is not sufficient for a pass.

## Assumptions

- MIG-00 is the preparation phase for behavior-preserving migration, not a feature change to the application.
- For this request, the deliverables are limited to Spec Kit documentation artifacts; no application tests are implemented or run.
- The actual runtime baseline is the checked-in original application in an approved, non-production environment, not the migration target environment.
- Existing source, SQL scripts, and seed records are evidence to investigate, not proof of deployed behavior or current production data.
- Where source paths or records conflict, behavior remains unverified until an approved baseline run resolves the discrepancy.
