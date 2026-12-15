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

