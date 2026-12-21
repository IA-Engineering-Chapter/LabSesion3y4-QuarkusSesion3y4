---
name: reqflow-frontend
description: Template de la fase Diseño e implementación del frontend React del SDLC de ReqFlow. Úsalo solo cuando el usuario pida explícitamente la fase Frontend de una HU (por ejemplo «fase Frontend de HU-01»).
disable-model-invocation: true
---

# Template Frontend: diseño e implementación

Uso: `/reqflow-frontend HU-XX`. La HU es una issue del repositorio del backend.

## 1. Propósito y fase del SDLC

Fase **Diseño e implementación** del frontend React: primero los estados de UI, después el código.

## 2. Entradas requeridas

- `docs/sdlc/HU-XX/01-api-contrato.md` **aprobado**, del repositorio del backend. Si no consta la aprobación, pregunta antes de seguir.
- Los criterios de aceptación de la issue.

## 3. Artefacto de salida

- `docs/sdlc/HU-XX/03-frontend-estados.md`, en el repositorio del backend junto a los demás artefactos, con:
  1. **Catálogo de estados de UI**: cargando, vacío, error, éxito y sin permiso.
  2. **Mapeo estado → componente**.
  3. **Evidencia**: salida de lint y build, y hallazgos de la revisión de UI.
- El código en el repositorio del frontend, siguiendo la skill `react-rules`.

## 4. Supuestos permitidos

- Reutilizar los componentes de `src/components/ui/`, `applyApiErrors` y los mensajes flash.
- El esquema Zod repite los límites y mensajes del contrato.

## 5. Restricciones técnicas y de seguridad

- Las llamadas a la API salen solo desde `src/api/`.
- El JWT nunca se lee ni se guarda: viaja en una cookie `HttpOnly`.
- CSRF en cada escritura.
- La UI oculta acciones según el rol, pero la autorización real la hace la API.

## 6. Validaciones y evidencia esperada

- `npm run lint` y `npm run build` sin errores, con la salida en el artefacto.
- Revisión de los archivos tocados con la skill `web-design-guidelines`; los hallazgos se corrigen o se justifican.

## 7. Responsable de revisión

Responsable del frontend.

## Al terminar

- Si falta una entrada requerida, detente y pídela: no la inventes.
- Antes de subir cambios a GitHub, pide confirmación al usuario.
- Cuando el artefacto esté en GitHub, marca la casilla de la fase en la issue y comenta el enlace al artefacto.
