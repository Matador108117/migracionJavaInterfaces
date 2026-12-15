# MIG-00 Acceptance Review

Status: `PARTIAL/BLOCKED — conditional progression to MIG-04 authorized; MIG-00 not passed`

This review separates recorded execution from source-derived characterization. It does not mark MIG-00 passed and does not authorize MIG-04 implementation.

## Evidence classified

### Recorded execution evidence

- The referenced dump file exists outside the repository (10,275 bytes; filesystem modification time 2026-12-14 21:51 local). This verifies artifact presence only. `case-results.md` reports a restore and matching table counts, but no approved environment record, command transcript, restore log, or independent restored-state query is available. The snapshot/restore case is therefore `unverified`, not a MIG-00 pass.
- The available Surefire report records `IdentificadoTest`: 1 test, 0 failures/errors, on Java 17. It tests role predicates on the bean; it does not execute login, HTTP sessions, authorization enforcement, or rendered views.
- The available Failsafe report records `AccesoDatosIT`: 1 test, 0 failures/errors, connecting and querying `articulo`. The report alone does not identify an approved original database or establish UI/CRUD equivalence.
- `CHANGELOG.md` records a successful `./mvnw clean verify` for MIG-03 and JaCoCo results of 7.35% instructions and 9.80% lines. This review did not rerun it. Test reports and WARs currently reside under ignored `target/`.
- The prior attempt to deploy the original WAR on GlassFish 7.1.1 failed with `NoClassDefFoundError: javax.servlet.jsp.tagext.TagSupport`. The missing `javax.*` class is consistent with the legacy Java EE 6 application/dependency set being run on a Jakarta EE 10 server; this review does not claim that it isolates every deployment cause. It is not a required MIG-00 acceptance case. The failure remains recorded as a compatibility limitation; no legacy WAR change or retry is authorized.

### Static source characterization

- The baseline review counted 16 XHTML files and 14 Java source files. At that time, application source, views, and SQL matched repository reference `1aadc2b19f9cfa44bba27a3a6ebd3031c8d26d00`; MIG-04 later changed Java platform/bean annotations only. The separate MIG-00 specification/plan commit is `25f69b688fead21a4e13d669cc43f4a92613e6a4`.
- Four managed beans and EL names/scopes are mapped in `source-evidence-map.md`: `oLogin` and `oConsArticulos` are request scoped; `oIdentificado` and `oEdicion` are session scoped.
- Three validators, the access-filter source, the Faces servlet mapping, welcome route, 30-minute session timeout, and the absence of a filter mapping in `web.xml` are recorded in `source-evidence-map.md`.
- Forms, navigation, role-dependent controls, action expressions, alternate catalog variants, SQL, and JDBC commit/rollback source are mapped in `source-inventory.md`, `source-evidence-map.md`, `source-journey-matrix.md`, and `contracts/ui-flows.md`.
- Static inspection does not prove that a page is reachable, an action succeeds, a validator rejects/accepts a particular value, or a database operation produces the intended result.

### Visual/integration evidence still missing

- No original-runtime visual rendering/navigation evidence exists for any of the 16 views.
- Login success/failure/error, logout, session lifetime/invalidation, role-based access, catalog behavior, validators, article insert/update/delete effects, client controls, and registration have not been characterized end-to-end.
- Registration points to `clienteRegistrado` without a confirmed matching action/destination; client catalog controls have no confirmed processing handler; alternate catalog reachability and the filter mapping remain unresolved.
- Exact original JDK, application server/runtime, deployed PostgreSQL version/state, datasource configuration, and original build/deploy procedure remain unverified.

## Alternative decision

`baseline/conditional-acceptance-proposal.md` records the maintainer's explicit authorization for limited progression to MIG-04. This exception does not convert MIG-00 to `PASSED`, waive later regression tests, or establish visual/functional equivalence. MIG-00 remains `PARTIAL/BLOCKED`. The maintainer separately authorized the minimum CDI conversion of the four existing beans inside MIG-04. These approvals do not authorize database access or automatically approve MIG-05/MIG-06.
