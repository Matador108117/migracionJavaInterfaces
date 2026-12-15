# MIG-04 Readiness — Jakarta EE 10 Transition

**Status:** `MIG-05 checks passed; MIG-06 accepted with the maintainer-approved missing-background exception; MIG-07 is closed with documented baseline and visual exceptions.**
**Gate:** MIG-00 is accepted for progression as a source-derived baseline under the 2026-12-15 maintainer exception; original-runtime equivalence remains unproven. MIG-05 passed CDI/session/JDBC checks. MIG-06's corrected routes and available images were checked on GlassFish 7.1.1; the absent CSS background `main.jpg` is the documented visual exception. See [MIG-07 acceptance](./MIG-07_ACCEPTANCE.md).

## Verified starting state

- Current branch history contains MIG-01 through MIG-04 work. Before MIG-04, Java source, views, and SQL matched repository application-source reference `1aadc2b19f9cfa44bba27a3a6ebd3031c8d26d00`; MIG-04 changed Java platform/bean annotations only, leaving views and SQL unchanged. The MIG-00 spec/plan commit `25f69b688fead21a4e13d669cc43f4a92613e6a4` is distinct.
- At phase start, eight Java source files imported `javax.*`; the four managed beans and their EL names/scopes are inventoried in `baseline/source-evidence-map.md`. MIG-04 replaced the Java Faces/Servlet imports and the four managed-bean annotations.
- The 16 versioned XHTML files now use Jakarta Faces/Tags namespaces. The POM uses Jakarta EE API 10.0.0 with `provided` scope and does not declare local JSF/JSTL or `javax.servlet` dependencies.
- At phase start, tests covered one role-predicate unit test and one JDBC query integration test. Later MIG-05/MIG-06/MIG-07 runs cover CDI metadata, filters/validators, login/logout/session behavior, anonymous restrictions, admin catalog access, UI article insert/update/logical-delete, and JDBC CRUD. Not every Faces view or every original-runtime behavior has been compared.
- Existing MIG-03 reports and WAR artifacts are ignored under `target/`; the reported tests were inspected but not rerun during this readiness review.
- The default shell `java` is Temurin 8.0.514; Temurin 17.0.19 is installed and was selected explicitly for the Maven and GlassFish version probes. Use Java 17 explicitly for MIG-04 build verification.
- Local `asadmin version --local` reports Eclipse GlassFish 7.1.1 when run with Java 17; the approved MIG-04 smoke deployment is recorded below. This does not identify the original server/runtime.

## Prior phase gate status

| Phase | Evidence in the current repository | Gate assessment |
|---|---|---|
| MIG-01 | Maven WAR build and wrapper are present; a WAR exists under ignored `target/`. The MIG-00 UI behavior comparison and a successful target-server deployment are not evidenced. | Build work is present; full behavior-preservation gate remains partial. |
| MIG-02 | `maven.compiler.release=17` is configured, and the saved test report properties identify Java 17. | Java 17 build/test work is evidenced; equivalence to the original runtime remains unverified. |
| MIG-03 | Pinned JDBC/test tooling is in `pom.xml`; saved reports show 1 unit and 1 JDBC integration test passing. `CHANGELOG.md` records `clean verify`, PostgreSQL 18.7, and coverage results. The actual original/target database version is still unverified. | MIG-03 implementation and recorded test run are complete as represented in repository history; database-target compatibility and UI equivalence remain unresolved limitations. No phase is being rerun here. |

## Authorization and operational constraints

1. Keep MIG-00 marked `PARTIAL/BLOCKED`; the 2026-12-14 authorization explicitly permits MIG-05/MIG-06 progression but does not approve the baseline or establish behavior equivalence.
2. The current request explicitly authorizes local deployment/testing through MIG-06 in GlassFish 7.1.1. The migrated WAR is currently deployed in local `domain1`; this is not production.
3. Database operations are authorized only in `migradbfinal`. The application retains its original connection defaults; test-only environment overrides require `jdbc:postgresql://localhost:5432/migradbfinal`, role `migradb`, and a non-empty password. Do not run database integration until all three `UII_TEST_JDBC_*` variables are available through a secure local credential mechanism. No password is stored in the repository.
4. Preserve the application-source reference and keep generated `target/` output out of version control.
5. Use the fixed target versions in `docs/MASTER_PLAN.md`; Jakarta EE API must remain `provided`, and GlassFish-provided APIs/implementations must not be bundled.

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
- MIG-05: the four beans were already converted in MIG-04. This phase adds CDI session-bean injection in the login flow and tests the injection metadata; runtime authentication/session and CRUD verification remain blocked pending secure JDBC credentials.
- The maintainer subsequently approved a deployment-only check in `migracionp`: deploy the WAR, verify startup and a basic HTTP response, and do not configure/connect to or modify any database. A later request separately authorized local verification through MIG-06 and database operations only in `migradbfinal`; it does not authorize access to any other database or production deployment.

