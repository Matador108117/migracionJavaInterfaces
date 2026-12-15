# Source-Derived Journey Matrix

| Case/entry | Source evidence | Status |
|---|---|---|
| Welcome navigation | `index.xhtml`, `web.xml` welcome | unverified |
| Login success/failure/error | `login.xhtml`, `LoginJB.login` | unverified |
| Logout/session invalidation | `LoginJB.logout`, session bean | unverified |
| Catalog display | `consultarCatalogo.xhtml`, `ConsultaArticulos.lista` | unverified |
| Administrator add/modify/delete | `consultarCatalogo.xhtml`, `articuloEdicion.xhtml`, `EdicionArticulo.almacena` | unverified |
| Client catalog controls | `consultarCatalogo.xhtml` quantity/check-box controls | unverified; no confirmed purchase handler |
| Client registration | `registrarCliente.xhtml` action `clienteRegistrado` | blocked; no matching destination/action found |
| Alternate catalog static | `consultarCatalogo_1.xhtml` | unresolved; static form posts to `compraRealizada.html` |
| Alternate catalog dynamic | `consultarCatalogo_2.xhtml` | unresolved; mismatched `usuarioEdicion`, `oEdicion.cveArticulo`, and `oArt.disponible` references |
| Access filter | `FiltroAcceso.java` | unresolved; no descriptor mapping |
| Login validators | `ValidarUsuarioNombre`, `ValidarUsuarioPsswd`, `ValidarFechaSalida` | unverified |

No source-only claim is treated as runtime behavior. Any row marked blocked or unresolved requires future execution evidence or documented maintainer resolution.
