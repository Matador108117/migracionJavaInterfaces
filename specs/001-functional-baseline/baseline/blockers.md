# MIG-00 Blockers and Limitations

1. **Reclassified compatibility limitation:** the original application uses Java EE 6-era `javax.*` APIs and legacy JSF/JSTL dependencies, while GlassFish 7.1.1 implements Jakarta EE 10. The missing `javax.servlet.jsp.tagext.TagSupport` is consistent with that platform mismatch; the record does not isolate every deployment cause. It is not a MIG-00 pass criterion. Preserve the failure record; validate deployment on GlassFish only after the Jakarta transition, beginning with MIG-04 and completing presentation coverage in MIG-06.
2. **Original UI baseline unavailable:** project metadata identifies JDK 1.6 and Tomcat 7.0.27, but the local machine has neither that JDK nor Tomcat/Ant. No original UI flow was executed; the migrated app’s limited GET smoke checks are not a substitute.
3. **Database snapshot restored, provenance partial:** the supplied custom archive restored successfully into the authorized empty `migradbfinal`; five tables and row counts are verified. The archive header names `tiendasw`, but its creator/original environment is unknown.
4. **Application DB flows still blocked:** the unchanged legacy JDBC code has fixed connection details for `tiendasw`, not `migradbfinal`. The existing Failsafe test was skipped rather than risk accessing any other database. No source/configuration change was made to redirect it.
5. **Seed inconsistency:** the checked-in seed has a foreign-key mismatch (`opp` client versus `opp026` user). It was not run because the supplied snapshot already contained the reference tables/data.
6. **Original environment partial:** source config identifies a Tomcat version/path and Java 1.6 platform name; the actual JDK patch, deployed runtime, and original PostgreSQL state are unverified.
7. **Source contradictions/unresolved routes:** registration action, client purchase controls, alternate catalog variants, and filter mapping remain unresolved as documented in `source-journey-matrix.md`.

The prior conditional progression proposal is in `conditional-acceptance-proposal.md`. The current request authorizes local testing through MIG-06 and database operations only in `migradbfinal`; it does not waive phase gates or convert MIG-00 to `PASSED`. None of these entries may be converted to a pass by source inspection or by a successful migration build alone.

