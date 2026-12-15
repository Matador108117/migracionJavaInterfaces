# MIG-00 Residual Risks and Limitations

MIG-00 was accepted for progression on 2026-12-15 under the maintainer's explicit source-derived exception. The items below remain unknown or unresolved; acceptance does not turn them into verified original-runtime behavior.

1. **Original UI baseline unavailable:** repository metadata identifies JDK 1.6 and Tomcat 7.0.27, but neither runtime nor Ant is installed locally. No original UI flow was executed, so original-versus-migrated equivalence is not established.
2. **Snapshot provenance partial:** the authorized custom archive restored successfully into `migradbfinal`; five tables, 42 validated constraints, and row counts are recorded. The archive header names `tiendasw`, but its creator and source-environment provenance are unknown.
3. **Registration flow unresolved:** the view references `clienteRegistrado`, but a matching action/destination was not confirmed. The GET view rendered; registration submission was not executed.
4. **Client purchase flow unresolved:** catalog quantity/checkbox controls have no confirmed processing handler. Do not infer successful purchasing from their rendering.
5. **Alternate catalog actions unresolved:** the static view posts to `compraRealizada.html`; the dynamic variant rendered in GlassFish, but its source contains mismatched EL references and purchase behavior was not submitted.
6. **Filter enforcement unresolved:** the filter source is inventoried, but `web.xml` contains no filter mapping. A restricted-view response does not prove servlet-filter enforcement.
7. **Incomplete original-path coverage:** browser-form update/delete, invalid-login/error messages, session timeout, all validator outcomes, and the original deployment process were not compared against the original runtime.
8. **Seed file not executed:** the checked-in seed has a foreign-key mismatch (`opp` client versus `opp026` user). The restored snapshot supplied the reference schema/data, so the seed was not run.

The prior original-WAR deployment failure (`javax.servlet.jsp.tagext.TagSupport` missing on GlassFish 7.1.1) is retained as a Java EE 6/Jakarta EE 10 compatibility record, not an original-runtime test. Application-level JDBC integration is no longer blocked: test-only environment settings target only `migradbfinal`/`migradb`, and the current Failsafe run passed.

The absent CSS background `images/main.jpg` is a separate MIG-06 visual limitation, explicitly accepted by the maintainer; it is not evidence about the original baseline.