## Planned MIG-04 boundary

- Atomically replace the compile/runtime API boundary from `javax.*` to Jakarta EE 10 for affected Java imports, platform dependencies, and `web.xml`; do not leave Java source importing `javax.*` against only Jakarta APIs.
- Keep behavior unchanged: do not alter business logic, SQL, messages, validation rules, navigation outcomes, bean names/scopes, filter policy, session timeout, or transaction semantics.
- MIG-06 has changed the Facelets/JSTL namespace URIs in all 16 views/templates. Full rendering, navigation, and form verification remains incomplete.
- Include only the four authorized managed-bean-to-CDI conversions described above; do not pull any other MIG-05 work into MIG-04.
- Do not retry the original legacy WAR on GlassFish 7.1.1. Validate deployment only after the Jakarta transition, as part of MIG-04's initial deployment gate; complete presentation-wide validation in MIG-06.

## MIG-04 implementation and verification record

### Changes made

- Replaced the legacy servlet, JSF, and JSTL compile dependencies with `jakarta.platform:jakarta.jakartaee-api:10.0.0` in `provided` scope; retained pgJDBC 42.7.15 as the runtime dependency.
- Migrated Faces/Servlet imports in the four beans, three validators, and access filter.
- Converted only the four authorized beans to CDI `@Named` and CDI request/session scopes, preserving the existing EL names and scope assignments. No business logic, SQL, filter mapping, or session timeout changed.
- Updated `web.xml` to Servlet 6.0/Jakarta EE 10 and changed the Faces context parameter/servlet class to their Jakarta names. The `/faces/*` mapping, welcome file, and 30-minute timeout remain unchanged.
- Added `BeanMetadataTest` to assert the four EL names and request/session scope annotations.

### Executed build and unit verification

Environment: Eclipse Temurin 17.0.19, Maven Wrapper 3.10.3. Commands:

```bash
export JAVA_HOME=/home/matador1081/.sdkman/candidates/java/17.0.19-tem
export PATH="$JAVA_HOME/bin:$PATH"
./mvnw verify -DskipITs
./mvnw dependency:tree -DoutputFile=target/mig04-dependency-tree.txt
```

Results:

- `verify -DskipITs`: `BUILD SUCCESS`; 14 application sources and 5 test sources compiled; 7 unit tests passed (0 failures/errors/skips). Failsafe integration tests were explicitly skipped, so this run did not access the database.
- Dependency tree: `jakarta.jakartaee-api:10.0.0` is `provided`; pgJDBC 42.7.15 remains compile/runtime. No legacy `javax.servlet`, local JSF, or local JSTL dependency remains.
- WAR inspection: `WEB-INF/lib` contains pgJDBC and its `checker-qual` transitive dependency; no Jakarta EE API, Faces, Servlet, CDI, or Tags API/implementation jar is bundled.
- `web.xml` parses as well-formed XML; the generated WAR contains the Jakarta descriptor and all four migrated bean classes.
- `asadmin version --local` reports Eclipse GlassFish 7.1.1 when invoked with Java 17. This was an installation/version probe only, not an application deployment.

### Authorized deployment smoke test

