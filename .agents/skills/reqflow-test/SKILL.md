---
name: reqflow-test
description: Template de la fase Validación del SDLC de ReqFlow. Úsalo solo cuando el usuario pida explícitamente la fase Test o la matriz de pruebas de una HU (por ejemplo «fase Test de HU-01»).
disable-model-invocation: true
---

# Template Test: validación

Uso: `/reqflow-test HU-XX`. La HU es una issue del repositorio del backend.

## 1. Propósito y fase del SDLC

Fase **Validación**: demostrar que cada criterio de aceptación se cumple.

## 2. Entradas requeridas

- Los criterios de aceptación de la issue.
- `docs/sdlc/HU-XX/02-backend-diseno.md`.
- `docs/sdlc/HU-XX/03-frontend-estados.md`.

## 3. Artefacto de salida

`docs/sdlc/HU-XX/04-test-matriz.md`, en el repositorio del backend, con la matriz:

| Requisito | Escenario | Prueba (archivo y nombre del test) | Evidencia |
|---|---|---|---|

## 4. Supuestos permitidos

- Backend con JUnit 5 y REST Assured.
- Frontend con Vitest y Testing Library.
- Las pruebas manuales se aceptan solo si se anota por qué no se automatizan.

## 5. Restricciones técnicas y de seguridad

- Los tests nunca tocan Supabase: usan el PostgreSQL temporal de Dev Services.
- Sin datos reales ni credenciales en los tests.
- Si el frontend no tiene el script `test` en `package.json`, avisa y propón instalar Vitest y Testing Library antes de seguir. No des por pasada una prueba que no se ejecutó.

## 6. Validaciones y evidencia esperada

- Todo criterio tiene al menos un escenario feliz y uno de error.
- `./mvnw test` y `npm test` en verde, con la salida real en el artefacto.

## 7. Responsable de revisión

QA, o quien no implementó la HU.

## Al terminar

- Si falta una entrada requerida, detente y pídela: no la inventes.
- Antes de subir cambios a GitHub, pide confirmación al usuario.
- Cuando el artefacto esté en GitHub, marca la casilla de la fase en la issue y comenta el enlace al artefacto.
