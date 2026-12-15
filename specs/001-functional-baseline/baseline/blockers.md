# MIG-00 Blockers

1. The original WAR uses `javax.*` and contains legacy JSTL/JSF JARs; GlassFish 7.1.1 rejected it with `NoClassDefFoundError` for `javax.servlet.jsp.tagext.TagSupport`.
2. UI login, logout, session, roles, catalog, registration, and CRUD flows could not be executed against the original runtime.
3. The checked-in seed has a foreign-key mismatch: it inserts client `opp` when the corresponding user is `opp026`. The disposable characterization copy used `opp026` for the client and did not modify repository SQL.
4. Exact original Tomcat/JDK/PostgreSQL deployment state remains an external limitation.

