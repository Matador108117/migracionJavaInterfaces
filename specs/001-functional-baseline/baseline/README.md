# MIG-00 Baseline Records

This directory records source-derived inventory and future runtime characterization evidence for MIG-00.

- Spec/plan commit: `25f69b688fead21a4e13d669cc43f4a92613e6a4`
- Repository application-source reference: `1aadc2b19f9cfa44bba27a3a6ebd3031c8d26d00`; at MIG-00 baseline review, application source, views, and SQL matched this commit. MIG-04 later changed Java API/bean annotations only; views and SQL remain unchanged. The reference does not establish the last deployed or functioning application.
- Scope: documentation and characterization only
- This directory does not itself authorize application startup, deployment, database writes, source changes, or progression to another migration phase; only separately recorded, scoped approvals apply.

Source-derived observations are not runtime passes. The authorized snapshot was restored and checked in `migradbfinal`, but original-runtime characterization remains blocked: the repository identifies a JDK 1.6/Tomcat 7.0.27 configuration, while neither that runtime nor Ant is installed locally. App-level database flows also remain blocked because the unchanged application uses a different fixed JDBC target.

