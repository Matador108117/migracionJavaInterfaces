# Plan maestro de migración

## 1. Objetivo y alcance

Migrar el proyecto UII desde Java 6 / Java EE 6 / Ant-NetBeans a Java 17 / Jakarta EE 10 / Eclipse GlassFish 7.1.1. El resultado debe conservar el comportamiento observable de la aplicación original.

Incluye build, compatibilidad del lenguaje, dependencias, APIs, CDI, descriptores, Facelets, pruebas y despliegue de staging.

No incluye nuevas funciones, rediseño visual, cambio de reglas de negocio, refactorización de dominio, cambios de esquema, optimización de SQL ni sustitución arquitectónica.

## 2. Evidencia inicial del diagnóstico

El diagnóstico actualizado identifica:
- Build Ant/NetBeans sin `pom.xml` reproducible.
- Java source/target 1.6 y referencias `endorsed`.
- Mojarra 2.1.1-FCS, JSTL 1.1.2 y PostgreSQL JDBC 9.1.
- 8 clases con imports Faces/Servlet, 4 Managed Beans, 3 validadores, 1 filtro.
- `web.xml` de Servlet 3.0 y 16 vistas/plantillas XHTML.
- Seis vistas usan etiquetas JSTL `c:`.
- No se encontraron pruebas automatizadas ni changelog previo.
- La versión de PostgreSQL destino, datasource y configuración de producción no están confirmados.

El agente debe verificar cada dato contra el checkout real. No asumir que el árbol no cambió desde que se elaboró el diagnóstico.

## 3. Stack objetivo fijado

| Componente | Versión |
|---|---|
| Java SE / JDK | 17 LTS, proveedor y patch exactos registrados en `.sdkmanrc` y CI |
| Jakarta EE | 10 |
| Eclipse GlassFish | 7.1.1 |
| Jakarta EE API agregada | `jakarta.platform:jakarta.jakartaee-api:10.0.0`, scope `provided` |
| Jakarta Faces | 4.0, implementación provista por GlassFish |
| Jakarta Servlet | 6.0, provista por GlassFish |
| CDI | 4.0, provista por GlassFish |
| Jakarta Tags | 3.0, implementación provista por GlassFish |
| PostgreSQL JDBC | `org.postgresql:postgresql:42.7.15` |
| Maven | 3.10.3 |
| Maven Compiler Plugin | 3.16.0 |
| Maven Surefire Plugin | 3.7.0 |
| Maven Failsafe Plugin | 3.7.0 |
| JUnit Jupiter | 6.1.3 |
| JaCoCo Maven Plugin | 0.8.16 |
| Packaging | WAR |

Notas:
- Java 17 es la versión del lenguaje/runtime objetivo; la distribución JDK debe elegirse explícitamente (por ejemplo Temurin o Zulu) y fijarse por identificador real en SDKMAN y CI.
- Maven 3.10.3 es la versión de Maven elegida para este plan. No adoptar Maven 4 RC.
- JUnit 6 requiere Java 17 o superior. Si el CI disponible no permite Java 17, no rebajar silenciosamente: registrar el bloqueo y pedir decisión.
- JaCoCo 0.8.16 es release estable; no usar snapshot 0.8.17.
- Fijar también el plugin WAR y Enforcer al elegir sus releases estables; documentar esas versiones en el POM. No dejar plugins sin versión.
- Verificar compatibilidad real con el repositorio Maven Central y el entorno CI antes de introducir cada plugin.
- No empaquetar implementaciones Faces, Servlet, CDI o Tags que GlassFish ya aporta.
- El driver JDBC debe quedar disponible en runtime. Decidir entre empaquetado en WAR o datasource administrado por GlassFish tras inspeccionar el uso actual de `DriverManager`, configuración y operación en staging. No migrar a datasource administrado si eso cambia la configuración o semántica sin validación.

## 4. Fases y puertas de control

### Fase 0. Preparación y línea base funcional

