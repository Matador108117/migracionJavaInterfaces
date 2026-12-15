# MIG-00 Blockers and Limitations

1. **Reclassified compatibility limitation:** the original application uses Java EE 6-era `javax.*` APIs and legacy JSF/JSTL dependencies, while GlassFish 7.1.1 implements Jakarta EE 10. The missing `javax.servlet.jsp.tagext.TagSupport` is consistent with that platform mismatch; the record does not isolate every deployment cause. It is not a MIG-00 pass criterion. Preserve the failure record; validate deployment on GlassFish only after the Jakarta transition, beginning with MIG-04 and completing presentation coverage in MIG-06.
2. **UI baseline unavailable:** login/logout, session, role enforcement, catalog, validators, registration, client controls, and article CRUD were not executed end-to-end against the original runtime. This remains a limitation even if the maintainer authorizes the proposed conditional progression.
3. **Database evidence reconciled to its limits:** the referenced dump file exists (10,275 bytes; filesystem mtime 2026-12-14 21:51 local), but this does not prove its source, consistency, authorization, restoration, or restored counts. The historical restore/count claims are now `unverified`; no database was accessed to resolve them.
4. **Seed inconsistency:** the checked-in seed has a foreign-key mismatch (`opp` client versus `opp026` user). A prior disposable characterization copy reportedly used `opp026`; repository SQL was not changed. This does not establish deployed data or runtime behavior.
5. **Original environment unknown:** exact original JDK, server/runtime, PostgreSQL version and deployed state, datasource configuration, and build/deploy procedure remain unverified.
6. **Source contradictions/unresolved routes:** registration action, client purchase controls, alternate catalog variants, and filter mapping remain unresolved as documented in `source-journey-matrix.md`.

The conditional progression proposal is in `conditional-acceptance-proposal.md`. Its recorded authorization was limited to MIG-04; it does not authorize database access or MIG-05/MIG-06. None of these entries may be converted to a pass by source inspection or by successful migration builds alone.

