# MIG-00 Case Results

## Environment

- Snapshot: `/home/matador1081/.copilot/session-state/1d3140ff-fab3-4e10-a3af-f6bf0f971460/files/mig00-tiendasw-initial.dump`
- Snapshot format: PostgreSQL custom archive, database header `tiendasw`, dump/database tools 18.7, archive timestamp 2026-12-14 21:51:36 CST, 28 TOC entries
- Snapshot size and SHA-256: 10,275 bytes; `a9ad81c4198404f19e313c61f1fa1cefe70442cc1a2b6e338af6f8e8f74865a9`
- Authorized destination: `migradbfinal`, owner/role `migradb`; verified empty immediately before restore
- Original WAR: `proyectoUII/dist/proyectoUII.war`
- Original build metadata: NetBeans/Ant; source properties identify JDK 1.6 and a configured Tomcat 7.0.27 path. Neither Ant nor that runtime is installed locally.
- Target server used for migrated-app smoke checks: Eclipse GlassFish 7.1.1; GlassFish 8.0.5 was also identified locally but was not used for target validation.

## Results

| Case | Status | Evidence |
|---|---|---|
| Snapshot integrity | passed | `file`, SHA-256, and `pg_restore --list` succeeded; the custom archive contains five tables and data sections |
| Snapshot restoration | passed | After confirming `current_database=migradbfinal`, `current_user=migradb`, owner `migradb`, and zero user tables/sequences, `pg_restore --no-password --exit-on-error --single-transaction --no-owner --no-acl --host=localhost --port=5432 --username=migradb --dbname=migradbfinal --verbose <dump>` completed successfully |
| Restored schema/data | passed | Five tables; zero sequences; 42 constraints present and validated, including four foreign keys. Counts: `articulo` 4, `cliente` 1, `direccion` 0, `usuario` 2, `venta` 0. The historical reference counts for articles, clients, and users match |
| pgJDBC connectivity | passed | pgJDBC 42.7.15 connected to `migradbfinal` as `migradb`; a read-only query returned the database identity and four article rows. No password was printed or stored |
| Fresh Java 17 build/unit suite | passed, partial gate | `./mvnw clean verify -DskipITs`: 14 application sources and 5 test sources compiled; seven unit tests passed, zero failures/errors/skips; WAR packaged. Failsafe integration tests were intentionally skipped because the existing application/test configuration targets a different hard-coded database |
| Migrated application HTTP smoke | passed, partial gate | On GlassFish 7.1.1, GETs to `faces/index.xhtml`, `faces/login.xhtml`, `faces/registrarCliente.xhtml`, and unauthenticated `faces/articuloEdicion.xhtml` returned HTTP 200; expected login/registration/restricted-edit content rendered. No forms were submitted |
| Login/logout, catalog, CRUD, persisted effects | blocked/unverified | The original runtime is unavailable; the current application JDBC source has fixed connection details for a different database. It was not redirected to or used against any database other than `migradbfinal` |
| Original WAR deployment on GlassFish 7.1.1 | recorded compatibility failure | A prior attempt failed with missing `javax.servlet.jsp.tagext.TagSupport`; it was not retried. The Java EE 6/Jakarta EE 10 mismatch is a compatibility limitation, not an original-runtime test |
| SQL/schema inventory | source-derived | Repository SQL inspected; scripts were not run because the restored snapshot already supplied the reference schema/data. No SQL or application source was modified |

The snapshot header identifies `tiendasw` as its source database, but the creator, original environment, and production/non-production provenance are not independently established. No record-level personal data or credentials are reproduced here.

## Review classification (2026-12-14)

- The authorized local restoration and resulting database structure/counts are **verified**. Snapshot creator and source-environment provenance remain **unverified**.
- The JDBC smoke is a direct pgJDBC connectivity/query check, not execution of the application's `AccesoDatos` integration test or proof of UI persistence behavior.
- The GlassFish 7.1.1 failure remains a **recorded compatibility failure**, not a requirement to run the original Java EE 6 WAR on a Jakarta EE 10 server.
- Runtime rendering was checked only for the four listed GET requests; no login, logout, catalog, session-state transition, role-protected action, or database write flow was executed.
- The login GET logged two Facelets `SEVERE` diagnostics because `rendered` is present on `f:validateLength`; the page still returned HTTP 200. The view was not changed during this baseline pass.

