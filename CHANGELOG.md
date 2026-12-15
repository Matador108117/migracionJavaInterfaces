# Changelog

Todos los cambios relevantes de este proyecto se documentan aquí.

## [Unreleased]

### Added
- Se añadió la especificación y el plan de caracterización documental MIG-00 para la línea base funcional.
- MIG-00: se reconcilió el registro de snapshot: el archivo existe, pero su procedencia, restauración y conteos quedan `unverified` por falta de evidencia auditable/autorización. Los flujos UI permanecen sin caracterizar.

### Changed
- MIG-00: se clasificó el fallo del WAR Java EE 6 (`javax.*`) en GlassFish 7.1.1 (Jakarta EE 10) como limitación de compatibilidad, no como criterio de aceptación de la línea base original. Se presentó una propuesta de progresión condicionada; MIG-00 sigue `PARTIAL/BLOCKED` hasta autorización explícita.
- MIG-00: el responsable autorizó progresión condicionada a MIG-04; MIG-00 continúa `PARTIAL/BLOCKED` y la autorización no incluye operaciones de despliegue o base de datos sin aprobación del entorno.
- MIG-04: el responsable autorizó incorporar la conversión CDI de los cuatro Managed Beans como parte de la transición Jakarta atómica; MIG-05 queda para verificación de ciclo de vida y sigue sin iniciar. La autorización no incluye despliegues ni operaciones de base de datos.
- MIG-04: se aprobó y ejecutó un despliegue de prueba en `migracionp`; GlassFish 7.1.1 activó la aplicación y la ruta de bienvenida devolvió HTTP 200. No hubo acceso a base de datos; el dominio se detuvo al finalizar.
- MIG-04: se migraron imports Faces/Servlet, cuatro beans a CDI conservando nombres EL/scopes, y `web.xml` a Servlet 6.0. Las 16 vistas mantienen sus namespaces hasta MIG-06.

### Fixed

### Removed

### Build/Deployment
- MIG-01: se añadió `pom.xml` y Maven Wrapper 3.10.3 para compilar un WAR, manteniendo `javax.*` y las bibliotecas JSF/JSTL heredadas para compilación. El intento con el WAR original falló en GlassFish 7.1.1 por incompatibilidad de plataforma; la validación del WAR migrado corresponde a MIG-04 y MIG-06.
- MIG-02: se configuró Java 17 con `maven.compiler.release=17`, conservando las APIs `javax.*`.
- MIG-04: se sustituyeron las APIs heredadas por `jakarta.jakartaee-api:10.0.0` con scope `provided`; la inspección del WAR no encontró APIs/implementaciones de plataforma duplicadas. El despliegue en GlassFish 7.1.1 no se ejecutó por falta de aprobación del entorno.

### Tests
- MIG-03: se actualizaron pgJDBC a 42.7.15 y se configuraron JUnit 6.1.3, Surefire/Failsafe 3.7.0 y JaCoCo 0.8.16. `./mvnw clean verify` pasó con una prueba unitaria y una integración JDBC contra PostgreSQL 18.7; JaCoCo reportó 7.35% de instrucciones y 9.80% de líneas. La ejecución no valida los flujos UI.
- MIG-04: `./mvnw verify -DskipITs` pasó con 7 pruebas unitarias; las pruebas Failsafe se omitieron para evitar acceso a una base sin aprobación. `dependency:tree`, la inspección del WAR y el parseo de `web.xml` no detectaron APIs Jakarta empaquetadas ni referencias `javax.*` en Java/descriptores.

---

La versión original de la aplicación no se ha identificado todavía. No se asigna una versión retroactiva hasta verificar tags, manifiestos o el artefacto realmente desplegado.
