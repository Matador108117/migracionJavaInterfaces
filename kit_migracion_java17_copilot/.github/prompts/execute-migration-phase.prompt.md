---
mode: agent
description: Ejecuta una única fase de la migración Java 17/Jakarta EE 10, preservando el comportamiento.
---

Lee primero `AGENTS.md`, `.github/copilot-instructions.md`, `docs/migration/MASTER_PLAN.md`,
`docs/migration/CHANGELOG_POLICY.md` y el estado actual de Git.

Ejecuta exclusivamente la fase indicada por el usuario. Si no se indicó fase, no edites
nada: resume el estado y solicita que se especifique MIG-00 a MIG-07.

Antes de editar:
1. Comprueba `git status --short`, rama y HEAD.
2. Si hay cambios no confirmados que no pertenecen a esta tarea, detente.
3. Verifica que la fase anterior cumple su gate.
4. Inspecciona los archivos reales y confirma que el diagnóstico sigue siendo aplicable.

Durante la ejecución:
- No cambies comportamiento observable.
- No hagas refactorizaciones oportunistas.
- No modifiques fases posteriores.
- Añade o modifica pruebas antes de cambiar la implementación cuando sea posible.
- Mantén versiones fijas.
- Actualiza CHANGELOG.md en el mismo commit de cada cambio relevante.
- Ejecuta las pruebas reales de la fase.
- Si aparece una diferencia funcional, detente y presenta evidencia.

Al terminar:
1. Muestra resumen de cambios y lista de archivos.
2. Informa comandos ejecutados y resultados reales.
3. Compara los flujos afectados contra la línea base.
4. Informa riesgos y tareas pendientes.
5. Crea commits Conventional Commits separados por unidad lógica solo si todos los gates pasan.
6. No hagas push ni despliegue de producción.
7. Detente. No inicies la siguiente fase.
