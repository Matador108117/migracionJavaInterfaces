# Changelog

Todos los cambios relevantes de este proyecto se documentan aquí.

## [Unreleased]

### Added
- La acción Enviar del catálogo para clientes genera una descarga PDF con los artículos seleccionados, sus descripciones, cantidades, precios unitarios, subtotales y total. El precio se toma del catálogo cargado en servidor.
- Se añadió la especificación y el plan de caracterización documental MIG-00 para la línea base funcional.
- MIG-00: se registraron la integridad y restauración del snapshot en `migradbfinal`, los conteos de esquema/datos, una consulta JDBC de solo lectura y los GET de humo realizados en GlassFish 7.1.1. La procedencia del dump y los flujos originales de UI siguen sin verificarse.

### Changed
- Se actualizó el README de la raíz con requisitos, comandos de compilación y despliegue local, configuración segura de pruebas y requisitos de entorno para Maven y GlassFish.
- MIG-00: se cerró para progresión con una excepción aprobada por el mantenedor, documentando resultados derivados del código y evidencia de la aplicación migrada; no se afirma equivalencia con el runtime original no disponible.
- MIG-06: se aceptó la corrección de recursos con la excepción visual aprobada para `images/main.jpg`, que sigue ausente y devuelve HTTP 404; `office2010.jpg` ya está presente y se verificó en el catálogo.
- MIG-07: se cerró con excepción documentada para la comparación no disponible contra el runtime original; la matriz fuente y las pruebas migradas no se presentan como prueba de equivalencia.
- MIG-07: se documentaron ocho diagnósticos Facelets `SEVERE` durante interacciones de login, coincidentes con el issue previamente observado de `rendered` en `f:validateLength`; no impidieron las pruebas HTTP/integración y no se modificaron reglas de validación.
- MIG-00: se clasificó el fallo del WAR Java EE 6 (`javax.*`) en GlassFish 7.1.1 (Jakarta EE 10) como limitación de compatibilidad, no como criterio de aceptación de la línea base original. La autorización de progresión condicionada no convierte MIG-00 en aprobada; sigue `PARTIAL/BLOCKED` por la caracterización original de UI pendiente.
- MIG-00: el responsable autorizó progresión condicionada a MIG-04; MIG-00 continúa `PARTIAL/BLOCKED`. La autorización local posterior permite operaciones únicamente en `migradbfinal`; no habilita otras bases ni convierte la línea base original en aprobada.
- MIG-04: el responsable autorizó incorporar la conversión CDI de los cuatro Managed Beans como parte de la transición Jakarta atómica; MIG-05 quedó definido para verificar su ciclo de vida. La autorización inicial de conversión no incluía despliegues ni operaciones de base de datos; aprobaciones locales posteriores tienen alcance separado y limitado.
- MIG-04: se aprobó y ejecutó un despliegue de prueba en `migracionp`; GlassFish 7.1.1 activó la aplicación y la ruta de bienvenida devolvió HTTP 200. El dominio se detuvo al finalizar. En una verificación local posterior, cuatro GET de vistas migradas devolvieron HTTP 200; no se enviaron formularios.
- MIG-04: se migraron imports Faces/Servlet, cuatro beans a CDI conservando nombres EL/scopes, y `web.xml` a Servlet 6.0. En MIG-06 se sustituyeron los namespaces JSF/JSTL en las 16 vistas y plantillas.
- MIG-06: el despliegue inicial en Eclipse GlassFish 7.1.1 evidenció rutas de imagen que devolvían HTTP 500 bajo `/faces/images/...`; la corrección posterior de recursos existentes y los bloqueos pendientes están registrados abajo.
- MIG-01: se concentraron `pom.xml`, Maven Wrapper y pruebas bajo `proyectoUII/`, junto al proyecto NetBeans. Se conservó su layout `src/java`, `src/conf` y `web`; las rutas de Maven se configuran relativas a este directorio. Tras validar el build nuevo, se retiró el `target/` generado obsoleto de la raíz; las salidas actuales se generan bajo `proyectoUII/target/`.
- MIG-06: la investigación inicial confirmó que el navegador resolvía URLs relativas bajo `/faces/`; se cambiaron los recursos existentes a rutas contextualizadas por JSF y por el contexto de la aplicación. En esa revisión inicial faltaban `office2010.jpg` y el fondo CSS `main.jpg`; `office2010.jpg` se añadió posteriormente y `main.jpg` permanece ausente por excepción aprobada.
- MIG-05: se autorizó continuar con MIG-05 y MIG-06 aunque MIG-00 siga parcial; la excepción no aprueba la línea base ni demuestra equivalencia funcional.
- MIG-05: `LoginJB` ahora inyecta el bean CDI de sesión `oIdentificado` y conserva el atributo de sesión usado por el filtro. `AccesoDatos` acepta configuración externa únicamente para `migradbfinal`/`migradb`, mediante variables de entorno; los valores heredados siguen siendo el fallback cuando no se configura el modo de prueba.

### Fixed
- MIG-06: se corrigieron las rutas de imágenes estáticas y de artículos sin cambiar nombres almacenados, SQL ni lógica; `GlassFishFlowIT` valida que las imágenes renderizadas se sirven y decodifican. La excepción vigente es únicamente el fondo CSS ausente `main.jpg`.

