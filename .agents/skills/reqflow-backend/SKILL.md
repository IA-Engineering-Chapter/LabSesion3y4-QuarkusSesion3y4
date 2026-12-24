---
name: reqflow-backend
description: Template de la fase Diseño e implementación del backend Quarkus del SDLC de ReqFlow. Úsalo solo cuando el usuario pida explícitamente la fase Backend de una HU (por ejemplo «fase Backend de HU-01»).
disable-model-invocation: true
---

# Template Backend: diseño e implementación

Uso: `/reqflow-backend HU-XX`. La HU es una issue del repositorio del backend.

## 1. Propósito y fase del SDLC

Fase **Diseño e implementación** del backend Quarkus: primero el diseño, después el código.

## 2. Entradas requeridas

- `docs/sdlc/HU-XX/01-api-contrato.md` **aprobado**. Si no consta la aprobación, pregunta antes de seguir.
- Las reglas de negocio de la issue.

## 3. Artefacto de salida

- `docs/sdlc/HU-XX/02-backend-diseno.md`, en el repositorio del backend, con:
  1. **Lógica por capa**: qué cambia en cada una.
  2. **Cambio en el modelo de datos**: columnas, tipos, nulabilidad y SQL para aplicarlo.
  3. **Plan de seguridad**: roles, CSRF, validación de entradas y datos sensibles.
  4. **Evidencia**: salida de los tests.
- El código, siguiendo la skill `quarkus-best-practices`.

## 4. Supuestos permitidos

- Orden de capas: entity → repository → DTO → mapper → service → controller.
- Validación con Bean Validation en el DTO.

## 5. Restricciones técnicas y de seguridad

- Prod usa el esquema `validate`: toda columna nueva debe existir en la base antes de desplegar.
- Dev y prod comparten Supabase: `./mvnw quarkus:dev` crea la columna en las dos. Avisa al usuario antes de arrancarlo con un cambio de modelo.
- Una columna nueva en una tabla con datos debe admitir nulos o tener valor por defecto.
- Sin secretos en el código; `.env` fuera de git.

## 6. Validaciones y evidencia esperada

- `./mvnw test` en verde, con tests nuevos de service y de controller.
- Los tests necesitan un motor de contenedores. Con Podman: `DOCKER_HOST=unix:///run/user/$(id -u)/podman/podman.sock ./mvnw test`.
- La salida real de los tests se pega en el artefacto. Si fallan, se dice; no se marca la fase.

## 7. Responsable de revisión

Responsable del backend.

## Al terminar

- Si falta una entrada requerida, detente y pídela: no la inventes.
- Antes de subir cambios a GitHub, pide confirmación al usuario.
- Cuando el artefacto esté en GitHub, marca la casilla de la fase en la issue y comenta el enlace al artefacto.
