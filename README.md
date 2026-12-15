# Kit de migración Java 17 + Jakarta EE 10 + GlassFish 7.1.1

Este kit prepara a GitHub Copilot para ejecutar la migración del proyecto UII por fases, con control de comportamiento, pruebas, commits y changelog.

## Contenido

- `AGENTS.md`: reglas generales para cualquier agente de código.
- `.github/copilot-instructions.md`: instrucciones persistentes para GitHub Copilot.
- `.github/prompts/execute-migration-phase.prompt.md`: prompt reutilizable para ejecutar una fase.
- `docs/migration/MASTER_PLAN.md`: fases, versiones objetivo, criterios de salida y commits esperados.
- `docs/migration/CHANGELOG_POLICY.md`: política de changelog y relación con commits.
- `CHANGELOG.md`: archivo inicial para el proyecto.
- `.sdkmanrc.example`: ejemplo de configuración SDKMAN; debe sustituirse por versiones reales seleccionadas.

## Cómo incorporarlo

1. Trabaja desde la raíz real del repositorio Git, no desde una carpeta asumida.
2. Crea una rama de trabajo y confirma que el árbol está limpio:
   ```bash
   git status --short
   git switch -c chore/adopt-migration-agent
   ```
3. Copia el contenido de este kit a la raíz del repositorio. Si ya existen `AGENTS.md`, `.github/copilot-instructions.md`, `CHANGELOG.md` o archivos de instrucciones, intégralos manualmente; no los sobrescribas sin revisar.
4. Revisa el diagnóstico técnico actualizado y confirma que corresponde al mismo commit del código que se va a migrar.
5. Ejecuta Spec Kit siguiendo la sección siguiente.
6. Revisa el diff de los archivos generados antes de aceptar la adopción.

## Inicializar GitHub Spec Kit en un repositorio existente

Se interpreta “spedkit” como **GitHub Spec Kit**. Para este caso es viable y recomendable. Spec Kit no es un framework de ejecución Java: genera artefactos de especificación y flujos de trabajo para el agente.

Instalación con `uv`:

```bash
uv tool install specify-cli
```

Antes de inicializar, confirma que existe un commit de respaldo y que la rama está limpia. Desde la raíz del repositorio:

```bash
specify init --here --force --integration copilot
```

La guía oficial de adopción para repositorios existentes utiliza `--force` para permitir la inicialización en un directorio no vacío. Este parámetro puede reemplazar archivos en rutas administradas por Spec Kit; por eso es obligatorio crear antes un commit de respaldo y revisar inmediatamente el diff. No ejecutes `specify init` sobre una carpeta que no sea la raíz del repositorio.

Después abre el repositorio en VS Code con GitHub Copilot y sigue este flujo, invocando cada skill por separado y revisando su resultado:

```text
/speckit-constitution
/speckit-specify
/speckit-clarify
/speckit-plan
/speckit-checklist
/speckit-tasks
/speckit-analyze
/speckit-implement
/speckit-converge
```

Para Copilot, la documentación actual usa los nombres `/speckit-*` en modo skills. No escribas estos comandos en una terminal: se invocan en el chat del agente.

### Texto inicial sugerido para `/speckit-constitution`

```text
Este repositorio contiene una aplicación web heredada. La migración es estrictamente
de plataforma y construcción: Java 6/Java EE 6/Ant/NetBeans hacia Java 17,
Jakarta EE 10 y Eclipse GlassFish 7.1.1. La prioridad absoluta es preservar el
comportamiento observable existente. No se permiten cambios funcionales,
refactorizaciones oportunistas, rediseños visuales, cambios de reglas de negocio,
consultas SQL, validaciones, mensajes, navegación, permisos ni contratos durante
la migración. Antes de modificar código se debe construir y aprobar una línea base
de comportamiento. Cada fase requiere pruebas, revisión del diff, actualización
del CHANGELOG.md y un commit Conventional Commits. No se permite push ni despliegue
a producción sin autorización humana explícita. Ante incertidumbre, detenerse y
documentar la pregunta; nunca inventar comportamiento.
```

