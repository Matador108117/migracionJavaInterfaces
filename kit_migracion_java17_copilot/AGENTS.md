# Instrucciones obligatorias para agentes de código

## Objetivo

Migrar la aplicación UII a Java 17 + Jakarta EE 10 + Eclipse GlassFish 7.1.1 sin alterar su comportamiento observable.

## Regla cero: preservar comportamiento

Durante toda la migración quedan prohibidos:
- Cambios en reglas de negocio, cálculos, validaciones o criterios de aceptación.
- Cambios en SQL, nombres de tablas/columnas, orden de resultados o transacciones.
- Cambios en mensajes, textos, códigos de error, redirecciones, navegación o URLs.
- Cambios en nombres EL, scopes, duración de sesión, roles o autorización.
- Cambios visuales, CSS, estructura de formularios o interacción de usuario.
- Limpieza, renombrado, reorganización o refactorización que no sea estrictamente necesaria para compatibilidad.
- Cambios de datos, esquema, configuración de producción o credenciales.

Una mejora detectada se registra como deuda técnica para una iniciativa posterior. No se implementa dentro de esta migración.

## Antes de editar

1. Inspeccionar `git status`, rama, HEAD y estructura real.
2. No sobrescribir cambios del usuario. Si el árbol no está limpio, detenerse y reportarlo.
3. Identificar el commit de línea base y registrar su hash.
4. Leer `docs/migration/MASTER_PLAN.md`, `docs/migration/CHANGELOG_POLICY.md` y `CHANGELOG.md`.
5. Inspeccionar el código real. El diagnóstico es una guía, no reemplaza la evidencia del repositorio.
6. No asumir que una prueba pasa si no se ejecutó.

## Proceso por fase

- Ejecutar únicamente la fase solicitada.
- No empezar la siguiente fase aunque la actual termine antes de lo esperado.
- Cada fase debe producir uno o más commits Conventional Commits.
- Cada commit que cambie build, dependencias, código, configuración, vistas o pruebas debe incluir la actualización correspondiente de `CHANGELOG.md`.
- No crear commits si hay pruebas fallidas, cambios funcionales no explicados, archivos ajenos al alcance o dudas pendientes.
- No hacer `push`, publicar releases, desplegar en producción, modificar bases de datos reales ni alterar secretos.
- No usar `git reset --hard`, `git clean -fd`, `git checkout --`, `git push --force` ni comandos destructivos.
- No modificar ni borrar archivos generados o de usuario sin justificarlo y obtener aprobación.

## Pruebas y evidencia

- Antes de migrar, definir pruebas de caracterización para los flujos existentes.
- Registrar comandos exactos, entorno, resultados y limitaciones.
- Distinguir pruebas unitarias, integración, despliegue y pruebas manuales.
- `mvn verify` es la puerta de validación completa cuando Surefire y Failsafe estén configurados.
- No afirmar que GlassFish funciona solo porque `mvn package` genera un WAR.
- No fijar umbrales de cobertura arbitrarios antes de medir la línea base.
- Toda diferencia de comportamiento es un bloqueo, no una oportunidad para “corregir” el sistema.

## Versiones y dependencias

Destino:
- Java SE 17.
- Jakarta EE 10.
- Eclipse GlassFish 7.1.1.
- Jakarta Faces 4.0.
- Jakarta Servlet 6.0.
- CDI 4.0.
- Jakarta Tags 3.0.
- pgJDBC 42.7.15.
- Maven 3.10.3.
- JUnit 6.1.3 para pruebas nuevas, previa comprobación de compatibilidad con el entorno CI.
- JaCoCo 0.8.16.
- Maven Compiler Plugin 3.16.0.
- Maven Surefire/Failsafe 3.7.0.

Todas las versiones deben quedar explícitas. No usar `LATEST`, `RELEASE`, rangos abiertos, `SNAPSHOT`, milestones, RC ni versiones beta.

`jakarta.platform:jakarta.jakartaee-api:10.0.0` debe tener scope `provided` si se usa para compilar contra la plataforma. No empaquetar APIs o implementaciones Faces/Tags/Servlet/CDI que GlassFish ya proporciona. pgJDBC sí debe estar disponible en runtime según el diseño de datasource finalmente validado.

No introducir Spring, Spring Boot, Hibernate, JPA, nuevas capas, nuevos frameworks ni nuevas dependencias salvo que una incompatibilidad demostrada lo exija y exista aprobación.

## Migración incremental

- Ant → Maven primero, preservando las APIs `javax.*` y el comportamiento.
- Java 17 después, sin migrar todavía a Jakarta si el estado intermedio puede compilarse y probarse.
- Dependencias auxiliares primero, conservando APIs `javax.*` mientras el código las use.
- Sustituir las APIs/dependencias `javax.*` por Jakarta y migrar imports/descriptores en una misma transición atómica; no dejar un build con código `javax.*` y solo APIs `jakarta.*`.
- `javax.*` → `jakarta.*` únicamente al entrar en la fase Jakarta.
- Managed Beans → CDI conservando nombres EL y scopes.
- XHTML y descriptores al final de la transición Jakarta.
- Validación integral en GlassFish 7.1.1 y PostgreSQL de staging.

Si un estado intermedio no puede ejecutarse por incompatibilidad demostrada, documentar el bloqueo y proponer una transición mínima. No simular que la aplicación funciona.

## Commits

Usar Conventional Commits, en español o inglés de forma consistente. Formato:

`<type>(<scope>): <imperative summary>`

Ejemplos:
- `test(baseline): add characterization tests for login and catalog`
- `build(maven): introduce reproducible WAR build`
- `build(java): configure Java 17 compilation`
- `build(deps): align dependencies with Jakarta EE 10`
- `refactor(jakarta): migrate Faces and Servlet APIs`
- `refactor(cdi): replace JSF managed beans with CDI`
- `refactor(facelets): update Jakarta namespaces`
- `test(regression): verify migrated flows on GlassFish 7.1.1`
- `docs(migration): record migration decisions`

No usar `feat` si no se agrega funcionalidad. No usar `fix` para cambios puramente mecánicos de plataforma salvo que realmente se corrija un defecto observable aprobado.

## Changelog

Seguir `docs/migration/CHANGELOG_POLICY.md`. El changelog debe actualizarse en el mismo commit que el cambio que describe. No registrar cambios triviales, secretos ni datos personales.

## Al terminar una fase

Presentar:
1. Fase y objetivo.
2. Archivos añadidos/modificados/eliminados.
3. Cambios técnicos y por qué son imprescindibles.
4. Pruebas ejecutadas con comandos y resultados.
5. Comparación contra la línea base.
6. Riesgos, limitaciones y tareas pendientes.
7. Hash y mensaje de cada commit, si se crearon.
8. Confirmación explícita de que no se inició la siguiente fase.