**Objetivo:** congelar y describir el comportamiento actual antes de migrar.

Actividades:
- Confirmar raíz Git, HEAD, rama y árbol limpio.
- Identificar el último commit funcional y guardar su hash.
- Inventariar rutas, pantallas, formularios, parámetros, mensajes, roles, sesiones, validadores, consultas y operaciones CRUD.
- Definir casos de caracterización para login/logout, sesión, permisos, catálogo, altas/ediciones/eliminaciones, validaciones, navegación, persistencia y transacciones.
- Ejecutar el proyecto original en su entorno viable y registrar resultados, capturas o evidencias no sensibles.
- Añadir pruebas automatizadas solo cuando puedan caracterizar la conducta sin modificarla.
- Crear un protocolo de prueba manual para flujos que no puedan automatizarse.
- Registrar limitaciones si no se dispone del JDK, servidor o PostgreSQL originales.

**No hacer:** migrar dependencias, namespaces, beans, SQL o vistas.

**Gate:** existe baseline versionada, casos reproducibles, resultados y lista de incertidumbres. Si no se puede ejecutar el original, la migración queda bloqueada hasta acordar una baseline alternativa.

Commits:
- `docs(baseline): document current application behavior`
- `test(baseline): add characterization tests`

### Fase 1. Ant/NetBeans → Maven, sin migrar APIs

**Objetivo:** obtener un WAR Maven reproducible manteniendo el stack `javax.*` original.

Actividades:
- Crear `pom.xml` con packaging `war`.
- Ubicar `pom.xml` y Maven Wrapper en la raíz del proyecto `proyectoUII/`; conservar el layout Ant `src/java`, `src/conf` y `web` mientras Maven los configura explícitamente.
- Mantener las pruebas automatizadas en `proyectoUII/src/test/java`.
- Declarar versiones de dependencias heredadas necesarias para compilar la etapa intermedia.
- Sustituir aliases globales de NetBeans por dependencias Maven.
- Conservar temporalmente JSF/JSTL/Servlet heredados y el namespace `javax.*`.
- No actualizar aún Faces a 4 ni mover a GlassFish 7.
- Configurar Maven Wrapper y fijar Maven.
- Identificar y documentar cualquier dependencia del classpath Tomcat.

**Gate:** build limpio reproducible desde checkout; WAR y contenido comparados con el artefacto original; pruebas de caracterización sin diferencias.

Commits:
- `build(maven): introduce Maven WAR build`
- `build(maven): add Maven wrapper and pinned plugins`

### Fase 2. Java 17

**Objetivo:** compilar y ejecutar el código compatible con Java 17 sin introducir todavía el cambio Jakarta, si el runtime intermedio lo permite.

Actividades:
- Fijar JDK 17 y `maven.compiler.release=17`.
- Retirar `endorsed.classpath` y referencias de compilación obsoletas cuando ya no sean necesarias.
- Corregir únicamente incompatibilidades de compilación/runtime.
- No reescribir APIs ni lógica de negocio.
- Configurar `.sdkmanrc` con identificadores reales y documentar JDK en CI.

**Gate:** compilación en Java 17, pruebas de caracterización y comparación funcional aprobadas. Si el stack JSF antiguo impide ejecutar la aplicación, registrar evidencia y pasar solo con aprobación al plan de transición mínima.

Commit:
- `build(java): target Java 17`

### Fase 3. Dependencias auxiliares y preparación de pruebas

**Objetivo:** actualizar lo que no rompe todavía el contrato `javax.*` y preparar las herramientas de validación.

Actividades:
- Mantener temporalmente las dependencias JSF/JSTL/Servlet heredadas que necesita el código `javax.*`.
- Actualizar pgJDBC a 42.7.15 solo después de confirmar compatibilidad con la versión real de PostgreSQL.
- Incorporar JUnit 6.1.3, Surefire/Failsafe y JaCoCo 0.8.16 con versiones fijas.
- Configurar `mvn dependency:tree` y análisis del contenido del WAR.
- No introducir todavía `jakarta.jakartaee-api:10.0.0` como sustituto de las APIs `javax.*`.
- No cambiar SQL, datasource ni semántica transaccional.

