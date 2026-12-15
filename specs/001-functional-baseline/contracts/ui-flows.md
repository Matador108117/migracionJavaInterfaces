# UI and Session Contract Inventory

This contract is a characterization record, not an implementation contract and not evidence of working behavior.

## Entry and Navigation

| Flow | Source evidence | Runtime status |
|---|---|---|
| Welcome | `web.xml` welcome: `faces/index.xhtml`; `index.xhtml` | Unverified |
| Login | `login.xhtml`; `oLogin.login` | Unverified |
| Logout | shared menu/login templates; `oLogin.logout` | Unverified |
| Main catalog | `consultarCatalogo.xhtml`; `oConsArticulos.lista` | Unverified |
| Alternate catalog 1 | `consultarCatalogo_1.xhtml` static form | Unresolved |
| Alternate catalog 2 | `consultarCatalogo_2.xhtml`; may use mismatched property names | Unresolved |
| Article edit | `articuloEdicion.xhtml`; `oEdicion.almacena` | Unverified |
| Registration | `registrarCliente.xhtml`; action `clienteRegistrado` | Unresolved; no matching destination/action found |

## Role Visibility

| State | Source evidence | Runtime status |
|---|---|---|
| Anonymous | `Identificado.isIdentificado()` false | Unverified |
| Client | `Identificado.isCliente()` true for `Cliente` instance | Unverified |
| Administrator | `Identificado.isAdministrador()` true for non-client `Usuario` | Unverified |

## Action Outcomes

| Action | Source handler/outcome | Persistent effect | Runtime status |
|---|---|---|---|
| Login success | `index` | creates session attribute `oIdentificado` | Unverified |
| Login failure | `failure` | none established | Unverified |
| Login exception | `error` | none established | Unverified |
| Logout | invalidates session, returns `index` | session invalidated | Unverified |
| Article insert | `oEdicion.almacena`; article insert SQL | article row insert | Unverified |
| Article modify | `oEdicion.almacena`; article update SQL | article row update | Unverified |
| Article eliminate | `oEdicion.almacena`; article eliminate SQL | article row change/delete source behavior | Unverified |
| Client submit | no confirmed handler | no confirmed effect | Blocked |
| Registration submit | no matching handler/destination | no confirmed effect | Blocked |

## Unresolved Conditions

- Access filter source exists but has no descriptor mapping.
- Alternate catalog page `_1` posts to `compraRealizada.html`, which is not confirmed in the checked-in app.
- Alternate catalog page `_2` uses `oArt.disponible` and `oEdicion.cveArticulo`, while the corresponding main catalog and bean evidence differ.
- The original application may have untracked local NetBeans configuration or deployed database state; neither is source proof.
