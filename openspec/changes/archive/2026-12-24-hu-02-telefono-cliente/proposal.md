# Proposal: teléfono del cliente

## Why

La [HU-02, issue #4](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/issues/4), requiere registrar y consultar un teléfono opcional por cliente. Esta fase backend implementará el [contrato aprobado](../../../docs/sdlc/HU-02/01-api-contrato.md) sobre la rama de práctica sin teléfono.

## What Changes

### In Scope

- Agregar `phone` opcional y no único al cliente, con persistencia y respuesta en todas las consultas y escrituras de clientes.
- Aceptar un `+` inicial opcional seguido de 7 a 15 dígitos ASCII; guardar como `null` el campo ausente, `null` o vacío, incluso al reemplazar mediante PUT.
- Responder 400 con el mensaje de campo especificado en el contrato para formatos inválidos y conservar los datos si falla la validación.
- Mantener los permisos, CSRF, rutas y códigos de respuesta existentes; cubrir compatibilidad, límites y persistencia con pruebas.

### Out of Scope

- Cambios del frontend, nuevos endpoints y filtros u ordenación por teléfono.
- Modificar el contrato aprobado o cambiar el comportamiento de otros campos.

## Capabilities

### New Capabilities

- `customer-phone`: registro, validación y consulta del teléfono opcional de clientes.

### Modified Capabilities

Ninguna: no hay especificaciones principales registradas.

## Impact

- Entity, DTO y mapper de clientes, documentación API y pruebas existentes de cliente.
- PostgreSQL necesita una columna nullable de hasta 16 caracteres antes del despliegue en producción; el contrato indica que ya existe en Supabase compartida.
- La lectura sigue siendo compatible con clientes existentes, pero un frontend antiguo borra el teléfono al omitirlo en PUT. Desplegar backend y luego frontend sin introducir teléfonos entre ambos despliegues; considerar también las pestañas antiguas.