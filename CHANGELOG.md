# Changelog

Todos los cambios relevantes de este proyecto se documentan aquí.

## [Unreleased]

### Added
- Se añadió la especificación y el plan de caracterización documental MIG-00 para la línea base funcional.
- MIG-00: se documentaron el inventario fuente, el snapshot/restauración de una base desechable y el fallo al desplegar el WAR original en GlassFish 7.1.1; la caracterización de flujos UI permanece bloqueada.

### Changed

### Fixed

### Removed

### Build/Deployment
- MIG-01: se añadió `pom.xml` y Maven Wrapper 3.10.3 para compilar un WAR, manteniendo `javax.*` y las bibliotecas JSF/JSTL heredadas para compilación; la ejecución del WAR original en GlassFish 7.1.1 falló y quedó documentada en MIG-00.
- MIG-02: se configuró Java 17 con `maven.compiler.release=17`, conservando las APIs `javax.*`.

### Tests
- MIG-03: se actualizaron pgJDBC a 42.7.15 y se configuraron JUnit 6.1.3, Surefire/Failsafe 3.7.0 y JaCoCo 0.8.16. `./mvnw clean verify` pasó con una prueba unitaria y una integración JDBC contra PostgreSQL 18.7; JaCoCo reportó 7.35% de instrucciones y 9.80% de líneas. La ejecución no valida los flujos UI.

---

La versión original de la aplicación no se ha identificado todavía. No se asigna una versión retroactiva hasta verificar tags, manifiestos o el artefacto realmente desplegado.
