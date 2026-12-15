# MIG-00 Conditional Acceptance Proposal

**Decision state:** `APPROVED — conditional progression only`
**MIG-00 state:** `PARTIAL/BLOCKED`; this proposal is not an approval and does not mark the phase passed.

## Requested decision

Authorize a narrowly scoped exception to the original MIG-00 execution gate so MIG-04 may begin while the original visual/runtime baseline remains unavailable. The exception would permit progression only; it would not certify functional equivalence, close MIG-00, waive any later phase gate, or authorize production deployment or database changes.

The project maintainer explicitly approved this limited progression in the current session on 2026-12-14. This approval does not approve MIG-00, assert functional equivalence, or authorize production operations or unapproved non-production database/server actions.

## Evidence basis

### Execution evidence

1. The repository records one `IdentificadoTest` unit test and one `AccesoDatosIT` JDBC integration test passing under Java 17 in the available Surefire/Failsafe reports. Their scope is limited to role predicate logic and database connectivity/querying; they do not establish end-to-end application behavior.
2. `CHANGELOG.md` records `./mvnw clean verify` and JaCoCo coverage of 7.35% instructions / 9.80% lines for MIG-03. This review inspected existing results and did not rerun the build.
3. `case-results.md` records a database snapshot/restore and equal table counts. The referenced dump file exists, but its presence does not verify its source, consistency, authorization, restoration, or restored counts. Those historical execution claims remain `unverified` and cannot satisfy a safety or acceptance gate.
4. The original WAR deployment attempt on GlassFish 7.1.1 failed resolving `javax.servlet.jsp.tagext.TagSupport`. The missing `javax.*` class is consistent with the Java EE 6/Jakarta EE 10 platform mismatch, although the record does not isolate every deployment cause. Classify this as a compatibility limitation, not a required original-runtime acceptance test. Do not modify or retry the legacy WAR in MIG-00.

### Static characterization

- `source-inventory.md` accounts for 16 XHTML files; the checkout has 14 Java source files. `source-evidence-map.md` identifies four managed beans, their EL names/scopes, three validators, one filter, the `web.xml` routes/session timeout, and source-level responsibilities.
- `source-journey-matrix.md` and `contracts/ui-flows.md` map views, forms, actions, navigation, role controls, alternate catalogs, and unresolved flows.
- Java source and views show `javax.*`/legacy JSF/JSTL namespaces; `AccesoDatos.java` and model classes show JDBC statements and transaction commit/rollback calls. This evidence is static, not proof of runtime results.
- At baseline review, application source, views, and SQL matched `1aadc2b19f9cfa44bba27a3a6ebd3031c8d26d00`. MIG-04 subsequently changed platform imports and bean annotations only; views and SQL remain unchanged. `25f69b688fead21a4e13d669cc43f4a92613e6a4` is the distinct spec/plan commit, not the application-source reference.

### Not executed

No original runtime has established view rendering or runtime reachability. Login success/failure/error, logout/session behavior, role enforcement, validators, catalog controls, registration, article CRUD, persisted effects, and the alternate pages remain unverified or unresolved. No inference from compilation, unit tests, JDBC integration tests, or static inspection converts these into passes.

## Risks accepted only if authorized

- No verified visual baseline exists for any page; visual, navigation, form submission, message, validation, and role visibility regressions may go undetected until a compatible original environment becomes available.
- The original session and authorization behavior, including the unmapped filter's effective role, is unknown at runtime.
- Source indicates unresolved or possibly incomplete journeys; migration must preserve the checked-in behavior, not invent missing handlers or outcomes.
- The dump file is present but snapshot provenance, restore execution, restored-state verification, and a repeatable approved reset are not established.
- The original server/JDK/database configuration is unknown. A green Java 17/Maven test run is not evidence of GlassFish or UI compatibility.

## Regression obligations if approved

1. Preserve all currently inspected source-derived contracts: EL names and scopes, declared navigation/actions, view/template contents except the specific namespace/platform changes required by the approved migration phase, validator rules, filter mapping/configuration, SQL, transaction boundaries, messages, session semantics, and database formats.
2. At every migration gate, run the existing automated tests and add only focused tests for the changed platform boundary. Compare outcomes with existing recorded evidence; any observed difference stops progression for review.
3. In MIG-04, verify Jakarta API compilation, validator/filter behavior, WAR contents (no bundled server-provided Jakarta EE APIs/implementations), and a non-production GlassFish 7.1.1 deployment/startup. A package/build success alone is not deployment evidence.
4. In MIG-06 and before any overall functional-equivalence claim, render all 16 views and execute the available journeys in a compatible non-production environment: anonymous navigation, login success/failure/error, logout/session, roles, catalog, validators, article add/edit/delete, client controls, registration, alternate views, and any demonstrably mapped access filter. Record messages, destinations, visible controls, and database effects. Keep unresolved source journeys explicitly unresolved unless the maintainer provides authoritative expected behavior.
5. When a compatible original runtime is available, execute the same cases against the original and migrated application; compare observable results and stop on unexplained differences. Reconcile snapshot creation, restoration, and restored-state verification as separate evidence records before any write-flow pass.

## Guarantees not available under this proposal

The project cannot yet guarantee visual equivalence, identical navigation/messages/validation, identical session and authorization behavior, or identical CRUD/persistence effects. It cannot claim MIG-00 fully approved or functionally equivalent. Approval would only document informed risk acceptance to start MIG-04, with the outstanding baseline evidence still required for later regression and release decisions.

## Approval record

- Approver: project maintainer (explicit affirmative authorization in the current session)
- Date: 2026-12-14
- Decision: approved
- Scope: begin MIG-04 under this conditional progression; MIG-00 remains `PARTIAL/BLOCKED`; all listed risks and regression obligations remain; no production deployment or database operation is authorized. This approval does not authorize MIG-05/MIG-06.