- Before deployment, `asadmin list-domains --terse` reported `domain1 not running`, and `list-applications --terse` showed no existing applications.
- Started `domain1` and deployed `target/proyectoUII-1.0-SNAPSHOT.war`; GlassFish reported successful deployment as `proyectoUII-1.0-SNAPSHOT`.
- `list-applications --terse` confirmed the web application was active. A single `GET http://localhost:8080/proyectoUII-1.0-SNAPSHOT/` returned HTTP 200 with `text/html;charset=UTF-8`.
- The welcome view and shared template were inspected as static content before the request; they do not invoke the JDBC catalog/login operations. No database was configured, connected, or modified, and no CRUD request was made.
- Stopped `domain1` after the smoke test; a subsequent `list-domains --terse` confirmed it was stopped again. The test application remains deployed in the domain configuration; it was not undeployed.

### Remaining gate items

- **Not run:** Failsafe database integration tests or database-backed application flows. The test-only configuration is restricted to `migradbfinal`, but a secure JDBC credential is not currently available in the local environment.
- **Not established:** login/logout behavior, runtime session/role equivalence, all validators and filter behavior in the server container, database-backed CRUD, or visual/function equivalence. The latest browser checks covered four non-DB-dependent routes; the catalog and CRUD routes were not opened.
- **Initial observed UI issue (subsequently corrected for available assets):** browser requests for existing image assets resolved under `/faces/images/...` and returned HTTP 500 (`ViewHandlingStrategyNotFoundException`). The issue and its final correction are recorded in the MIG-06 image-resource section below.
- Existing compiler warnings in `AccesoDatos.java` concern deprecated boxed-number constructors and are unrelated; they were not changed.

## Subsequent local verification

The later authorized local run used Temurin 17.0.19 and Maven 3.10.3. `./mvnw clean verify -DskipITs` passed seven unit tests, compiled 14 application and 5 test sources, packaged the WAR, and reported 8.56% instruction / 10.16% line coverage. Failsafe was intentionally skipped to avoid the configured connection to a database other than `migradbfinal`.

The PostgreSQL 18.7 custom dump was restored into the preflight-verified empty `migradbfinal` using `pg_restore --single-transaction`. Five tables, zero sequences, 42 validated constraints, and row counts (`articulo` 4, `cliente` 1, `direccion` 0, `usuario` 2, `venta` 0) were recorded. A separate read-only pgJDBC 42.7.15 check connected to this database and returned four article rows; this was not the application's JDBC integration test.

On GlassFish 7.1.1, GETs to the migrated application's index, login, registration, and unauthenticated article-edit views returned HTTP 200; no forms or database-backed operations were run. The login request logged two existing Facelets `SEVERE` diagnostics relating to `rendered` on `f:validateLength`. The original Java EE 6 runtime remains unavailable locally, so these checks do not close MIG-00 or establish equivalence for the original UI flows.

## MIG-05/MIG-06 execution status