**Gate:** build reproducible; pruebas existentes ejecutables; driver probado contra PostgreSQL destino o su actualización queda bloqueada/documentada; todavía no se han retirado las APIs `javax.*`.

Commits:
- `build(deps): update PostgreSQL JDBC driver`
- `test(build): configure unit and integration test tooling`

### Fase 4. Transición atómica a Jakarta EE 10, APIs `jakarta.*` y CDI requerido

**Objetivo:** evitar un estado intermedio incoherente en el que el código importe `javax.*` pero solo existan APIs Jakarta, o viceversa.

Actividades:
- En un mismo cambio lógico, sustituir dependencias JSF/JSTL/Servlet antiguas por `jakarta.jakartaee-api:10.0.0` con scope `provided`.
- Migrar imports Faces y Servlet de las clases identificadas.
- Convertir los cuatro Managed Beans existentes a CDI (`@Named`, `RequestScoped` / `SessionScoped`) en la misma transición atómica. Jakarta Faces 4 retiró el soporte nativo de Managed Beans, por lo que conservar `javax.faces.bean.*` impediría un estado Jakarta EE 10 coherente.
- Esta inclusión limitada de la conversión CDI en MIG-04 fue autorizada explícitamente por el mantenedor el 2026-12-14. No incluye otras tareas de MIG-05 y exige preservar los nombres EL, scopes, estado, serialización, logout e invalidación de sesión.
- Adaptar `web.xml` a Servlet 6.0 / Jakarta EE 10.
- Actualizar propiedades y nombres de clases de Faces.
- Asegurar que Faces/Servlet/CDI/Tags son proporcionados por GlassFish y no duplicados en `WEB-INF/lib`.
- Retirar las dependencias JSF/JSTL heredadas del classpath; no dejar código `javax.*` compilando contra únicamente APIs Jakarta.
- Mantener comportamiento de filtros, redirecciones, sesión, errores y validadores.
- No hacer reemplazo global ciego.
- Mantener la conversión de namespaces XHTML/JSTL y la verificación visual de las 16 vistas para MIG-06.

**Gate:** compilación con APIs Jakarta; pruebas de validadores/filtro y contratos de nombres/scopes CDI; inspección del WAR sin APIs/implementaciones provistas por el servidor; despliegue de prueba inicial en GlassFish no productivo aprobado. Rutas y redirecciones deben conservarse donde exista evidencia comparable. Si el código todavía necesita `javax.*`, la fase no se considera completada.

Commit:
- `refactor(jakarta): migrate APIs and required CDI beans`

### Fase 5. Verificación del ciclo de vida CDI

**Objetivo:** verificar de forma dedicada el contrato EL y el ciclo de vida observable de los beans ya migrados en MIG-04. Esta fase no repite cambios de anotaciones ni inicia una segunda migración CDI.

Mapa que debe verificarse en el código:
- `oLogin` / `LoginJB`: request scope.
- `oConsArticulos` / `ConsultaArticulos`: request scope.
- `oIdentificado` / `Identificado`: session scope.
- `oEdicion` / `EdicionArticulo`: session scope.

Actividades:
- Verificar resolución de los cuatro nombres EL y los scopes request/session declarados en la línea base.
- Validar inicialización, estado entre solicitudes, serialización, logout e invalidación de sesión con evidencia de contenedor.
- Comparar los flujos login/logout y permisos con la evidencia aprobada disponible; las garantías faltantes de MIG-00 siguen marcadas como no verificadas.
- No realizar cambios adicionales en beans salvo una incompatibilidad demostrada y una autorización explícita.

**Gate:** CDI activo; expresiones EL resueltas; mismos scopes, estados y permisos; flujos de login/logout y CRUD sin diferencias no aprobadas. MIG-05 no inicia hasta que MIG-04 supere su gate.

