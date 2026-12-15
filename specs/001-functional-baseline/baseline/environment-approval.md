# MIG-00 Environment Approval

## Status

`PARTIAL/BLOCKED` — the user authorized local testing against the named disposable database and the local migration server. Original-runtime UI characterization remains unavailable; the application’s existing JDBC configuration does not target the authorized database.

## Approval

- Environment identifier: local machine; PostgreSQL database `migradbfinal`, role/owner `migradb`
- Maintainer approval: current user request explicitly authorizes use of this database and local migration tooling
- Approval date: 2026-12-14
- Scope: snapshot restore and test/verification operations only in `migradbfinal`; no other database or production data is authorized

## MIG-04 Deployment-Only Approval

- Environment: `migracionp`, local Eclipse GlassFish 7.1.1 installation identified above
- Maintainer approval: granted explicitly in the current session
- Approval date: 2026-12-14
- Approved actions: deploy the MIG-04 WAR and verify deployment/startup plus a basic HTTP response
- Prohibited by this approval: configure or connect a database, run CRUD, modify data, access production, or deploy anywhere else
- This historical approval was limited to the initial MIG-04 smoke test. The later user request separately authorizes local verification through MIG-06 and database use only in `migradbfinal`.

## Required unresolved values

- Original JDK: project metadata selects `JDK_1.6`, but vendor and patch are `unverified`; no JDK 6 candidate is installed locally
- Original application server/runtime: NetBeans metadata declares Tomcat and a Tomcat 7.0.27 path, but that server is not installed locally; the configured original runtime has not been executed
- Local SDKMAN: Java 17.0.19-tem and Maven 3.10.3 were explicitly selected for the fresh build. The default shell Java remains Temurin 8.0.514
- Local migration servers: `/home/matador1081/apps/glassfish7` reports Eclipse GlassFish 7.1.1; `/home/matador1081/apps/glassfish8` reports Eclipse GlassFish 8.0.5 when run with JDK 21.0.11-tem. Both `domain1` domains were stopped before verification; the GlassFish 7 domain was started for the local smoke check and stopped afterward
- PostgreSQL: local PostgreSQL 18.7; only `migradbfinal` was accessed for the authorized restore and read-only verification
- Exact build/run/deploy procedure: `unverified`
- Application JDBC configuration: source contains fixed connection details for database `tiendasw`; values are intentionally not reproduced. This does not match the authorized test target, so app-level DB flows were not run
- Snapshot: custom PostgreSQL archive from `tiendasw`, 10,275 bytes, SHA-256 `a9ad81c4198404f19e313c61f1fa1cefe70442cc1a2b6e338af6f8e8f74865a9`; archive metadata reports PostgreSQL/pg_dump 18.7
- Snapshot creator and original data-environment provenance: `unverified`
- Restoration procedure and post-restore checks: recorded and executed as described in `evidence/case-results.md`

## Non-evidence local probe

The following local probes were performed on 2026-12-14. They describe tooling only and do not establish the original application environment:

- Default shell Java: Temurin 8.0.514. Temurin 17.0.19 was explicitly selected for the fresh build; the original JDK remains unknown.
- Maven Wrapper and SDKMAN Maven: 3.10.3.
- Ant: not installed.
- No Tomcat `catalina.sh` or `startup.sh` was found under `/home/matador1081/apps`; only GlassFish 7/8 directories were found there. This limited search does not establish that Tomcat was never installed elsewhere.
- GlassFish 7.1.1 and 8.0.5 domain status: `domain1 not running` before tests; GlassFish 7.1.1 was stopped again after the smoke check.
- PostgreSQL client: 18.7. The database operations in this run were explicitly scoped to `migradbfinal`.

These local values must not be treated as the original JDK/server, PostgreSQL target, or deployed-database baseline.

The MIG-00 snapshot restoration and resulting counts are now verified for the authorized local disposable database. This does not establish the snapshot’s original provenance or app-level CRUD equivalence. The GlassFish 7.1.1 local smoke check used only GET requests and no database-backed page or write operation.

