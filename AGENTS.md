# Instrucciones obligatorias para agentes de código

## Objetivo

Mantener y evolucionar la aplicación UII, cuya migración a Java 17, Jakarta EE 10 y Eclipse GlassFish 7.1.1 se considera finalizada.

El objetivo actual es desarrollar nuevas funcionalidades, corregir defectos autorizados, ampliar las pruebas y mantener la compatibilidad con la arquitectura tecnológica existente.

La aplicación debe conservar su comportamiento actual, excepto en los puntos donde una nueva funcionalidad o corrección haya sido solicitada y aprobada explícitamente.

## Regla cero: preservar la funcionalidad existente

Durante el desarrollo quedan prohibidos los cambios no solicitados en:

- Reglas de negocio existentes.
- Cálculos, validaciones y criterios de aceptación.
- Consultas SQL, nombres de tablas y columnas.
- Orden de resultados y comportamiento transaccional.
- Mensajes, códigos de error, redirecciones, navegación y URLs.
- Nombres EL, scopes CDI, duración de sesión, roles y autorización.
- Estructura visual, CSS, formularios e interacciones existentes.
- Configuración de producción, credenciales y datos reales.

Se permiten modificaciones cuando sean estrictamente necesarias para implementar la funcionalidad solicitada, siempre que estén justificadas, delimitadas y cubiertas por pruebas.

Una mejora que no forme parte del alcance solicitado debe registrarse como deuda técnica y no implementarse automáticamente.

## 1. Antes de editar

1. Inspeccionar `git status`, rama actual, HEAD y estructura del proyecto.
2. No sobrescribir cambios del usuario. Si el árbol de trabajo no está limpio, detenerse y reportarlo.
3. Identificar y registrar el commit de referencia.
4. Leer los documentos de arquitectura y mantenimiento disponibles, incluyendo:
   - `README.md`
   - `docs/MASTER_PLAN.md`, si sigue vigente.
   - `docs/CHANGELOG_POLICY.md`
   - `CHANGELOG.md`
   - Documentación específica de la funcionalidad que se modificará.
5. Inspeccionar el código real antes de proponer cambios.
6. Identificar las clases, vistas, servicios, tablas y pruebas involucradas.
7. No asumir que una funcionalidad existe o que una prueba pasa sin comprobarlo.
8. No reconstruir ni modificar la migración tecnológica salvo que se solicite expresamente.

## 2. Desarrollo por funcionalidad

Cada solicitud debe tratarse como una unidad de trabajo independiente.

Antes de implementar:

1. Definir el objetivo funcional.
2. Identificar el flujo actual relacionado.
3. Determinar qué componentes necesitan modificarse.
4. Identificar las dependencias adicionales necesarias.
5. Evaluar los riesgos de compatibilidad.
6. Definir los criterios de aceptación y las pruebas.
7. Establecer qué elementos quedan explícitamente fuera del alcance.

Implementar únicamente la funcionalidad solicitada.

No iniciar funcionalidades adicionales por iniciativa propia.

Si se detecta una modificación necesaria que no estaba contemplada, explicar su necesidad y solicitar aprobación antes de realizarla.

## 3. Arquitectura y tecnologías

La aplicación utiliza el siguiente stack objetivo:

- Java SE 17.
- Jakarta EE 10.
- Eclipse GlassFish 7.1.1.
- Jakarta Faces 4.0.
- Jakarta Servlet 6.0.
- CDI 4.0.
- Jakarta Tags 3.0.
- pgJDBC 42.7.15.
- Maven 3.10.3.
- JUnit 6.1.3 para pruebas nuevas, previa verificación de compatibilidad con el entorno CI.
- JaCoCo 0.8.16.
- Maven Compiler Plugin 3.16.0.
- Maven Surefire/Failsafe 3.7.0.
- PostgreSQL como motor de base de datos.

Las versiones deben permanecer explícitas y reproducibles.

No introducir versiones dinámicas, `LATEST`, `RELEASE`, rangos abiertos, `SNAPSHOT`, milestones, RC ni versiones beta.

### Restricciones arquitectónicas

- Mantener Jakarta EE como plataforma empresarial.
- Utilizar CDI para administrar Beans e inyectar dependencias.
- Mantener Jakarta Faces y XHTML/Facelets para las vistas.
- Mantener la estructura Maven existente.
- Conservar el modelo JDBC actual, salvo aprobación expresa de un cambio arquitectónico.
- No introducir Spring, Spring Boot, Hibernate, JPA u otros frameworks sin justificación técnica y aprobación.
- No crear capas arquitectónicas nuevas si la funcionalidad puede integrarse correctamente en las existentes.
- No duplicar lógica de negocio.
- Mantener la separación entre presentación, lógica de aplicación, acceso a datos y servicios especializados.

