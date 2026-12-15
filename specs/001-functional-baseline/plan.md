# Implementation Plan: Establish Functional Baseline

**Branch**: `001-mig-00-specification` | **Date**: 2026-12-14 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-functional-baseline/spec.md`

## Summary

MIG-00 will produce a source-grounded, auditable characterization plan for the original application without changing or running the application. The plan inventories 16 XHTML views and relevant Java, descriptor, build, SQL, session, role, and persistence evidence; separates source observations from runtime facts; defines repeatable baseline cases and evidence requirements; and establishes the approved non-production runtime gate that must pass before MIG-00 is complete.

## Technical Context

**Language/Version**: Java 1.6-era source compatibility. BLOCKED: exact original JDK distribution and patch are not identified by repository evidence.

**Primary Dependencies**: Ant/NetBeans build, Java EE 6-era APIs, JSF 2.1.1-FCS, JSTL 1.1.2, PostgreSQL JDBC 9.1 (source-diagnostic evidence only)

**Storage**: PostgreSQL. BLOCKED: exact PostgreSQL version and deployed database state are not identified by repository evidence.

**Testing**: Characterization protocol only in this phase; no application tests are added or run under this plan

**Target Platform**: Original application in an approved non-production environment. BLOCKED: exact original application server/runtime is not identified by repository evidence.

**Project Type**: Java EE web application with Facelets/XHTML

**Performance Goals**: No performance threshold is defined for MIG-00

**Constraints**: Documentation-only; no source, build, dependency, SQL, database, view, runtime, credential, or application-test changes

**Scale/Scope**: 16 XHTML files, 14 Java source files, relevant build/descriptor/SQL evidence, and required in-scope user flows

## Constitution Check

*Gate: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | MIG-00 assessment | Gate |
|---|---|---|
| I. Preserve Observable Behavior | Planning explicitly prohibits source, build, dependency, SQL, data, view, session, message, or navigation changes. | PASS for planning |
| II. Pin and Verify Platform Compatibility | MIG-00 does not adopt migration versions; target values remain planning reference only. Original runtime and PostgreSQL compatibility remain unknown. | PASS for scope; runtime verification later BLOCKED |
| III. Establish a Characterized Baseline | Source-derived inventory and case protocol are planned, but execution evidence does not exist yet. | BLOCKED until approved non-production runtime execution |
| IV. Migrate Incrementally Behind Gates | This workflow stops after design and does not start MIG-01. | PASS |
| V. Keep Changes Traceable and Reviewable | All outputs remain under the feature Spec Kit directory except the prescribed agent-context plan reference. No changelog or implementation commit is created by this plan. | PASS |

**Gate decision**: Planning may complete, but MIG-00 itself is blocked for pass/completion until required flows execute and are recorded in an approved non-production environment.

## Project Structure

### Documentation (this feature)

```text
specs/001-functional-baseline/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── ui-flows.md
├── checklists/
│   └── requirements.md
└── baseline/
    ├── README.md
    ├── gate-checklist.md
    ├── case-record-template.md
    ├── environment-approval.md
    ├── source-inventory.md
    ├── source-evidence-map.md
    ├── source-journey-matrix.md
    ├── characterization-cases.md
    ├── characterization-runbook.md
    ├── blockers.md
    ├── acceptance-review.md
    └── evidence/
        ├── README.md
        ├── case-results.md
        └── index.md
```

### Repository source inspected for evidence

```text
proyectoUII/
├── src/java/modelo/
│   ├── jbs/             # managed beans and EL names
│   ├── validadores/     # validation behavior
│   ├── filtro/          # access filter source
│   └── *.java           # models and JDBC operations
├── web/
│   ├── *.xhtml          # content pages
│   └── WEB-INF/
│       ├── web.xml      # Faces mapping, welcome page, timeout
│       └── facelets/    # shared templates
└── build.xml            # Ant/NetBeans entry point

script/
├── creacion.sql
└── llenado.sql
```

**Structure Decision**: Documentation-only feature structure under `specs/001-functional-baseline`; no application source or test directory is modified.

## Complexity Tracking

No scope exceptions are proposed. Any missing approved runtime, database, credential, or baseline evidence is an unresolved gate, not a waived constitution violation.
