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
- Database snapshot creation evidence: the referenced file exists outside the repository (10,275 bytes; filesystem modification time 2026-12-14 21:51 local). This verifies file presence only; creator, source database, consistency, and approved procedure remain `unverified`.
- Restoration execution and post-restore verification: `case-results.md` records successful restoration/counts, but no command transcript, restore log, environment approval, or independently verifiable query result is available. Classify both as `unverified`.
- Snapshot location and date: path is recorded in `evidence/case-results.md`; filesystem modification time is 2026-12-14 21:51 local, not proof of snapshot creation time.
- Restoration procedure: `unverified`
- Post-restoration verification procedure: `unverified`

## Non-evidence local probe

The following local probes were performed on 2026-12-14. They describe tooling only and do not establish the original application environment:

- Default shell Java: Temurin 8.0.514. Temurin 17.0.19 is installed and was explicitly selected for MIG-04 builds; the original JDK remains unknown.
- Maven Wrapper: 3.10.3 when selected with Java 17.
- Ant: not installed.
- No Tomcat `catalina.sh` or `startup.sh` was found under `/home/matador1081/apps`; only GlassFish 7/8 directories were found there. This limited search does not establish that Tomcat was never installed elsewhere.
- GlassFish `asadmin version --local`: Eclipse GlassFish 7.1.1 when invoked with Java 17. This is the migration target, not the original runtime.
- PostgreSQL client/readiness values from the earlier record were not rechecked during this review; no PostgreSQL connection was attempted.

These local values must not be treated as the original JDK/server, PostgreSQL target, or deployed-database baseline.

The historical MIG-00 restore/count claim is retained but classified `unverified`; file presence does not establish a successful or authorized restore. The MIG-04 deployment-only action was executed within its approved scope: the WAR was deployed, the welcome route returned HTTP 200, and the domain was stopped afterward. No database connection, data operation, or CRUD flow was performed during that deployment check or this review.

