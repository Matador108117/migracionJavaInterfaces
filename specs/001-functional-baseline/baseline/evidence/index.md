# MIG-00 Evidence Index

- Snapshot artifact: custom PostgreSQL dump `mig00-tiendasw-initial.dump`, source header `tiendasw`, 10,275 bytes, SHA-256 `a9ad81c4198404f19e313c61f1fa1cefe70442cc1a2b6e338af6f8e8f74865a9`; provenance of the source environment remains unverified
- Server log: `/home/matador1081/apps/glassfish7/glassfish/domains/domain1/logs/server.log`
- Database result: restored successfully to `migradbfinal` after an identity/emptiness preflight; five tables, zero sequences; row counts are recorded in `case-results.md`
- JDBC result: pgJDBC 42.7.15 read-only query connected to `migradbfinal` as `migradb`
- HTTP result: migrated WAR GET requests for index, login, registration, and the unauthenticated edit restriction returned HTTP 200 on GlassFish 7.1.1
- Original WAR result: historical 404 after failed deployment; retained as a Java EE 6/Jakarta EE 10 compatibility limitation
- Repository source inventory: `source-inventory.md`
- Component evidence: `source-evidence-map.md`
- Journey matrix: `source-journey-matrix.md`
- Blockers: `blockers.md`
- Final local verification (2026-12-15): `case-results.md` records the successful clean build, 8 Surefire tests, 2 Failsafe tests, GlassFish 7.1.1 redeployment, UI/JDBC checks, JaCoCo totals, and the missing `main.jpg` exception
- Acceptance decision: `acceptance-review.md` records the maintainer-approved source-derived MIG-00 exception and explicitly states that original-runtime equivalence is unproven

