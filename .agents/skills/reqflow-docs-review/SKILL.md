---
name: reqflow-docs-review
description: Template de la fase Registro y decisión del SDLC de ReqFlow. Úsalo solo cuando el usuario pida explícitamente la fase Docs, Review o la decisión final de una HU (por ejemplo «fase Review de HU-01»).
disable-model-invocation: true
---

# Template Docs · Review: registro y decisión

Uso: `/reqflow-docs-review HU-XX`. La HU es una issue del repositorio del backend.

## 1. Propósito y fase del SDLC

Fase **Registro y decisión final** del cambio.

## 2. Entradas requeridas

- Los cuatro artefactos anteriores de `docs/sdlc/HU-XX/`: `01-api-contrato.md`, `02-backend-diseno.md`, `03-frontend-estados.md` y `04-test-matriz.md`.
- Los pull requests de los dos repositorios.

## 3. Artefacto de salida

`docs/sdlc/HU-XX/05-decision.md`, en el repositorio del backend, con:

1. **Decisiones registradas**, cada una con el enlace a su artefacto.
2. **Límites conocidos**.
3. **Runbook**: cómo desplegar y cómo revertir.
4. **Hallazgos**, con su gravedad y estado.
5. **Decisión final**: aprobar, aprobar con condiciones o rechazar.

## 4. Supuestos permitidos

- Los hallazgos menores pueden quedar como issues nuevas enlazadas.

## 5. Restricciones técnicas y de seguridad

No se aprueba si:

- falta un artefacto;
- un criterio no tiene evidencia;
- hay un hallazgo de seguridad abierto.

## 6. Validaciones y evidencia esperada

- Cada decisión enlaza su artefacto.
- El `README.md` y el `CLAUDE.md` de cada proyecto reflejan el cambio.

## 7. Responsable de revisión

Responsable técnico o docente. Claude propone la decisión; la persona responsable la toma.

## Al terminar

- Si falta una entrada requerida, detente y pídela: no la inventes.
- Antes de subir cambios a GitHub, pide confirmación al usuario.
- Cuando el artefacto esté en GitHub, marca la casilla de la fase en la issue y comenta el enlace al artefacto.