Las dependencias proporcionadas por GlassFish deben conservar el scope `provided` cuando corresponda.

No empaquetar implementaciones de Faces, Servlet, CDI o Tags que ya proporciona el servidor.

Las nuevas dependencias deben:
1. Tener una justificación funcional o técnica.
2. Ser compatibles con Java 17.
3. Ser compatibles con Jakarta EE 10 y GlassFish 7.1.1.
4. Tener versiones explícitas.
5. Ser verificadas mediante compilación, pruebas y despliegue cuando corresponda.

## 4. Compatibilidad funcional

Las nuevas funcionalidades no deben modificar indirectamente los flujos existentes.

Antes de modificar una clase compartida:

- Identificar todos sus consumidores.
- Revisar sus métodos públicos y propiedades utilizadas mediante EL.
- Comprobar los scopes CDI y el ciclo de vida de los Beans.
- Revisar sus interacciones con la sesión HTTP.
- Identificar las consultas SQL y operaciones de persistencia relacionadas.
- Determinar si los cambios pueden afectar otros módulos.

Cuando sea posible, implementar las nuevas funcionalidades mediante componentes independientes que reutilicen los servicios y modelos existentes.

No duplicar información ni crear mecanismos alternativos de persistencia sin una necesidad demostrada.

## 5. Base de datos y persistencia

- No modificar datos reales ni esquemas de producción.
- No ejecutar migraciones destructivas.
- No modificar tablas, columnas, relaciones o restricciones sin autorización.
- No cambiar consultas SQL existentes por conveniencia.
- Utilizar las conexiones y convenciones de acceso a datos del proyecto.
- Probar las nuevas operaciones exclusivamente en una base de datos de desarrollo o staging.
- Documentar cualquier modificación de esquema.
- Mantener la integridad transaccional y la consistencia de los datos.

Toda modificación de base de datos debe incluir:
- Justificación.
- Script SQL versionado.
- Procedimiento de aplicación.
- Procedimiento de reversión.
- Evidencia de pruebas.

Si una funcionalidad puede implementarse sin modificar el esquema existente, evaluar primero esa alternativa.

## 6. Pruebas y evidencia

Toda funcionalidad nueva debe contar con pruebas acordes con su alcance.

Distinguir claramente entre:

- Pruebas unitarias.
- Pruebas de integración.
- Pruebas de persistencia.
- Pruebas de interfaz.
- Pruebas de despliegue.
- Pruebas manuales.

Antes de modificar el sistema, ejecutar las pruebas existentes que sean relevantes y registrar su estado como referencia.

Después de implementar:

1. Ejecutar las pruebas unitarias.
2. Ejecutar las pruebas de integración.
3. Ejecutar `mvn verify` cuando el proyecto tenga configurada la ejecución de Surefire y Failsafe.
4. Generar y revisar el reporte JaCoCo.
5. Ejecutar pruebas en GlassFish 7.1.1 cuando la funcionalidad dependa del entorno del servidor.
6. Verificar que los flujos existentes relacionados continúen funcionando.

No afirmar que una prueba pasa si no se ejecutó.

No utilizar la cobertura como único indicador de calidad.

No establecer objetivos arbitrarios de cobertura sin considerar la línea base y el alcance del cambio.

## 7. Seguridad y autorización

Toda nueva funcionalidad debe respetar los mecanismos de autenticación y autorización existentes.

- No exponer información de clientes a usuarios no autorizados.
- No confiar en valores enviados desde XHTML o JavaScript para cálculos sensibles.
- Validar las operaciones en el servidor.
- Comprobar que el usuario tenga autorización para consultar o modificar los recursos solicitados.
- Evitar exponer credenciales, información de conexión o trazas internas.
- No almacenar información sensible en archivos temporales accesibles públicamente.

Las nuevas rutas, servlets y endpoints deben integrarse con los controles de seguridad existentes.

## 8. Archivos y recursos nuevos

Los archivos nuevos deben ubicarse de acuerdo con la estructura Maven y las convenciones existentes.

Antes de añadir recursos:

- Revisar si ya existe un componente equivalente.
- Evitar duplicados.
- Mantener una nomenclatura coherente.
- Comprobar que los recursos se incluyan correctamente en el WAR.
- Verificar que las rutas sean compatibles con GlassFish.

Los archivos generados durante compilación, pruebas o ejecución no deben incorporarse al repositorio salvo que exista una justificación explícita.

