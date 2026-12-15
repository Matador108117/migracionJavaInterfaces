# MIG-00 Baseline Characterization Quickstart

This protocol is documentation and planning only. It does not execute the application and does not implement tests.

## Entry Conditions

- Approved non-production runtime environment identified
- Original deployable or exact build/run procedure available
- Disposable PostgreSQL database available
- Reset/cleanup procedure documented
- No production credentials or personal data
- Baseline commit and branch recorded

## Characterization Procedure

1. Verify the checkout and baseline commit.
2. Start the original application only in the approved non-production environment.
3. Record exact JDK, application server, PostgreSQL version, datasource/configuration, and build/run commands.
4. For each view, classify reachability and capture source evidence and runtime evidence.
5. Execute each in-scope case with anonymous, client, and administrator sessions as applicable.
6. Observe navigation, messages, role controls, sessions, validators, and persistent data effects.
7. Record passed/failed/unverified/blocked status and evidence.
8. Reset disposable data after write flows.
9. Reconcile source contradictions without modifying source or inferred behavior.

## Required In-Scope Cases

- Anonymous navigation and catalog access
- Login success, login failure, database/error outcome
- Logout and session invalidation
- Session persistence and role visibility
- Catalog display and alternate catalog reachability
- Article insert
- Article modify
- Article logical/physical eliminate behavior
- Validator behavior
- Client-facing controls
- Client registration
- Access filter behavior, only if runtime mapping is demonstrable

## Evidence Rules

- Do not present source-derived behavior as runtime-confirmed.
- Exclude usernames/passwords and personal values from evidence.
- Record exact unsupported/unknown values as unverified.
- Record any failed or unavailable flow as failed or blocked, not passed.
- Any behavior difference is a blocker.

## MIG-00 Exit

MIG-00 passes only when every required in-scope flow has an execution result in the approved non-production environment. Source-only characterization or this planning artifact does not constitute a pass.
