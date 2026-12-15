# Proyecto UII

Aplicación web heredada en migración gradual a Java 17, Jakarta EE 10 y Eclipse
GlassFish 7.1.1. El proyecto Maven está en `proyectoUII/`; se conserva el layout
NetBeans/Ant (`src/java`, `src/conf` y `web`).

## Requisitos

- JDK 17. El entorno local de verificación usa Eclipse Temurin 17.0.19.
- Maven Wrapper incluido; usa Maven 3.10.3, no requiere Maven global.
- Para ejecutar la aplicación: Eclipse GlassFish 7.1.1.
- Para flujos con persistencia: PostgreSQL. Las pruebas locales se han ejecutado
  contra PostgreSQL 18.7.
- Bash para los ejemplos de comandos siguientes. Con Fish, adapta la sintaxis de
  variables de entorno a ese shell.

La raíz del proyecto Java está en `proyectoUII/`. El WAR, los reportes y la
salida de JaCoCo se generan en `proyectoUII/target/`.

## Compilar y probar

Desde la raíz del repositorio:

```bash
cd proyectoUII
./mvnw -version
./mvnw clean test
```

`clean test` compila y ejecuta las pruebas unitarias (Surefire). Para crear el WAR
y omitir explícitamente las pruebas de integración:

```bash
./mvnw clean verify -DskipITs
```

El artefacto resultante es `target/proyectoUII-1.0-SNAPSHOT.war`.

### Pruebas de integración

Failsafe necesita PostgreSQL local y la aplicación desplegada en GlassFish, además
de estas variables de entorno:

| Variable | Valor esperado |
|---|---|
| `UII_TEST_JDBC_URL` | `jdbc:postgresql://localhost:5432/migradbfinal` |
| `UII_TEST_JDBC_USER` | `migradb` |
| `UII_TEST_JDBC_PASSWORD` | Contraseña local del rol de pruebas; no está versionada |

El código de pruebas rechaza URLs o roles distintos de los indicados. Configura la
contraseña mediante un gestor de secretos o un mecanismo local seguro. No la
incluyas en el repositorio, archivos compartidos, historial de shell ni logs. El
usuario de aplicación creado por el test de login se genera aleatoriamente durante
la ejecución; no existe una cuenta de prueba fija.

Las tres variables deben estar disponibles tanto para el proceso Maven/Failsafe
como para la JVM de GlassFish que ejecuta la aplicación. Define el entorno antes
de iniciar el dominio y ejecuta Maven desde el mismo entorno; configurarlas solo
para Maven no configura el proceso de GlassFish.

Antes de ejecutar Failsafe, confirma que GlassFish y la aplicación usan la
configuración de pruebas anterior y que la base de destino es `migradbfinal`.
`AccesoDatos` conserva una configuración heredada como fallback cuando no recibe
las tres variables; no ejecutes flujos con escritura usando ese fallback.

Con el servidor y las variables de prueba configurados:

```bash
./mvnw clean verify
```

Si no están disponibles el servidor o las credenciales locales, ejecuta la
compilación y las pruebas unitarias con `./mvnw clean verify -DskipITs`; no presentes
esa ejecución como verificación de integración.

## Desplegar localmente en GlassFish

Define `GLASSFISH_HOME` como la ruta de una instalación Eclipse GlassFish 7.1.1.
Primero inspecciona el estado del dominio y las aplicaciones existentes. No
sobrescribas ni detengas dominios compartidos:

```bash
"$GLASSFISH_HOME/bin/asadmin" version --local
"$GLASSFISH_HOME/bin/asadmin" list-domains --terse
"$GLASSFISH_HOME/bin/asadmin" list-applications --terse
```

Si el dominio local destinado a pruebas está detenido, inícialo:

```bash
"$GLASSFISH_HOME/bin/asadmin" start-domain domain1
```

Después de compilar, despliega el WAR en ese dominio local:

```bash
"$GLASSFISH_HOME/bin/asadmin" deploy \
  --name proyectoUII-1.0-SNAPSHOT \
  --contextroot proyectoUII-1.0-SNAPSHOT \
  target/proyectoUII-1.0-SNAPSHOT.war
"$GLASSFISH_HOME/bin/asadmin" list-applications --terse
```

Si la aplicación con ese nombre ya está desplegada en el dominio de pruebas y
confirmaste que es la instancia que corresponde actualizar, usa `redeploy`:

```bash
"$GLASSFISH_HOME/bin/asadmin" redeploy \
  --name proyectoUII-1.0-SNAPSHOT \
  target/proyectoUII-1.0-SNAPSHOT.war
```

La ruta local habitual es
`http://localhost:8080/proyectoUII-1.0-SNAPSHOT/`; las vistas Facelets usan
`/faces/`, por ejemplo `http://localhost:8080/proyectoUII-1.0-SNAPSHOT/faces/index.xhtml`.
Un HTTP 200 confirma solo una respuesta HTTP: valida también las vistas, recursos,
formularios y logs necesarios para el caso de prueba.

Estas instrucciones son para desarrollo y pruebas locales; no autorizan un
despliegue en producción. El WAR necesita el entorno de ejecución GlassFish 7.1.1
y la base de datos configurada para los flujos que acceden a datos.

## Credenciales y datos de prueba

- No se proporciona un juego de credenciales de prueba reutilizables para
  compartir. La contraseña del rol de pruebas se suministra localmente.
- Las pruebas de integración están limitadas a la base local `migradbfinal` y al
  rol `migradb`; el secreto debe suministrarse localmente.
- Las cuentas y filas temporales creadas por Failsafe se eliminan al terminar el
  test; no son credenciales reutilizables.
- No uses otros roles o bases de datos para estas pruebas.

## Estado y documentación de migración

La migración conserva gates pendientes; un build exitoso no demuestra por sí solo
equivalencia funcional. Consulta el [plan maestro](docs/MASTER_PLAN.md), la
[evidencia de readiness MIG-04 a MIG-06](docs/MIG-04_READINESS.md) y el
[changelog](CHANGELOG.md) antes de interpretar el estado de aceptación.
