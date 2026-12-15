# Phase 1: Baseline Data Model

## Baseline Case

Describes one observable journey.

- Identifier
- In-scope flow/story
- Preconditions
- User role/session
- Ordered steps
- Expected observations to verify
- Test-data requirements
- Cleanup/reset requirements
- Date and exact environment
- Result: `passed`, `failed`, `unverified`, or `blocked`
- Evidence location
- Limitations/sensitive-data handling

## Baseline View

One of the 16 checked-in XHTML files.

- Repository path
- Purpose
- Classification: `reachable`, `duplicated/alternate`, `orphaned`, or `unresolved`
- Source evidence
- Runtime confirmation status
- Linked navigation/form/actions

## Navigation or Action Contract

- Source name
- Source type: link, form, command button/link, hidden field, or managed action
- Destination/action
- Role visibility
- Session/data effect
- Server handler if found
- Runtime status
- Blocker or uncertainty

## Role and Session State

- Anonymous
- Client
- Administrator
- Session attributes: `oIdentificado`
- Logout/session invalidation observation
- 30-minute configured timeout (source-derived until runtime confirmed)

## Catalog Article

- Key
- Name
- Brand
- Release date
- Type
- Price
- Stock
- Hardware/software requirements
- Description
- Image
- Logical-retirement flag
- Runtime visibility/publication/disposition

## Baseline Environment

- Baseline commit: `1aadc2b19f9cfa44bba27a3a6ebd3031c8d26d00`
- Branch: `001-mig-00-specification`
- JDK: unverified
- Application server: unverified
- PostgreSQL: unverified
- Database state: unverified
- Build/run procedure: unverified
- Disposable dataset/reset: unverified
- Approval record: required before runtime writes

## Evidence Record

- Dated observation
- Case identifier
- Observer
- Approved environment identifier
- Sanitized screenshot/log/text artifact location
- No credentials or personal data
- Pass/failure/block reason