Commit:
- `test(regression): verify CDI lifecycle contracts`

### Fase 6. Descriptores, Facelets y GlassFish 7.1.1

**Objetivo:** adaptar la capa de presentación y desplegar en el servidor destino.

Actividades:
- Actualizar URI JSF a `jakarta.faces.html`, `jakarta.faces.core` y `jakarta.faces.facelets`.
- Actualizar JSTL core a `jakarta.tags.core`.
- Revisar las 16 páginas/plantillas; poner atención especial a los seis archivos con `c:choose`, `c:if` o `c:set`.
- Adaptar `web.xml`, servlet mapping, welcome file y timeout conservando sus valores.
- Evaluar `web/META-INF/context.xml`; no copiar configuración Tomcat a GlassFish sin equivalencia comprobada.
- Desplegar en GlassFish 7.1.1 de staging.

**Gate:** 16 vistas renderizadas; navegación, formularios, validaciones, recursos y plantillas comprobados; aplicación arranca sin errores de classloading/CDI/Faces/Tags.

Commit:
- `refactor(facelets): migrate views to Jakarta namespaces`
- `build(deployment): configure GlassFish 7.1.1 deployment`

### Fase 7. Regresión integral y cierre

**Objetivo:** demostrar equivalencia funcional y preparar el despliegue controlado.

Actividades:
- Ejecutar `./mvnw clean verify`.
- Surefire ejecuta pruebas unitarias; Failsafe ejecuta pruebas de integración en `integration-test` y `verify`.
- Desplegar de forma explícita en GlassFish 7.1.1 de staging y ejecutar pruebas HTTP/UI/DB.
- Verificar login/logout, sesión, permisos, catálogo, CRUD, validaciones, transacciones y persistencia.
- Generar JaCoCo; registrar cobertura como dato, no como prueba de equivalencia.
- Comparar resultados contra baseline.
- Documentar procedimiento de despliegue y rollback.
- No desplegar en producción sin autorización humana.

**Gate:** cero diferencias no aprobadas; suite completa aprobada; evidencia archivada; rollback validado; changelog revisado.

Commits:
- `test(regression): verify behavior on GlassFish 7.1.1`
- `docs(release): document deployment and rollback`

## 5. Política de commits

Usar Conventional Commits. Un commit por unidad lógica; una fase puede requerir varios commits. Los commits deben ser pequeños y revisables.

- `docs`: documentación, baseline, decisiones.
- `test`: caracterización, pruebas unitarias, integración o regresión.
- `build`: POM, wrapper, plugins, dependencias, configuración de compilación.
- `refactor`: cambios mecánicos necesarios de namespaces/CDI/Facelets sin cambio funcional.
- `fix`: solo si existe un defecto funcional real, reproducible y expresamente aprobado para corregirse fuera del alcance de equivalencia.

No usar `feat` para esta migración. No mezclar dos fases en un commit. Cada commit debe actualizar changelog en el mismo commit cuando corresponda.

## 6. Comandos de validación mínimos

Durante fases Maven:
```bash
cd proyectoUII
./mvnw -version
./mvnw clean test
./mvnw clean package
./mvnw clean verify
./mvnw dependency:tree
```

Inspección del WAR:
```bash
jar tf target/*.war
```

`package` genera el WAR, pero no sustituye `verify` para pruebas Failsafe. El despliegue en GlassFish debe ser una acción de integración explícita y documentada.

## 7. Condiciones de bloqueo

Detenerse y pedir decisión humana si:
- No existe una baseline funcional confiable.
- El original no puede ejecutarse y no hay entorno alternativo aprobado.
- La versión de PostgreSQL destino o datasource no está confirmada.
- Una actualización obliga a cambiar lógica o contrato.
- Una prueba muestra diferencias.
- GlassFish requiere configuración/secretos no disponibles.
- El cambio exige migración de esquema o datos.
- Hay cambios previos del usuario en el árbol de trabajo.
