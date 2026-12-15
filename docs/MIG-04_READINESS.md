# MIG-04 Readiness — Jakarta EE 10 Transition

**Status:** `PARTIAL — Jakarta code/build checks passed; container deployment gate blocked pending environment approval.**
**Gate:** The maintainer authorized conditional MIG-00 progression and explicitly authorized including the minimum CDI conversion of the four existing beans in MIG-04. No deployment or database integration test was run.

## Verified starting state

- Current branch history contains MIG-01 through MIG-03 work; the current Java source, views, and SQL match repository application-source reference `1aadc2b19f9cfa44bba27a3a6ebd3031c8d26d00`. The MIG-00 spec/plan commit `25f69b688fead21a4e13d669cc43f4a92613e6a4` is distinct.
- At phase start, eight Java source files imported `javax.*`; the four managed beans and their EL names/scopes are inventoried in `baseline/source-evidence-map.md`. MIG-04 replaced the Java Faces/Servlet imports and the four managed-bean annotations.
- Sixteen XHTML files retain their legacy JSF/JSTL tag namespaces for MIG-06. The POM now uses Jakarta EE API 10.0.0 with `provided` scope and no longer declares local JSF/JSTL or `javax.servlet` dependencies.
- The existing tests cover one role-predicate unit test and one JDBC query integration test. They do not cover Jakarta Faces rendering, servlet filter behavior in a container, CDI, or UI journeys.
- Existing MIG-03 reports and WAR artifacts are ignored under `target/`; the reported tests were inspected but not rerun during this readiness review.
- The default shell `java` is Temurin 8.0.514; Temurin 17.0.19 is installed and was selected explicitly for the Maven and GlassFish version probes. Use Java 17 explicitly for MIG-04 build verification.
- Local `asadmin version --local` reports Eclipse GlassFish 7.1.1 when run with Java 17. This identifies the installed tooling only; the environment approval record does not authorize deployment.

## Prior phase gate status

| Phase | Evidence in the current repository | Gate assessment |
|---|---|---|
| MIG-01 | Maven WAR build and wrapper are present; a WAR exists under ignored `target/`. The MIG-00 UI behavior comparison and a successful target-server deployment are not evidenced. | Build work is present; full behavior-preservation gate remains partial. |
| MIG-02 | `maven.compiler.release=17` is configured, and the saved test report properties identify Java 17. | Java 17 build/test work is evidenced; equivalence to the original runtime remains unverified. |
| MIG-03 | Pinned JDBC/test tooling is in `pom.xml`; saved reports show 1 unit and 1 JDBC integration test passing. `CHANGELOG.md` records `clean verify`, PostgreSQL 18.7, and coverage results. The actual original/target database version is still unverified. | MIG-03 implementation and recorded test run are complete as represented in repository history; database-target compatibility and UI equivalence remain unresolved limitations. No phase is being rerun here. |

## Prerequisites before implementation

1. Retain the recorded, scoped maintainer approval of conditional MIG-00 progression. Keep MIG-00 marked `PARTIAL/BLOCKED`; do not convert the exception into a baseline pass.
2. Confirm a non-production GlassFish 7.1.1 test environment and safe test-data policy are available before any deployment or database-backed integration test. Current repository evidence does not establish those runtime credentials/configuration or a validated datasource.
3. Preserve the existing application-source reference and verify a clean, reviewed diff before the first MIG-04 code change. Keep generated `target/` output out of version control.
4. Use the fixed target versions in `docs/MASTER_PLAN.md`; verify availability/compatibility before changing manifests. Jakarta EE API must be `provided`; GlassFish-provided Faces/Servlet/CDI/Tags APIs and implementations must not be duplicated in the WAR.

## Phase-boundary conflict and resolution

The initial plan could not complete MIG-04 as written without entering MIG-05 work:

- The four current managed beans import `javax.faces.bean.ManagedBean`, `RequestScoped`, or `SessionScoped` (`proyectoUII/src/java/modelo/jbs/{LoginJB,Identificado,ConsultaArticulos,EdicionArticulo}.java`).
- Jakarta Faces 4.0 removed native Managed Beans support, including `@ManagedBean` (official [Jakarta Faces 4.0 release page](https://jakarta.ee/specifications/faces/4.0/), issue #1547). The target Jakarta EE 10 API therefore cannot provide these `javax.faces.bean` annotations.
- The master plan assigns conversion of these four beans to CDI to MIG-05, but MIG-04 requires a coherent `javax.*` to Jakarta API transition and a GlassFish 7.1.1 deployment gate.
- Leaving these imports in place would retain an unsupported `javax.*` dependency and cannot provide a viable Jakarta EE 10 deployment. Replacing them with CDI annotations in MIG-04 required explicit approval to revise the phase boundary; the maintainer granted that approval on 2026-12-14.

## Authorized phase-boundary decision

- Approval: explicit maintainer response on 2026-12-14.
- Scope: include only the required conversion of `LoginJB`, `Identificado`, `ConsultaArticulos`, and `EdicionArticulo` from Faces Managed Beans to CDI as part of MIG-04's atomic Jakarta transition.
- Invariants: preserve EL names, request/session scopes, bean state and serialization, logout/session invalidation, and all business behavior.
- MIG-05: not started; redefined in `docs/MASTER_PLAN.md` as lifecycle/EL verification only, and remains gated by MIG-04 completion.
- The maintainer subsequently approved a deployment-only check in `migracionp`: deploy the WAR, verify startup and a basic HTTP response, and do not configure/connect to or modify any database. Database access and production deployment remain prohibited.

## Planned MIG-04 boundary

- Atomically replace the compile/runtime API boundary from `javax.*` to Jakarta EE 10 for affected Java imports, platform dependencies, and `web.xml`; do not leave Java source importing `javax.*` against only Jakarta APIs.
- Keep behavior unchanged: do not alter business logic, SQL, messages, validation rules, navigation outcomes, bean names/scopes, filter policy, session timeout, or transaction semantics.
- Keep Facelets/JSTL namespace conversion and full 16-view rendering verification in MIG-06, unless a demonstrated MIG-04 build/deployment incompatibility requires an explicitly reviewed minimal change.
- Include only the four authorized managed-bean-to-CDI conversions described above; do not pull any other MIG-05 work into MIG-04.
- Do not retry the original legacy WAR on GlassFish 7.1.1. Validate deployment only after the Jakarta transition, as part of MIG-04's initial deployment gate; complete presentation-wide validation in MIG-06.

## MIG-04 implementation and verification record

### Changes made

- Replaced the legacy servlet, JSF, and JSTL compile dependencies with `jakarta.platform:jakarta.jakartaee-api:10.0.0` in `provided` scope; retained pgJDBC 42.7.15 as the runtime dependency.
- Migrated Faces/Servlet imports in the four beans, three validators, and access filter.
- Converted only the four authorized beans to CDI `@Named` and CDI request/session scopes, preserving the existing EL names and scope assignments. No business logic, SQL, filter mapping, or session timeout changed.
- Updated `web.xml` to Servlet 6.0/Jakarta EE 10 and changed the Faces context parameter/servlet class to their Jakarta names. The `/faces/*` mapping, welcome file, and 30-minute timeout remain unchanged.
- Added `BeanMetadataTest` to assert the four EL names and request/session scope annotations.

### Executed verification

Environment: Eclipse Temurin 17.0.19, Maven Wrapper 3.10.3. Commands:

```bash
export JAVA_HOME=/home/matador1081/.sdkman/candidates/java/17.0.19-tem
export PATH="$JAVA_HOME/bin:$PATH"
./mvnw verify -DskipITs
./mvnw dependency:tree -DoutputFile=target/mig04-dependency-tree.txt
```

Results:

- `verify -DskipITs`: `BUILD SUCCESS`; 14 application sources and 3 test sources compiled; 2 unit tests passed (0 failures/errors/skips). Failsafe integration tests were explicitly skipped, so this run did not access the database.
- Dependency tree: `jakarta.jakartaee-api:10.0.0` is `provided`; pgJDBC 42.7.15 remains compile/runtime. No legacy `javax.servlet`, local JSF, or local JSTL dependency remains.
- WAR inspection: `WEB-INF/lib` contains pgJDBC and its `checker-qual` transitive dependency; no Jakarta EE API, Faces, Servlet, CDI, or Tags API/implementation jar is bundled.
- `web.xml` parses as well-formed XML; the generated WAR contains the Jakarta descriptor and all four migrated bean classes.
- `asadmin version --local` reports Eclipse GlassFish 7.1.1 when invoked with Java 17. This was an installation/version probe only, not an application deployment.

### Remaining gate items

- **Blocked:** deployment/startup verification on GlassFish 7.1.1 because the environment approval record does not authorize deployment there. Tool availability and version detection do not establish deployment authorization.
- **Not run:** Failsafe database integration tests; no approved database operation was made.
- **Not established:** runtime CDI discovery, Facelets rendering, navigation, validator behavior in a container, filter execution, or functional equivalence. The XHTML namespaces and full 16-view validation remain MIG-06 scope.
- Existing compiler warnings in `AccesoDatos.java` concern deprecated boxed-number constructors and are unrelated; they were not changed.

MIG-04 is therefore `PARTIAL/BLOCKED`, not passed. Do not start MIG-05 or any later phase until the remaining MIG-04 gate is approved and completed.
