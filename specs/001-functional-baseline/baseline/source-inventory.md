# Source-Derived XHTML Inventory

Status values: `reachable`, `duplicated/alternate`, `orphaned`, `unresolved`.

## Content views

| View | Classification | Source evidence |
|---|---|---|
| `proyectoUII/web/index.xhtml` | unresolved | Welcome composition and index content; runtime reachability unverified |
| `proyectoUII/web/login.xhtml` | unresolved | Login form, EL actions, validators, and JSTL role branch |
| `proyectoUII/web/registrarCliente.xhtml` | unresolved | Registration form submits `clienteRegistrado`; no matching destination/action found |
| `proyectoUII/web/articuloEdicion.xhtml` | unresolved | Insert/modify/delete branches for the session bean |
| `proyectoUII/web/consultarCatalogo.xhtml` | unresolved | Dynamic catalog and role-dependent article actions |
| `proyectoUII/web/consultarCatalogo_1.xhtml` | duplicated/alternate | Static catalog with `compraRealizada.html` form action |
| `proyectoUII/web/consultarCatalogo_2.xhtml` | duplicated/alternate | Dynamic alternate catalog using mismatched names such as `usuarioEdicion` and `oEdicion.cveArticulo` |

## Shared Facelets templates

| View | Classification | Source evidence |
|---|---|---|
| `proyectoUII/web/WEB-INF/facelets/templates/top.xhtml` | unresolved | Shared top region |
| `proyectoUII/web/WEB-INF/facelets/templates/right.xhtml` | unresolved | Shared right region |
| `proyectoUII/web/WEB-INF/facelets/templates/plantillaIndex.xhtml` | unresolved | Index layout template |
| `proyectoUII/web/WEB-INF/facelets/templates/plantilla.xhtml` | unresolved | Main layout template |
| `proyectoUII/web/WEB-INF/facelets/templates/pie.xhtml` | unresolved | Shared footer |
| `proyectoUII/web/WEB-INF/facelets/templates/menu.xhtml` | unresolved | Shared navigation/menu |
| `proyectoUII/web/WEB-INF/facelets/templates/login.xhtml` | unresolved | Shared login region |
| `proyectoUII/web/WEB-INF/facelets/templates/encabezado.xhtml` | unresolved | Shared header |
| `proyectoUII/web/WEB-INF/facelets/templates/bottom.xhtml` | unresolved | Shared lower region |

All classifications are source-derived. Runtime reachability remains unverified.