### Texto inicial sugerido para `/speckit-specify`

```text
Migrar la aplicación UII existente desde su plataforma heredada Java EE 6 / Java 6 /
Ant-NetBeans a Java 17, Jakarta EE 10 y Eclipse GlassFish 7.1.1, manteniendo sin
cambios el comportamiento observable. El trabajo debe realizarse por fases
independientes y revisables. Antes de la migración se debe documentar y probar la
línea base funcional. La migración no incluye nuevas funcionalidades ni
refactorización de negocio. Los criterios de aceptación son los definidos en
docs/migration/MASTER_PLAN.md y las reglas obligatorias de AGENTS.md.
```

### Texto inicial sugerido para `/speckit-plan`

```text
Usa Java 17, Jakarta EE 10, Eclipse GlassFish 7.1.1, Jakarta Faces 4.0,
Jakarta Servlet 6.0, CDI 4.0, Jakarta Tags 3.0, pgJDBC 42.7.15 y Maven 3.10.3.
El empaquetado es WAR. Las APIs Jakarta EE y las implementaciones provistas por
GlassFish no deben duplicarse en WEB-INF/lib. Conserva la aplicación actual y
ejecuta las fases en el orden de docs/migration/MASTER_PLAN.md. Fija versiones
exactas de plugins y dependencias; no uses SNAPSHOT, LATEST, rangos dinámicos
ni versiones beta. Añade pruebas de caracterización antes de cambiar la plataforma.
```

## SDKMAN! para Java y Maven

Se interpreta “skman” como **SDKMAN!**. En Linux es adecuado para administrar versiones locales de Java y Maven por proyecto. No sustituye el `pom.xml`, el Maven Wrapper ni la configuración del servidor.

```bash
sdk list java
sdk list maven
```

Selecciona una distribución JDK 17 mantenida y una versión exacta de Maven 3.10.x. Instálalas usando los identificadores exactos que muestre tu SDKMAN:

```bash
sdk install java <identificador-exacto-jdk-17>
sdk install maven 3.10.3
```

En la raíz del repositorio:

```bash
sdk env init
```

Edita `.sdkmanrc` para fijar los identificadores exactos elegidos:

```properties
java=<identificador-exacto-jdk-17>
maven=3.10.3
```

Luego:

```bash
sdk env install
sdk env
java -version
mvn -version
```

Activa `sdkman_auto_env=true` en `~/.sdkman/etc/config` si quieres que SDKMAN cambie automáticamente de entorno al entrar en el directorio. No agregues un identificador inventado o genérico a `.sdkmanrc`: debe existir en `sdk list java`.

Para reproducibilidad en CI, documenta el proveedor y versión exacta del JDK y usa Maven Wrapper desde `proyectoUII/` con distribución fijada. SDKMAN es una ayuda local para desarrolladores, no la única fuente de verdad del build.

### Build Maven

El proyecto WAR y su Maven Wrapper están en `proyectoUII/`, junto al `build.xml` de NetBeans. Ejecuta los comandos Maven desde ese directorio:

```bash
# Desde la raíz del repositorio, activa Java 17 fijado en .sdkmanrc:
sdk env
cd proyectoUII
./mvnw -version
./mvnw clean verify
```

El layout Ant existente se conserva (`src/java`, `src/conf`, `web`); las pruebas están en `src/test/java`. Maven genera el WAR, reportes y JaCoCo bajo `proyectoUII/target/`.

## Regla de ejecución

El agente debe ejecutar **una sola fase por invocación**. Debe detenerse al terminarla, presentar archivos modificados, pruebas ejecutadas, resultado de comparación y commit propuesto/creado. No debe iniciar la fase siguiente automáticamente.
