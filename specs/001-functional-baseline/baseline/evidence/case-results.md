# MIG-00 Case Results

## Environment

- Snapshot: `/home/matador1081/.copilot/session-state/1d3140ff-fab3-4e10-a3af-f6bf0f971460/files/mig00-tiendasw-initial.dump`
- Database snapshot state: 2 users, 1 client, 4 articles
- Snapshot restoration: verified in separate `tiendasw_restored` database
- Restored counts: 2 users, 1 client, 4 articles
- Original WAR: `proyectoUII/dist/proyectoUII.war`
- Server attempted: Eclipse GlassFish 7.1.1

## Results

| Case | Status | Evidence |
|---|---|---|
| Disposable database snapshot and restoration | passed | Snapshot created and restored into a separate database; counts matched |
| Original WAR deployment on GlassFish 7.1.1 | failed/blocked | Deployment failed with missing `javax.servlet.jsp.tagext.TagSupport`; application was not started |
| Login/logout/UI/session/catalog/CRUD | unverified | No runnable original runtime was available; the target server rejected the legacy WAR |
| SQL/schema inventory | source-derived | Source and seed scripts inspected; no source SQL was modified |

No credentials or personal data are reproduced in this report.

