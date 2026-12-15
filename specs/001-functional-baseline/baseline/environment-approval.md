# MIG-00 Environment Approval

## Status

`ACCEPTED WITH MAINTAINER EXCEPTION` — the maintainer accepted source-derived characterization for progression on 2026-12-15. Original-runtime UI behavior remains unavailable and functional equivalence is not established.

## Approval

- Environment identifier: local machine; PostgreSQL database `migradbfinal`, role/owner `migradb`
- Maintainer approval: current user request explicitly authorizes use of this database and local migration tooling
- Approval date: 2026-12-14; extended for MIG-07 verification on 2026-12-15
- Scope: snapshot restore and test/verification operations only in `migradbfinal`; no other database or production data is authorized
- Test configuration: `UII_TEST_JDBC_URL`, `UII_TEST_JDBC_USER`, and `UII_TEST_JDBC_PASSWORD` are provided out of band from the permission-restricted local credential file. The test code verifies the database identity and rejects other JDBC targets.

## MIG-04 Deployment-Only Approval

- Environment: `migracionp`, local Eclipse GlassFish 7.1.1 installation identified above
- Maintainer approval: granted explicitly in the current session
- Approval date: 2026-12-14
- Approved actions: deploy the MIG-04 WAR and verify deployment/startup plus a basic HTTP response
- Prohibited by this approval: configure or connect a database, run CRUD, modify data, access production, or deploy anywhere else
- This historical approval was limited to the initial MIG-04 smoke test. Later requests separately authorized local verification through MIG-07 and database use only in `migradbfinal`. The 2026-12-15 request authorizes source-derived expectations where original-runtime execution is unavailable; it does not establish that the original UI was run.

## Required unresolved values

- Original JDK: project metadata selects `JDK_1.6`, but vendor and patch are `unverified`; no JDK 6 candidate is installed locally
- Original application server/runtime: NetBeans metadata declares Tomcat and a Tomcat 7.0.27 path, but that server is not installed locally; the configured original runtime has not been executed
- Local SDKMAN: Java 17.0.19-tem and Maven 3.10.3 were explicitly selected for the fresh build. The default shell Java remains Temurin 8.0.514
- Local migration servers: `/home/matador1081/apps/glassfish7` reports Eclipse GlassFish 7.1.1; `/home/matador1081/apps/glassfish8` reports Eclipse GlassFish 8.0.5 when run with JDK 21.0.11-tem. Both `domain1` domains were stopped before verification; the GlassFish 7 domain was started for the local smoke check and stopped afterward
- PostgreSQL: local PostgreSQL 18.7; only `migradbfinal` was accessed for the authorized restore and read-only verification
- Exact build/run/deploy procedure: `unverified`
- Application JDBC configuration: original connection defaults remain unchanged; test-only environment overrides route the integration suite to `migradbfinal`. The current Failsafe JDBC and migrated UI flows passed there. No connection values or credentials are recorded.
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

The MIG-00 snapshot restoration and resulting counts are verified for the authorized local disposable database. Failsafe later exercised migrated-app authentication/session/article creation and JDBC CRUD in that database, then restored the original row counts. This does not establish snapshot provenance or original-versus-migrated equivalence. The local GlassFish 7.1.1 deployment is a non-production test environment.

