# MIG-00 Acceptance Review

Status: `ACCEPTED WITH MAINTAINER EXCEPTION — source-derived baseline and migrated-app evidence recorded; original-runtime equivalence is not established`

## Decision and scope of exception

On 2026-12-15, the maintainer asked to close the remaining phases by extrapolating existing flows from the repository code where the original application could not be run. This authorizes MIG-00 to close as a **source-derived baseline**, with the migrated-app execution evidence below. It does not convert an unexecuted original flow into a passed runtime test, prove equivalence, or erase the risks listed in `blockers.md`.

The original Java EE 6 application could not be run: the repository identifies a JDK 1.6/Tomcat 7.0.27 setup, neither of which is available locally. Therefore there is no original-versus-migrated visual or behavioral comparison. Expected outcomes are explicitly classified as source-derived or observed only in the migrated application.

## Verified evidence

- **Snapshot and schema:** the custom PostgreSQL archive was checked with `file`, SHA-256, and `pg_restore --list` (10,275 bytes; SHA-256 `a9ad81c4198404f19e313c61f1fa1cefe70442cc1a2b6e338af6f8e8f74865a9`). It was restored after verifying the authorized empty destination `migradbfinal`, owned by `migradb`. The resulting database has five tables, zero sequences, and 42 validated constraints. Counts remain `articulo` 4, `cliente` 1, `direccion` 0, `usuario` 2, `venta` 0. Archive creator and original-environment provenance remain unknown.
- **Build and tests:** `cd proyectoUII && ./mvnw clean verify` passed on Eclipse Temurin 17.0.19 with Maven Wrapper 3.10.3: 8 Surefire tests and 2 Failsafe tests, zero failures/errors/skips. The test process received JDBC settings from the private local `.pgpass`, restricted to `migradbfinal`/`migradb`; GlassFish inherited the same test-only environment. No credentials are recorded.
- **Integration behavior observed in the migrated application:** Failsafe exercised authentication success, CDI session state across requests, logout/session invalidation, anonymous access to the restricted edit view, admin catalog controls, UI article creation, and rendered-image fetch/decode checks. The JDBC integration test exercised insert, lookup, update, and logical delete, then cleaned up its temporary row. Post-test table counts match the pre-test counts.
- **Deployment and presentation:** Eclipse GlassFish 7.1.1 was confirmed and the current WAR was redeployed locally. The home page and both alternate catalog views returned HTTP 200. Browser inspection confirmed all 15 images on the dynamic alternate catalog loaded; the static catalog's `office2010.jpg` loaded as a 164x212 JPEG. The active CSS reference to `images/main.jpg` still returns HTTP 404 and is tracked as an accepted MIG-06 visual limitation.
- **Coverage:** JaCoCo reports 45.34% instruction, 43.52% line, and 36.40% branch coverage. This is a measurement, not a threshold or proof of equivalence.
- **Historical legacy compatibility:** an earlier attempt to deploy the original WAR on GlassFish 7.1.1 failed with `NoClassDefFoundError: javax.servlet.jsp.tagext.TagSupport`. This records the Java EE 6/Jakarta EE 10 mismatch; it does not characterize the original application.

Detailed evidence and environment limitations are in `evidence/case-results.md` and `environment-approval.md`. The source inventory, component map, and flow matrix remain in the companion baseline documents.

## Source-derived outcomes and remaining uncertainty

- The source inventory covers 16 XHTML views/templates, four bean names/scopes, validators, the access-filter source, navigation/actions, SQL, and JDBC commit/rollback behavior.
- The source journey matrix records expected outcomes and the exact boundary of migrated-app execution for login/logout, session, catalog, CRUD, registration, and alternate views.
- Client purchase controls have no confirmed processing handler; registration refers to an unresolved action; the access-filter mapping is absent from `web.xml`. These are repository observations, not repaired behavior.
- Original authentication failure/error messages, timeout behavior, every validator outcome, registration submission, client purchase, filter enforcement, and browser-form update/delete remain unverified against the original runtime.

## Acceptance outcome

MIG-00 is **closed for progression under the maintainer's source-derived exception**, not passed as an original-runtime characterization. The migration may proceed to its final regression phase using the documented source contracts and executed migrated-app checks. Any claim of full equivalence remains unsupported until the original runtime or an authoritative reference environment becomes available.
