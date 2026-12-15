# Política de CHANGELOG

## Archivo canónico

`CHANGELOG.md` en la raíz del repositorio es el registro humano y versionado de cambios relevantes.

Formato basado en Keep a Changelog:
- Orden cronológico inverso.
- Sección superior `## [Unreleased]`.
- Categorías: `Added`, `Changed`, `Fixed`, `Removed`, `Build/Deployment`, `Tests`, `Security`.
- Cuando exista una release real, crear encabezado `[X.Y.Z] - YYYY-MM-DD` y dejar una nueva sección `[Unreleased]`.
- No inventar la versión inicial de la aplicación. Identificarla desde tags, manifiestos o despliegue real; si no existe, registrar `versión heredada no identificada` en la documentación de baseline.

## Qué se registra

Registrar cambios que afecten:
- Build, empaquetado o reproducibilidad.
- Versiones de Java, Maven, GlassFish o dependencias.
- APIs, CDI, descriptores, vistas o despliegue.
- Comportamiento observable, solo si fue aprobado.
- Pruebas, cobertura y criterios de aceptación.
- Procedimientos de despliegue y rollback.

No registrar:
- Cada edición trivial o formato.
- Nombres de archivos sin explicar impacto.
- Secretos, credenciales, tokens, IPs privadas sensibles o datos personales.
- Afirmaciones de pruebas que no se ejecutaron.

## Regla de sincronización con Git

1. Actualizar `CHANGELOG.md` en el mismo commit que contiene el cambio descrito.
2. Cada commit relevante añade o ajusta una entrada en `[Unreleased]`.
3. Una fase con varios commits puede agrupar sus notas, pero ningún commit debe dejar una modificación relevante sin nota.
4. En la revisión de fase, verificar que las entradas del changelog corresponden al diff y a las pruebas.
5. No usar el changelog como sustituto del mensaje de commit. El commit explica la unidad técnica; el changelog explica el impacto acumulado.
6. No duplicar automáticamente cada commit en el changelog.
7. Al cerrar una release, mover las entradas de `[Unreleased]` a la versión fechada, sin reescribir la historia.

## Identificadores

Cuando exista issue o PR, incluir su identificador. Para cada fase de migración, usar el identificador de fase (`MIG-00` a `MIG-07`) en los mensajes de commit o en la descripción de PR. No inventar números de issue.

## Ejemplo de entrada durante migración

```markdown
# Changelog

## [Unreleased]

### Changed
- Se migró la construcción a Maven manteniendo las APIs y el comportamiento de la aplicación heredada. (MIG-01)

### Build/Deployment
- Se fijó Maven Wrapper y se documentó el entorno de compilación reproducible. (MIG-01)

### Tests
- Se añadieron pruebas de caracterización para autenticación y catálogo; resultados comparados con la línea base. (MIG-00)
```

## Responsabilidad del agente

El agente propone y actualiza entradas; el revisor humano valida exactitud, impacto y ausencia de información sensible. El agente no debe cerrar una release, crear tags ni publicar artefactos sin autorización.