- **MIG-05 implementation:** all four beans already had their CDI names/scopes from MIG-04. `LoginJB` now injects the CDI session bean `oIdentificado` rather than constructing a second instance, and stores that instance under the existing session attribute used by `FiltroAcceso`. The original connection defaults are unchanged. Test-only external JDBC configuration rejects targets other than `migradbfinal`/`migradb`.
- **MIG-05 unit evidence:** `./mvnw verify -DskipITs` passed 7 tests, including CDI name/scope and injection metadata. This does not execute CDI injection in a live authenticated request.
- **MIG-05 integration gate:** the later full `./mvnw verify` run passed both Failsafe tests using test-only credentials read from `~/.pgpass` (mode 0600) and scoped to `migradbfinal`/`migradb`. `GlassFishFlowIT` exercised login, session state across requests, the restricted anonymous edit route, admin catalog access, article creation through the JSF form, logout, and session invalidation. `AccesoDatosIT` exercised JDBC insert/read/update/soft-delete and verified cleanup. The earlier missing-credential attempt remains historical, not the current result.
- **MIG-06 implementation:** the old JSF/JSTL namespace URIs were replaced in all 16 XHTML views/templates. `FaceletsNamespaceTest` checks the inventory and namespace declarations. `web.xml` was already Jakarta Servlet 6.0.
- **MIG-06 build/package/tests:** after relocating the Maven root, `cd proyectoUII && ./mvnw clean verify` passed 8 Surefire tests and 2 Failsafe tests and packaged the WAR. The clean JaCoCo report measured 45.04% instructions, 42.98% lines, and 36.40% branches. The prior non-clean root report contained eight JaCoCo sessions and is not the current coverage measurement. `FaceletsNamespaceTest` checks all 16 view/template namespace declarations. WAR inspection found pgJDBC and `checker-qual`, with no bundled Jakarta EE/Faces/Servlet/CDI/Tags APIs or implementations.
- **MIG-06 deployment and HTTP flows:** Eclipse GlassFish 7.1.1 was confirmed and the local application endpoint returned HTTP 200. The integration test submitted JSF login/logout and admin article-creation forms, checked session identity across requests, confirmed the anonymous edit restriction, and verified the created article appeared in the catalog. `migradbfinal` row counts after tests remained articulo 4, cliente 1, direccion 0, usuario 2, venta 0.
- **MIG-06 issue/gate at that verification point:** existing image resources returned HTTP 500 under `/faces/images/...`; routes had not yet been changed. The current correction and remaining resource blockers are documented below. MIG-06 remained partial at that point because not every view was visually checked and modify/delete were not submitted through browser forms.

### Maven project-root correction and image investigation

- The Maven project files and test sources now live under `proyectoUII/`; the existing NetBeans/Ant source layout (`src/java`, `src/conf`, `web`) is preserved and configured relative to that root. The prior root-level `target/` contained ignored generated output; after confirming a clean module build and reports, it was removed to prevent stale artifacts being mistaken for current output. New builds create `proyectoUII/target/`.
- The initial image failures were URL-resolution errors: Facelets used relative values such as `url="images/img11.jpg"`, which the browser resolved below `/faces/`; the `/faces/*` mapping then sent those image requests to `FacesServlet` and returned HTTP 500. The same static assets work from the application context root. Product image paths used the same relative pattern under `imagenes/`. At initial inspection, `consultarCatalogo_1.xhtml` also referenced an absent `imagenes/office2010.jpg`; the file has since been added and verified below.
- After relocation, run Maven commands from `proyectoUII/` (for example `./mvnw clean verify`); the previous root-based commands in earlier phase records describe the commands as executed at that time.

The maintainer's 2026-12-15 request accepts a source-derived MIG-00 baseline for phase progression while retaining original-runtime comparison as validation debt. MIG-05's scoped gate passed. MIG-06 is accepted with the explicitly recorded `main.jpg` exception; this does not assert pixel-for-pixel equivalence with the original runtime.

## MIG-06 image resource correction and acceptance

**Status: `ACCEPTED WITH DOCUMENTED VISUAL EXCEPTION`.**

### Cause and implementation

- Relative `h:graphicImage` URLs were resolved by the browser below `/faces/`, where the FacesServlet mapping treated image requests as Facelets views and returned HTTP 500.
- `h:graphicImage` itself adds the application context path for root-relative URLs. The final implementation uses `/images/...` and `/imagenes/#{...}.jpg` for these components. Plain HTML `<img>` elements in `consultarCatalogo_1.xhtml` use `#{facesContext.externalContext.requestContextPath}` because they do not have the JSF image renderer.
- Product image names and database values were preserved; no SQL, data, CRUD, authorization, navigation, or session behavior was changed.
- Updated views/templates: `top.xhtml`, `right.xhtml`, `bottom.xhtml`, `consultarCatalogo.xhtml`, `consultarCatalogo_1.xhtml`, `consultarCatalogo_2.xhtml`, `articuloEdicion.xhtml`, `login.xhtml`, and `registrarCliente.xhtml`.
- `GlassFishFlowIT` now checks rendered image URLs on the home page, catalog, and authenticated article-edit response. Each is required to remain in the application context, return HTTP 200 with an image content type, and decode through `ImageIO`.

