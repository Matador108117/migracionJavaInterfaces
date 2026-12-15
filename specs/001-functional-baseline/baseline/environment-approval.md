# MIG-00 Environment Approval

## Status

`PARTIAL/BLOCKED` — a narrow MIG-04 deployment/startup check is approved for the identified non-production environment. Database access, configuration, and data-safety prerequisites remain unapproved and blocked.

## Approval

- Environment identifier: `migracionp`
- Maintainer approval: granted for the environment name
- Approval date: 2026-12-14
- Production data: not approved; characterization may use only the identified disposable/non-production database

## MIG-04 Deployment-Only Approval

- Environment: `migracionp`, local Eclipse GlassFish 7.1.1 installation identified above
- Maintainer approval: granted explicitly in the current session
- Approval date: 2026-12-14
- Approved actions: deploy the MIG-04 WAR and verify deployment/startup plus a basic HTTP response
- Prohibited by this approval: configure or connect a database, run CRUD, modify data, access production, or deploy anywhere else
- Database status: still `BLOCKED`; this approval does not grant database access

## Required unresolved values

- Original JDK distribution and patch: `unverified`
- Original application server/runtime: `unverified`; GlassFish 7.1.1 confirmed only in `/home/matador1081/apps/glassfish7/` as migration tooling, not as the original runtime
- JDK access: confirmed via SDKMAN; exact original JDK distribution and patch remain `unverified`
- PostgreSQL: PostgreSQL 18.7 tooling confirmed locally; database `migradbfinal` and role `migradb` were indicated, but deployed state and approval for characterization remain `unverified`
- Exact build/run/deploy procedure: `unverified`
- Datasource/configuration details: JDBC `postgres` was indicated, but no validated datasource, host, TLS, or connection configuration is confirmed
- Disposable-dataset owner and reset procedure: `unverified`
- Database snapshot creation evidence: conflicting records. `evidence/case-results.md` says a snapshot was created and restored; this approval record previously said no database operation or snapshot was performed. The records have not been reconciled, so snapshot provenance and approval remain `unverified`.
- Snapshot location and date: `unverified`
- Restoration procedure: `unverified`
- Post-restoration verification procedure: `unverified`

## Non-evidence local probe

The following local tool availability is not evidence of the approved original application runtime:

- Java: OpenJDK 21.0.11 Temurin
- Maven: 3.9.15
- Ant: not available
- PostgreSQL client: 18.7
- PostgreSQL local readiness: `run/postgresql:5432` reports accepting connections
- GlassFish `asadmin`: not found

These values describe the current agent environment and must not be treated as JDK, PostgreSQL target, application server, or deployed-database baseline evidence.

The conflicting MIG-00 snapshot record is retained and is not upgraded to an approved pass. The MIG-04 deployment-only action was executed within its approved scope: the WAR was deployed, the welcome route returned HTTP 200, and the domain was stopped afterward. No database connection, data operation, or CRUD flow was performed.

