# MIG-00 Gate Checklist

## Status labels

- `passed`: confirmed only by execution evidence in the approved non-production environment
- `failed`: a required flow executed but differed or did not produce the expected source-observed behavior
- `unverified`: environment or evidence was unavailable
- `blocked`: approval, safety, runtime, data, or unresolved behavior prevents execution

## Stop conditions

- No approved non-production runtime environment
- Original JDK, application server/runtime, or PostgreSQL version/state unavailable
- Disposable database snapshot or restoration procedure unavailable
- A source/runtime mismatch or behavior difference
- Missing credentials or data-reset approval

Source inspection alone is insufficient for a pass. Any difference or unresolved in-scope flow blocks MIG-00 until reviewed and explicitly resolved.

## Maintainer exception (2026-12-15)

The maintainer explicitly accepted a source-derived baseline for phase progression because the original JDK 1.6/Tomcat 7.0.27 runtime is unavailable. The exception closes MIG-00 administratively as `ACCEPTED WITH EXCEPTION`; it does not change any unverified row to `passed` and does not establish original-versus-migrated equivalence. See `acceptance-review.md` and `blockers.md`.

