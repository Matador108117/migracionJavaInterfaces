# MIG-00 Acceptance Review

Status: `PARTIAL/BLOCKED — local database and migrated-app checks recorded; original UI baseline remains incomplete`

This review separates executed checks from static source characterization. The recorded local evidence does not substitute for running the original application, and MIG-00 is not marked passed.

## Evidence classified

### Executed checks

- **Snapshot and restore:** the custom PostgreSQL archive was checked with `file`, SHA-256, and `pg_restore --list` (10,275 bytes; SHA-256 `a9ad81c4198404f19e313c61f1fa1cefe70442cc1a2b6e338af6f8e8f74865a9`). Before restoration, the destination was verified as `migradbfinal`, owned by `migradb`, with no user tables or sequences. `pg_restore --no-password --exit-on-error --single-transaction --no-owner --no-acl --host=localhost --port=5432 --username=migradb --dbname=migradbfinal --verbose` completed successfully. The restored database has five tables, zero sequences, and 42 validated constraints. Counts are `articulo` 4, `cliente` 1, `direccion` 0, `usuario` 2, `venta` 0; available historical counts for articles, clients, and users match. The archive header identifies `tiendasw`, but its creator and source-environment provenance are unverified.
- **Direct JDBC check:** pgJDBC 42.7.15 connected as `migradb` to `migradbfinal` and a read-only query returned four article rows. This does not exercise the application's `AccesoDatos` or prove UI persistence.
- **Build and unit tests:** with Java 17.0.19-tem and Maven Wrapper 3.10.3, `./mvnw clean verify -DskipITs` compiled 14 application sources and 5 test sources, passed 7 unit tests with no failures/errors/skips, and packaged the WAR. Failsafe was intentionally skipped: the existing application/test configuration targets a different hard-coded database. JaCoCo reported 8.56% instruction coverage and 10.16% line coverage; coverage is not evidence of behavioral equivalence.
- **Migrated-app HTTP smoke checks:** on GlassFish 7.1.1, GET requests to `faces/index.xhtml`, `faces/login.xhtml`, `faces/registrarCliente.xhtml`, and unauthenticated `faces/articuloEdicion.xhtml` returned HTTP 200; expected login, registration, and restricted-edit content was observed. No forms were submitted. The login GET logged two Facelets `SEVERE` diagnostics involving `rendered` on `f:validateLength`; the page still returned HTTP 200 and was not changed.
- **Legacy WAR compatibility:** a previous attempt on GlassFish 7.1.1 failed with `NoClassDefFoundError: javax.servlet.jsp.tagext.TagSupport`. This is recorded as a Java EE 6 / Jakarta EE 10 compatibility limitation, not a required MIG-00 acceptance case. The legacy WAR was not modified or retried.

Commands, result details, and constraints are recorded in `evidence/case-results.md` and `environment-approval.md`. No credentials are recorded. The archive's original provenance is not established.

### Static source characterization

- The baseline inventory records 16 XHTML views and templates, application entry points, forms, navigation, action expressions, and role-dependent controls.
- Four managed beans and EL names/scopes are mapped in `source-evidence-map.md`: `oLogin` and `oConsArticulos` are request scoped; `oIdentificado` and `oEdicion` are session scoped.
- Three validators, the access-filter source, Faces servlet mapping, welcome route, 30-minute session timeout, and absence of a filter mapping in `web.xml` are recorded in `source-evidence-map.md`.
- Forms, alternate catalog variants, SQL, and JDBC commit/rollback source are mapped in `source-inventory.md`, `source-evidence-map.md`, `source-journey-matrix.md`, and `contracts/ui-flows.md`.
- Static inspection does not prove reachability, successful actions, validation outcomes, authorization enforcement, or database effects.

### Visual/integration evidence still missing

- No original-runtime visual rendering/navigation evidence exists for any of the 16 views. The four HTTP GET checks exercised the migrated application, not the original baseline.
- Login success/failure/error, logout, session lifetime/invalidation, role-based access, catalog behavior, validators, article insert/update/delete effects, client controls, and registration have not been characterized end-to-end.
- Registration points to `clienteRegistrado` without a confirmed matching action/destination; client catalog controls have no confirmed processing handler; alternate catalog reachability and filter mapping remain unresolved.
- Exact original JDK, deployed application server/runtime, original PostgreSQL version/state, and original build/deploy procedure remain unverified. Local JDK/Maven/PostgreSQL/GlassFish versions are documented as test tooling and must not be presented as the original environment.

## Conditional progression and remaining gate

The prior conditional-acceptance proposal and maintainer authorization allowed limited progression to MIG-04; they did not convert MIG-00 to `PASSED` or waive the missing original UI characterization. The current local-test authorization permits use of `migradbfinal`, but the application's fixed JDBC configuration targets another database, so application-level database flows were not run.

MIG-00 remains `PARTIAL/BLOCKED`. The missing original-runtime UI behavior is a material regression risk. Later phases must preserve the statically inventoried contracts and run the deferred regression scenarios in a compatible, authorized environment. Until then, no guarantee can be made for original-versus-migrated visual equivalence, end-to-end authentication/session behavior, authorization enforcement, validation outcomes, or database-backed CRUD equivalence.

## MIG-05/MIG-06 progression exception

On 2026-12-14, the maintainer explicitly authorized continuing MIG-05 and MIG-06 while MIG-00 remains `PARTIAL/BLOCKED`. This is a phase-progression exception only: it does not approve MIG-00, assert functional equivalence, waive test failures, or mark unexecuted UI flows as passed. The original-runtime visual baseline and end-to-end characterization remain validation debt to resolve before final migration closure.

The exception carries a material regression risk because original authentication, session, authorization, validation, navigation, and database-backed CRUD outcomes have not been compared against an executed original application. Each available migrated-app check must be reported separately from this exception; no static inspection or HTTP 200 response substitutes for those deferred comparisons.
