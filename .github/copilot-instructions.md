# GitHub Copilot instructions

Follow the repository's `AGENTS.md` as the highest-priority project guidance and read `docs/migration/MASTER_PLAN.md` before making migration changes.

This is a behavior-preserving platform migration, not a feature project.

Mandatory:
- Preserve every observable behavior. Do not alter business rules, SQL, validations, UI, messages, navigation, session behavior, authorization, data formats, or transaction semantics.
- Do not perform opportunistic refactoring, redesign, renaming, cleanup, or dependency modernization outside the current phase.
- Establish and approve a functional characterization baseline before changing application code or runtime dependencies.
- Execute one migration phase per request. Stop at its gate; never continue automatically.
- Inspect the actual repository and Git state before editing. Never overwrite user changes.
- Keep dependency and plugin versions pinned. No dynamic versions, SNAPSHOT, milestone, RC, or beta versions.
- Keep server-provided Jakarta EE implementations out of the WAR.
- Update `CHANGELOG.md` in the same commit as every relevant change.
- Use Conventional Commits. Do not push or deploy to production.
- Run and report actual tests; do not claim unexecuted tests passed.
- If behavior differs from the baseline, stop and report the discrepancy. Do not “fix” it without approval.

Target stack: Java 17, Jakarta EE 10, Eclipse GlassFish 7.1.1, Jakarta Faces 4.0, Servlet 6.0, CDI 4.0, Jakarta Tags 3.0, pgJDBC 42.7.15, Maven 3.10.3, JUnit 6.1.3, JaCoCo 0.8.16.

For each phase, report the diff, test evidence, baseline comparison, risks, and commit hash. Do not start the next phase in the same run.


<!-- SPECKIT START -->
For additional context about technologies to be used, project structure,
shell commands, and other important information, read the current plan
<!-- SPECKIT END -->
