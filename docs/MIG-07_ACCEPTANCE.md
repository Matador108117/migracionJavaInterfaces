# MIG-07 Regression and Closeout

**Status:** `CLOSED WITH DOCUMENTED EXCEPTIONS`

MIG-07's available migrated-application regression suite, target deployment, and rollback rehearsal passed. The maintainer accepted source-derived MIG-00 expectations because the original JDK 1.6/Tomcat 7.0.27 application cannot be run locally. This closes the migration phase for progression/administrative purposes but does **not** prove original-versus-migrated functional equivalence.

## Environment and scope

- Java: Eclipse Temurin 17.0.19
- Build: Maven Wrapper 3.10.3
- Server: Eclipse GlassFish 7.1.1, Mojarra 4.0.15; local `domain1`, not production
- Database: PostgreSQL 18.7, exclusively `migradbfinal` as role `migradb`
- JDBC test values: supplied from the local permission-restricted `.pgpass` to Maven and GlassFish process environments; no secret is recorded
- Application defaults remain unchanged; test overrides verify the exact authorized database identity before any test operations

## Changes in this phase

- Expanded `GlassFishFlowIT` to identify the temporary test article's own row actions and exercise UI insert, modify, and logical delete through the existing JSF forms. It verifies the updated name in PostgreSQL, verifies the logical-delete flag, and removes only its uniquely generated temporary rows in cleanup.
- No production Java, SQL, database schema, view, configuration, or business rule was changed.
- Updated the root changelog and this acceptance record.

## Test evidence

Command, run from `proyectoUII/` with Java 17 and the secure test-only JDBC environment:

```bash
./mvnw clean verify
```

Result: `BUILD SUCCESS`; 8 Surefire tests and 2 Failsafe tests passed, with zero failures/errors/skips.

- Surefire: Facelets namespace inventory, filter behavior, CDI metadata/session bean, and validator contract tests.
- `AccesoDatosIT`: database-constrained JDBC insert, lookup, update, logical delete, and cleanup.
- `GlassFishFlowIT`: login, CDI session persistence across requests, logout/invalidation, anonymous restricted-view response, admin catalog, article UI insert/update/logical-delete, image fetch/decode checks, and test-record cleanup.
- The first `clean verify` invocation without `UII_TEST_JDBC_*` failed fast because no test URL was provided. It performed no database operation. The rerun with the private `.pgpass` values passed; GlassFish was confirmed to have inherited the same test-only environment.
- Database counts after tests remained `articulo=4`, `cliente=1`, `direccion=0`, `usuario=2`, `venta=0`.
- JaCoCo: 45.34% instructions (1032/2276), 43.52% lines (245/563), and 36.40% branches (95/261). Coverage is reported as measured; it is not 100%, and no exclusions or arbitrary threshold were added.

## Deployment, resources, and rollback

- `asadmin version --local` reported Eclipse GlassFish 7.1.1 (commit `8e05816bdc1d25b10d4274e0beea417d4ad412cc`). The final verified WAR was deployed to local `domain1`; the application was listed active.
- After final deployment, `faces/index.xhtml`, `faces/consultarCatalogo.xhtml`, `faces/consultarCatalogo_1.xhtml`, and `faces/consultarCatalogo_2.xhtml` returned HTTP 200. Browser inspection showed all 15 images on the dynamic alternate catalog loaded. In the static catalog, `office2010.jpg` loaded as a 164x212 JPEG; it is byte-identical to `SW00001.jpg`.
- The existing CSS reference to `/images/main.jpg` remains HTTP 404. The maintainer accepted the missing background resource as a visual exception; no substitute was fabricated. This is a known presentation limitation, not a successful resource check.
- GlassFish recorded eight `SEVERE` Facelets diagnostics during the repeated login interactions; they match the previously recorded issue around `rendered` on `f:validateLength`. The login/session integration assertions still passed and the diagnostic did not produce an HTTP failure. The issue was not changed because altering validation behavior is outside this migration's authorized scope.
- WAR inspection found pgJDBC 42.7.15 and its `checker-qual` dependency in `WEB-INF/lib`, with no bundled Jakarta EE/Faces/Servlet/CDI/Tags APIs or implementations supplied by GlassFish.
- Rollback rehearsal: built the previously committed `c4667e3` WAR in a temporary checkout, deployed it over the local application, and confirmed the home route returned HTTP 200. The current verified WAR was then redeployed; the home route and `office2010.jpg` returned HTTP 200. The temporary checkout was removed, and no database state was changed.

## Baseline comparison and remaining risk

- No original-runtime comparison was possible. The source-derived matrix and maintainer exception in [the MIG-00 acceptance review](../specs/001-functional-baseline/baseline/acceptance-review.md) are the accepted reference for this closeout.
- The browser-form update/delete path is now covered in the migrated application; the corresponding original flow is still unobserved.
- Registration submission, client purchase handling, servlet-filter enforcement (the filter is not mapped in `web.xml`), all invalid-input messages, session timeout, and exhaustive visual rendering of all 16 source files remain unverified.
- The browser console reports the missing `main.jpg` background. The original source runtime and original database provenance remain unknown.
- No behavior difference against the original can be ruled out without that runtime/reference evidence. Do not describe this closeout as a proof of complete functional equivalence.

## Gate decision

MIG-07 is **closed with explicit exceptions**: full clean test suite passed, the target server deployment and rollback rehearsal succeeded, and the known visual exception is recorded. The accepted source-derived baseline permits this closure, while the original-runtime comparison and listed unresolved paths remain validation debt. No production deployment was performed.
