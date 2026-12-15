# MIG-00 Baseline Records

This directory records the source-derived inventory, migrated-app execution evidence, and explicit acceptance exception for MIG-00.

- Spec/plan commit: `25f69b688fead21a4e13d669cc43f4a92613e6a4`
- Repository application-source reference: `1aadc2b19f9cfa44bba27a3a6ebd3031c8d26d00`; at MIG-00 baseline review, application source, views, and SQL matched this commit. MIG-04 later changed Java API/bean annotations only; views and SQL remain unchanged. The reference does not establish the last deployed or functioning application.
- Scope: documentation and characterization only
- On 2026-12-15, the maintainer accepted a source-derived baseline for progression because the original runtime is unavailable. This is not a claim that original-runtime flows passed or that functional equivalence was established.
- Local application integration runs are restricted to `migradbfinal`; credentials are supplied out of band and are not recorded here.

Source-derived observations are not original-runtime passes. The authorized snapshot was restored and checked in `migradbfinal`; Failsafe integration now exercises the migrated app using test-only external JDBC settings. Original-runtime characterization remains unavailable: the repository identifies JDK 1.6/Tomcat 7.0.27, while neither that runtime nor Ant is installed locally.

