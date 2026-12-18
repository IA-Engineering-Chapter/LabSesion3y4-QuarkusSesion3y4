# CLAUDE.md

## Available skills

- **quarkus-best-practices** (`.claude/skills/quarkus-best-practices/SKILL.md`): genera proyectos Quarkus (Java 25, Quarkus 3.40 LTS+, Maven, jar, application.properties) desde code.quarkus.io con arquitectura controllers / services / repositories / models, Panache + PostgreSQL, DTO records y Mapper.

## Skill trigger rules

- Usa `quarkus-best-practices` cuando el usuario pida crear una API básica o un proyecto con Quarkus.
- Usa `quarkus-best-practices` cuando el usuario pida crear, agregar o modificar un entity, repository, service, controller, DTO o mapper de Quarkus.
- Para ejecutar la app localmente con Maven, el comando predeterminado es `./mvnw quarkus:dev`.