## 9. Funcionalidades que generan documentos o archivos

Cuando una funcionalidad requiera generar documentos, reportes o archivos:

- Separar la generación del documento de la lógica de negocio.
- Reutilizar los datos persistidos y validados por el sistema.
- No generar documentos con datos ficticios o valores enviados sin validar desde el cliente.
- Mantener consistencia entre el documento y el registro almacenado.
- Evitar que una solicitud de descarga ejecute nuevamente una operación de negocio.
- Gestionar errores y recursos correctamente.
- Comprobar que el archivo generado pueda abrirse y que su contenido sea correcto.

Las bibliotecas de generación de documentos, como JasperReports, pueden incorporarse cuando sean necesarias, después de comprobar su compatibilidad con el entorno.

## 10. Commits

Cada unidad funcional debe producir uno o más commits Conventional Commits.

Formato:

`<type>(<scope>): <imperative summary>`

Tipos recomendados:

- `feat`: nueva funcionalidad.
- `fix`: corrección de un defecto.
- `test`: incorporación o modificación de pruebas.
- `refactor`: reorganización interna sin cambio funcional.
- `build`: cambios de dependencias o configuración de compilación.
- `docs`: documentación.
- `chore`: mantenimiento general.

Ejemplos:

- `feat(reports): add reservation receipt PDF generation`
- `feat(reservations): expose reservation details for receipts`
- `test(reports): add PDF generation tests`
- `fix(reservations): validate reservation ownership`
- `build(deps): add JasperReports dependency`
- `docs(reports): document receipt generation`

Cada commit que modifique código, dependencias, configuración, vistas o pruebas debe incluir la actualización correspondiente de `CHANGELOG.md`, siguiendo `docs/CHANGELOG_POLICY.md`.

No crear commits si:
- Hay pruebas fallidas sin explicación y aprobación.
- Existen cambios funcionales no solicitados.
- Hay archivos ajenos al alcance.
- Existen dudas importantes sobre el comportamiento esperado.

No realizar `push` ni publicar releases sin autorización.

## 11. Git y seguridad operativa

- No modificar `master` directamente.
- Crear una rama de trabajo por funcionalidad.
- No sobrescribir cambios existentes del usuario.
- No utilizar `git reset --hard`.
- No utilizar `git clean -fd`.
- No utilizar `git checkout --`.
- No utilizar `git push --force`.
- No modificar secretos, credenciales ni configuración de producción.
- No desplegar en producción.
- No ejecutar operaciones destructivas sobre bases de datos reales.

Los cambios deben poder revisarse y revertirse de forma independiente.

## 12. Criterios de aceptación

Una funcionalidad se considera terminada cuando:

1. Cumple los requisitos solicitados.
2. Se integra con la arquitectura existente.
3. No altera flujos ajenos a su alcance.
4. Compila correctamente.
5. Las pruebas correspondientes pasan.
6. Se verificó el funcionamiento en el entorno aplicable.
7. Se actualizó la documentación correspondiente.
8. Se actualizó `CHANGELOG.md`.
9. Los cambios están registrados en commits Conventional Commits.
10. Se documentaron limitaciones y riesgos pendientes.

No declarar una funcionalidad terminada únicamente porque compila o porque se generó un WAR.

## 13. Informe obligatorio al terminar

Presentar:

1. **Funcionalidad:** objetivo y alcance implementado.
2. **Archivos:** añadidos, modificados y eliminados.
3. **Cambios técnicos:** qué se hizo y por qué.
4. **Dependencias:** nuevas dependencias y justificación.
5. **Base de datos:** modificaciones realizadas o confirmación de que no hubo cambios.
6. **Pruebas:** comandos ejecutados, entorno y resultados.
7. **Compatibilidad:** comparación con los flujos existentes.
8. **Riesgos:** limitaciones y tareas pendientes.
9. **Git:** rama, hash y mensaje de cada commit.
10. **Estado:** indicar claramente si la funcionalidad está completa, parcial o bloqueada.

## 14. Regla final

La migración tecnológica se considera una etapa cerrada.

No se deben reabrir fases MIG-00 a MIG-07 ni ejecutar tareas de migración por iniciativa propia.

El trabajo actual corresponde al mantenimiento y evolución funcional de la aplicación UII.

Las nuevas funcionalidades pueden modificar código, vistas, dependencias, pruebas y, cuando sea estrictamente necesario y esté autorizado, el esquema de desarrollo de la base de datos.

La prioridad es implementar el alcance solicitado, preservar los flujos existentes y mantener una aplicación estable, verificable y mantenible.