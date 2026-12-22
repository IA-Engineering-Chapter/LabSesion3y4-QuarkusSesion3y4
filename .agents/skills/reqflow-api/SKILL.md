---
name: reqflow-api
description: Template de la fase Contrato del SDLC de ReqFlow. Úsalo solo cuando el usuario pida explícitamente la fase API o el contrato de una HU (por ejemplo «fase API de HU-01»).
disable-model-invocation: true
---

# Template API: contrato

Uso: `/reqflow-api HU-XX`. La HU es una issue del repositorio del backend.

## 1. Propósito y fase del SDLC

Fase **Contrato**: fijar qué cambia en la API antes de escribir código. En esta fase no se modifica código.

## 2. Entradas requeridas

- La issue de la HU: historia, criterios de aceptación y reglas de negocio.
- El `README.md` del backend: endpoints, `ErrorDto` y paginación.
- El `CLAUDE.md` del backend: convenciones de arquitectura y seguridad.

## 3. Artefacto de salida

`docs/sdlc/HU-XX/01-api-contrato.md`, en el repositorio del backend, con:

1. **Endpoints** nuevos o modificados: método, ruta y rol.
2. **Esquema de request y response**: campo, tipo, obligatorio, límites y valor por defecto.
3. **Catálogo de errores**: status, cuándo ocurre y mensaje exacto.
4. **Ejemplo JSON** de request, response y error.
5. **Cobertura**: tabla criterio de aceptación → endpoint o campo.

## 4. Supuestos permitidos

- Reutilizar las convenciones existentes: prefijo `/api`, `PageDto`, `ErrorDto` y mensajes en español.
- No se crean endpoints de prueba.
- Cualquier otro supuesto se escribe en el artefacto y se confirma con el usuario.

## 5. Restricciones técnicas y de seguridad

- No romper clientes actuales: un campo nuevo es opcional o tiene valor por defecto.
- Cada endpoint declara su rol con `@RolesAllowed`.
- Los endpoints que escriben (POST, PUT, DELETE) exigen CSRF (`X-CSRF-TOKEN`).
- Los datos sensibles nunca se devuelven.

## 6. Validaciones y evidencia esperada

- Cada criterio de aceptación queda cubierto por al menos un endpoint o campo.
- Cada error tiene status y mensaje.
- La tabla de cobertura del artefacto es la evidencia.

## 7. Responsable de revisión

Responsable del backend y responsable del frontend: los dos consumen el contrato.

## Al terminar

- Si falta una entrada requerida, detente y pídela: no la inventes.
- Antes de subir cambios a GitHub, pide confirmación al usuario.
- Cuando el artefacto esté en GitHub, marca la casilla de la fase en la issue y comenta el enlace al artefacto.