### Executed verification

Environment: Eclipse Temurin 17.0.19, Maven Wrapper 3.10.3, Eclipse GlassFish 7.1.1 (Mojarra 4.0.15), PostgreSQL database `migradbfinal` as role `migradb`. The integration credential was read from the permission-restricted local `.pgpass`; it was not stored or printed.

- `cd proyectoUII && ./mvnw clean verify -DskipITs`: passed; 8 Surefire tests, Failsafe explicitly skipped.
- `cd proyectoUII && ./mvnw clean verify`: passed; 8 Surefire tests and 2 Failsafe tests. Failsafe covered JDBC CRUD with cleanup and the authenticated login/session/authorization/article flow, including image fetch/decode checks on the detail response. An earlier invocation without test environment variables failed before connecting to the database; the secure `.pgpass`-backed invocation passed.
- Clean JaCoCo totals: 45.34% instructions, 43.52% lines, 36.40% branches. Coverage is not 100% and is not being represented as functional equivalence.
- Browser inspection: `index.xhtml` rendered 9 images with nonzero natural dimensions; `consultarCatalogo.xhtml` and `consultarCatalogo_2.xhtml` each rendered 15; login, registration, and the anonymous restricted article-edit route each rendered 11 shared images. The shared templates and existing article images loaded correctly. The authenticated article-edit response passed the Failsafe image checks but was not visually inspected in a browser.
- The repository now contains `web/imagenes/office2010.jpg` (164x212 JPEG, 6,263 bytes). The file is byte-identical to `SW00001.jpg`; the browser rendered it in the static catalog and the endpoint returned HTTP 200 with `image/jpeg`. The filename and article data were not changed.
- The active CSS `#main` background still references `images/main.jpg`, which is not present in the repository and returns HTTP 404. The maintainer explicitly accepted this missing resource as a known visual limitation; no substitute was invented. The browser screenshot showed the catalog and Office image rendering, while the console reported the missing background request.
- The browser and integration checks use context-root image URLs; `/faces/images/...` is no longer generated by the affected views. The GlassFish log still contains historical `ViewHandlingStrategyNotFoundException` entries from requests made before the final correction.

### Acceptance decision

- The original relative-image failure is corrected; existing catalog/product images resolve under the application context and are checked as image responses rather than by HTTP status alone.
- The static and dynamic alternate catalogs were opened in a browser. All 15 images on `consultarCatalogo_2.xhtml` loaded; `office2010.jpg` and its shared template resources loaded on `consultarCatalogo_1.xhtml`. The integration flow additionally checked image fetch/decode on home, catalog, and the authenticated article-edit response.
- Surefire/Failsafe passed 8 unit and 2 integration tests. `migradbfinal` row counts returned to `articulo=4`, `cliente=1`, `direccion=0`, `usuario=2`, `venta=0`.
- The current WAR was explicitly redeployed to local Eclipse GlassFish 7.1.1. The home and alternate catalog routes returned HTTP 200; `office2010.jpg` returned HTTP 200; only the approved missing CSS background remains 404.
- `main.jpg` is accepted as an explicit presentation exception, not marked as a successful image load. Original-runtime visual equivalence and exhaustive visual inspection of all 16 source files remain unproven.
- MIG-06 is closed for progression under this documented exception. The original-runtime comparison remains a final migration risk; no claim of full behavioral equivalence is made.

## MIG-07 regression and closeout

MIG-07 is closed with the exceptions and evidence documented in [MIG-07_ACCEPTANCE.md](./MIG-07_ACCEPTANCE.md). The final clean suite passed 8 Surefire and 2 Failsafe tests, including browser-form article insert/update/logical-delete and JDBC CRUD in `migradbfinal`. The current WAR is deployed on Eclipse GlassFish 7.1.1; a rollback rehearsal to the prior committed WAR and restoration of the current WAR both returned HTTP 200. JaCoCo coverage is 45.34% instructions, 43.52% lines, and 36.40% branches. Original-runtime equivalence remains unverified under the accepted MIG-00 exception.
