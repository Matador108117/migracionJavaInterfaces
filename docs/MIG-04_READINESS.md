# MIG-04 Readiness — Jakarta EE 10 Transition

**Status:** Prepared for review; implementation not started.
**Gate:** Do not change application code, dependencies, build configuration, descriptors, views, or tests for MIG-04 until the maintainer authorizes the conditional MIG-00 progression proposal in `specs/001-functional-baseline/baseline/conditional-acceptance-proposal.md`.

## Verified starting state

- Current branch history contains MIG-01 through MIG-03 work; the current Java source, views, and SQL match repository application-source reference `1aadc2b19f9cfa44bba27a3a6ebd3031c8d26d00`. The MIG-00 spec/plan commit `25f69b688fead21a4e13d669cc43f4a92613e6a4` is distinct.
- Eight Java source files import `javax.*`; the four managed beans and their EL names/scopes are inventoried in `baseline/source-evidence-map.md`.
- Sixteen XHTML files and old JSF/JSTL namespaces are inventoried. `pom.xml` still declares legacy JSF/JSTL artifacts and `javax.servlet` APIs; the local JSF/JSTL dependencies use `system` scope.
- The existing tests cover one role-predicate unit test and one JDBC query integration test. They do not cover Jakarta Faces rendering, servlet filter behavior in a container, CDI, or UI journeys.
- Existing MIG-03 reports and WAR artifacts are ignored under `target/`; the reported tests were inspected but not rerun during this readiness review.

## Prior phase gate status

| Phase | Evidence in the current repository | Gate assessment |
|---|---|---|
| MIG-01 | Maven WAR build and wrapper are present; a WAR exists under ignored `target/`. The MIG-00 UI behavior comparison and a successful target-server deployment are not evidenced. | Build work is present; full behavior-preservation gate remains partial. |
| MIG-02 | `maven.compiler.release=17` is configured, and the saved test report properties identify Java 17. | Java 17 build/test work is evidenced; equivalence to the original runtime remains unverified. |
| MIG-03 | Pinned JDBC/test tooling is in `pom.xml`; saved reports show 1 unit and 1 JDBC integration test passing. `CHANGELOG.md` records `clean verify`, PostgreSQL 18.7, and coverage results. The actual original/target database version is still unverified. | MIG-03 implementation and recorded test run are complete as represented in repository history; database-target compatibility and UI equivalence remain unresolved limitations. No phase is being rerun here. |

## Prerequisites before implementation

1. Record explicit maintainer approval of the conditional MIG-00 progression proposal, including approver/date/scope. Keep MIG-00 marked `PARTIAL/BLOCKED`; do not convert the exception into a baseline pass.
2. Confirm a non-production GlassFish 7.1.1 test environment and safe test-data policy are available before any deployment or database-backed integration test. Current repository evidence does not establish those runtime credentials/configuration or a validated datasource.
3. Preserve the existing application-source reference and verify a clean, reviewed diff before the first MIG-04 code change. Keep generated `target/` output out of version control.
4. Use the fixed target versions in `docs/MASTER_PLAN.md`; verify availability/compatibility before changing manifests. Jakarta EE API must be `provided`; GlassFish-provided Faces/Servlet/CDI/Tags APIs and implementations must not be duplicated in the WAR.

## Planned MIG-04 boundary

- Atomically replace the compile/runtime API boundary from `javax.*` to Jakarta EE 10 for affected Java imports, platform dependencies, and `web.xml`; do not leave Java source importing `javax.*` against only Jakarta APIs.
- Keep behavior unchanged: do not alter business logic, SQL, messages, validation rules, navigation outcomes, bean names/scopes, filter policy, session timeout, or transaction semantics.
- Keep Managed Beans to CDI conversion in MIG-05. Keep Facelets/JSTL namespace conversion and full 16-view rendering verification in MIG-06, unless a demonstrated MIG-04 build/deployment incompatibility requires an explicitly reviewed minimal change.
- Do not retry the original legacy WAR on GlassFish 7.1.1. Validate deployment only after the Jakarta transition, as part of MIG-04's initial deployment gate; complete presentation-wide validation in MIG-06.

## MIG-04 verification gate

Before calling MIG-04 complete, record:

- Java 17 build and relevant automated test results;
- API/dependency tree and WAR inspection showing no bundled server-provided Jakarta EE APIs or implementations;
- focused validation of migrated validators/filter behavior without changing rules;
- a deployment/startup attempt of the migrated WAR on the approved non-production GlassFish 7.1.1 environment, with logs and outcomes;
- differences, limitations, and explicit gate status.

If the target server, database, or required approval is unavailable, stop at the documented blocker. Do not claim that packaging alone proves deployment or functional compatibility. MIG-05 and later phases remain out of scope until MIG-04 passes its gate and receive separate authorization.
