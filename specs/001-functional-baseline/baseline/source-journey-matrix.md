# Source-Derived Journey Matrix

This matrix separates outcomes inferred from the repository from outcomes observed only in the migrated application. No migrated-app observation establishes original-runtime equivalence.

| Case/entry | Source-derived expected outcome | Migrated-app evidence (2026-12-15) | Original comparison |
|---|---|---|---|
| Welcome navigation | `index.xhtml` is the welcome view and exposes site navigation | HTTP 200; shared view rendered; integration checked session-dependent navigation | Not run |
| Login success/failure/error | Login validates submitted credentials and updates identity state on success | Successful login with temporary test account passed through Failsafe; failure/error messages not exercised | Not run |
| Logout/session invalidation | Logout clears the authenticated session state | Logout and subsequent anonymous requests passed; 30-minute timeout was not waited out | Not run |
| Catalog display | Catalog lists articles and exposes controls according to identity/role | Admin catalog rendered, expected controls appeared, product images were fetched and decoded | Not run |
| Administrator add/modify/delete | Editor dispatches insert, modify, and delete through `EdicionArticulo.almacena` | MIG-07 Failsafe passed UI insert, update, and logical delete with database assertions and cleanup; JDBC integration also passed insert/read/update/logical-delete | Not run |
| Client catalog controls | Quantity/checkbox controls are rendered for a client | No confirmed action handler; purchase was not submitted | Not run |
| Client registration | Registration form invokes `clienteRegistrado` | GET rendered; submit not tested; matching action/destination unresolved | Not run |
| Alternate catalog static | `consultarCatalogo_1.xhtml` renders its static Office 2010 listing | Browser rendered the view; `office2010.jpg` loaded as a 164x212 JPEG | Not run |
| Alternate catalog dynamic | `consultarCatalogo_2.xhtml` renders product rows from its declared bindings | Browser returned HTTP 200, showed the catalog, and all 15 `<img>` elements loaded | Not run |
| Access filter | `FiltroAcceso.java` contains the access policy | Restricted edit view rendered for anonymous requests; no filter mapping exists in `web.xml`, so filter enforcement is not established | Not run |
| Login/article validators | Three validators apply the source-defined constraints | Unit contract tests passed; not all invalid values were exercised in browser flows | Not run |

The maintainer accepted this source-derived matrix for MIG-00 progression because the original JDK 1.6/Tomcat 7.0.27 runtime is unavailable. The unknown original outcomes remain explicit validation debt and must not be reported as passed.
