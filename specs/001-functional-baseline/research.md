# Phase 0: Research and Baseline Decisions

## Decision 1: Characterization scope

- **Decision**: Characterize all source-indicated user-visible views and actions, with runtime status kept separate from source-derived status.
- **Rationale**: The feature spec requires every XHTML view and each form/navigation/action to be inventoried or marked unresolved.
- **Alternatives considered**: Running only a smoke subset was rejected because SC-001/SC-002 require full in-scope inventory.

## Decision 2: Runtime evidence gate

- **Decision**: MIG-00 passes only after in-scope flows are executed in an approved non-production environment and outcomes are recorded.
- **Rationale**: The constitution and feature specification explicitly prohibit source inspection alone being treated as a runtime pass.
- **Alternatives considered**: Manual source inference was rejected for pass evidence.

## Decision 3: Baseline environment

- **Decision**: Record exact JDK distribution/patch, application server version/configuration, PostgreSQL version/state, database reset procedure, build/run commands, and dates when obtained.
- **Rationale**: The original runtime is part of reproducibility and cannot be guessed.
- **Alternatives considered**: Recording only `Java 1.6/Java EE 6 era` would be insufficient.
- **Current evidence**: `build.xml` uses Ant/NetBeans; `web.xml` is Servlet 3.0-era; exact runtime values are unresolved.

## Decision 4: Database safety

- **Decision**: Future characterization must use a disposable/non-production dataset and a documented reset procedure; no production data or credentials may be used.
- **Rationale**: Article add/edit/delete and registration require persistent writes.
- **Alternatives considered**: Executing writes against production or copying credentials was rejected.

## Decision 5: Test implementation

- **Decision**: This phase creates no application tests or source changes. Baseline test planning may remain as Spec Kit documentation and exact automated-test implementation is not required now.
- **Rationale**: The existing specification limits this workflow to documentation-only and explicitly says no tests are implemented or run.
- **Alternatives considered**: Adding test code now would violate MIG-00 scope.

## Decision 6: Unresolved source conflicts

- **Decision**: Keep alternate catalog views, the registration destination, purchase controls, the unmapped access filter, and mismatched property/action names as blocked or unresolved until runtime evidence resolves them.
- **Rationale**: Contradictory or incomplete source observations must not be repaired or silently presented as supported behavior.
- **Alternatives considered**: Inferring intended behavior was rejected.

## Source Inventory Decisions

- 8 content/pages found: `index.xhtml`, `login.xhtml`, `registrarCliente.xhtml`, `articuloEdicion.xhtml`, and three catalog pages.
- 8 shared Facelets templates found, for 16 XHTML files total.
- 14 Java source files are present under `proyectoUII/src/java`.
- `web.xml` establishes a Faces servlet and `/faces/*` mapping, a `faces/index.xhtml` welcome page, and a 30-minute timeout.
- No filter mapping for `FiltroAcceso` is present in `web.xml`.
- Login, logout, role/session, catalog, article CRUD, validator, and JDBC evidence is source-derived only.
- SQL and seed files describe schema/data, but do not prove deployed database state.

## Outstanding Blockers

1. No approved non-production runtime environment was identified.
2. Original JDK, application server, PostgreSQL version, and deployed database state are unverified.
3. Exact original build/run procedure and deployable artifact are unverified.
4. Runtime reachability of all pages and destinations is unverified.
5. Registration destination `clienteRegistrado` has no matching checked-in destination/action.
6. Client purchase controls lack confirmed server-side processing.
7. Alternate catalog mismatches require runtime/source reconciliation without repair.