### Removed
- Se eliminó la copia redundante del kit de migración, ya que las instrucciones vigentes y la guía de uso están en la raíz del repositorio.

### Build/Deployment
- Se añadió OpenPDF 1.3.32 con alcance de pruebas para verificar el contenido del PDF; el servicio serializa el documento sin dependencias de generación en runtime, ya que JasperReports y OpenPDF dispararon un error del cargador de clases de GlassFish al inicializar `META-INF/MANIFEST.MF`.
- MIG-06: se redesplegó el WAR corregido en Eclipse GlassFish 7.1.1; las vistas afectadas responden y las imágenes existentes cargan desde el contexto de la aplicación.
- MIG-01: se añadió `pom.xml` y Maven Wrapper 3.10.3 para compilar un WAR, manteniendo `javax.*` y las bibliotecas JSF/JSTL heredadas para compilación. El intento con el WAR original falló en GlassFish 7.1.1 por incompatibilidad de plataforma; la validación del WAR migrado corresponde a MIG-04 y MIG-06.
- MIG-02: se configuró Java 17 con `maven.compiler.release=17`, conservando las APIs `javax.*`.
- MIG-04: se sustituyeron las APIs heredadas por `jakarta.jakartaee-api:10.0.0` con scope `provided`; la inspección del WAR no encontró APIs/implementaciones de plataforma duplicadas. El despliegue y smoke test de bienvenida en GlassFish 7.1.1 se ejecutaron con autorización limitada.

### Tests
- Se añadieron pruebas unitarias para contenido, importes y paginación de descripciones largas, y una prueba de integración para la descarga autenticada. `./mvnw clean verify -DskipITs` pasó 14 unitarias; `./mvnw verify` pasó 14 unitarias y 2 de integración, incluida la descarga PDF en GlassFish 7.1.1 con PostgreSQL `migradbfinal`.
- MIG-07: `./mvnw clean verify` pasó con 8 pruebas unitarias y 2 de integración; Failsafe comprobó alta, modificación y baja lógica desde formularios, sesión/login/logout y CRUD JDBC exclusivamente en `migradbfinal`. JaCoCo: 45.34% instrucciones, 43.52% líneas, 36.40% ramas.
- MIG-06: `cd proyectoUII && ./mvnw clean verify` pasó con 8 pruebas Surefire y 2 Failsafe; GlassFish 7.1.1 se redesplegó con el WAR verificado. JaCoCo midió 45.34% de instrucciones, 43.52% de líneas y 36.40% de ramas. Las cuentas de `migradbfinal` permanecieron en sus conteos iniciales.
- MIG-03: se actualizaron pgJDBC a 42.7.15 y se configuraron JUnit 6.1.3, Surefire/Failsafe 3.7.0 y JaCoCo 0.8.16. `./mvnw clean verify` pasó con una prueba unitaria y una integración JDBC contra PostgreSQL 18.7; JaCoCo reportó 7.35% de instrucciones y 9.80% de líneas. La ejecución no valida los flujos UI.
- MIG-04: `./mvnw verify -DskipITs` pasó con 7 pruebas unitarias; las pruebas Failsafe se omitieron. En una verificación local posterior, `./mvnw clean verify -DskipITs` volvió a pasar las 7 pruebas unitarias y JaCoCo reportó 8.56% de instrucciones y 10.16% de líneas. El snapshot se restauró y verificó en `migradbfinal`; pgJDBC 42.7.15 conectó a esa base y ejecutó una consulta de solo lectura. Failsafe y los flujos de la aplicación no se ejecutaron porque la configuración JDBC existente apunta a otra base.
- MIG-05/MIG-06: en la ejecución previa no limpia, `./mvnw verify` pasó 8 pruebas Surefire y 2 Failsafe. Su informe JaCoCo (45.08% instrucciones/44.52% líneas) acumulaba 8 sesiones previas y quedó reemplazado por la medición limpia posterior a la reubicación.
- MIG-05/MIG-06: las pruebas restauraron los conteos de `migradbfinal` a los valores previos: articulo 4, cliente 1, direccion 0, usuario 2 y venta 0. No se validaron visualmente todos los flujos ni las operaciones de modificación/baja mediante formularios; esas limitaciones no se consideran pruebas aprobadas.
- MIG-01/MIG-06: tras mover el POM, wrapper y pruebas, `cd proyectoUII && ./mvnw clean verify` pasó 8 pruebas Surefire y 2 Failsafe. JaCoCo reportó 45.04% de instrucciones, 42.98% de líneas y 36.40% de ramas; no llega a 100%. La cobertura se registra como métrica, no como prueba de equivalencia funcional.
- MIG-06: en la revisión anterior, `./mvnw clean verify` pasó 8 pruebas Surefire y 2 Failsafe; JaCoCo reportó 45.34% de instrucciones, 43.52% de líneas y 36.40% de ramas. Entonces ambos recursos estaban ausentes. La aceptación posterior añadió `office2010.jpg` y aprobó explícitamente la excepción visual de `main.jpg`, según la evidencia actualizada arriba.

---

La versión original de la aplicación no se ha identificado todavía. No se asigna una versión retroactiva hasta verificar tags, manifiestos o el artefacto realmente desplegado.
