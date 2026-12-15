# Source-Derived Component Evidence Map

## Managed beans

| Component | Source | Scope/EL | Source-derived responsibility |
|---|---|---|---|
| `LoginJB` | `proyectoUII/src/java/modelo/jbs/LoginJB.java` | `oLogin`, request | Login/logout and session setup/invalidation |
| `Identificado` | `proyectoUII/src/java/modelo/jbs/Identificado.java` | `oIdentificado`, session | Identified/client/administrator role visibility |
| `ConsultaArticulos` | `proyectoUII/src/java/modelo/jbs/ConsultaArticulos.java` | `oConsArticulos`, request | Loads article list |
| `EdicionArticulo` | `proyectoUII/src/java/modelo/jbs/EdicionArticulo.java` | `oEdicion`, session | Insert, modify, and eliminate article operations |

## Validators and filter

- `modelo.ValidarUsuarioNombre`: username/length validation source
- `modelo.ValidarUsuarioPsswd`: password/length validation source
- `modelo.ValidarFechaSalida`: date validation source
- `modelo.filtro.FiltroAcceso`: session filter source; no filter mapping is present in `proyectoUII/web/WEB-INF/web.xml`

## Descriptor/build

- `proyectoUII/web/WEB-INF/web.xml`: Faces Servlet, `/faces/*`, `faces/index.xhtml` welcome page, 30-minute session timeout
- `proyectoUII/build.xml`: imports NetBeans build implementation
- `proyectoUII/nbproject/project.properties`: Java 1.6-era and local-library evidence; exact runtime unverified

## Database

- `script/creacion.sql`: article, client, sale, address, user tables and foreign keys
- `script/llenado.sql`: seed article, user, and client inserts
- `proyectoUII/src/java/modelo/AccesoDatos.java`: JDBC statement execution and vector transaction commit/rollback behavior

These observations establish source structure only. Deployed schema state, PostgreSQL version, original JDK, application server, and runtime behavior remain unverified.

