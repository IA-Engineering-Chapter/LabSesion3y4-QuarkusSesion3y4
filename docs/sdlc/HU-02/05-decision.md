# HU-02 · Teléfono del cliente (OpenSpec): decisión final

| | |
|---|---|
| **Issue** | [HU-02: Teléfono del cliente (OpenSpec)](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/issues/4) |
| **Fase** | Docs · Review (registro y decisión) |
| **Fecha** | 2026-12-24 |
| **Responsable de revisión** | Responsable técnico o docente |
| **Estado** | Propuesta de Claude; pendiente de decisión humana |

## 1. Decisiones registradas

| Decisión | Artefacto | Referencia |
|---|---|---|
| Contrato de la API, esquema, errores, roles y compatibilidad | [`01-api-contrato.md`](01-api-contrato.md) | Secciones 1 a 7 |
| Diseño e implementación del backend | [`02-backend-diseno.md`](02-backend-diseno.md) | Secciones 1 a 4 y el change [`2026-12-24-hu-02-telefono-cliente`](../../../openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/) |
| Estados de UI e implementación del frontend | [`03-frontend-estados.md`](03-frontend-estados.md) | Secciones 1 y 2 y el change [`2026-12-24-hu-02-telefono-cliente`](../../../openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/) |
| Evidencia de pruebas y aceptación | [`04-test-matriz.md`](04-test-matriz.md) | Matrices backend/frontend y evidencia ejecutable |

Los pull requests de revisión son:

- Backend: [LabSesion3y4-QuarkusSesion3y4#5](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/pull/5)
- Frontend: [LabSesion3y4-ReactSesion3y4#3](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/pull/3)

## 2. Límites conocidos

- El teléfono es opcional, no único y tiene un máximo de 16 caracteres; el formato admite `+` inicial y de 7 a 15 dígitos.
- Un `PUT` reemplaza el cliente completo. Omitir `phone`, enviar `null` o enviar `""` lo deja en `null`.
- Filtrar y ordenar por teléfono quedan fuera de alcance.
- El frontend anterior puede borrar teléfonos al editar un cliente. La pestaña abierta debe recargarse después del despliegue.
- La base debe tener `customers.phone varchar(16)`, nulable y no única, antes de activar el backend con `validate`.
- El backend está desplegado antes del frontend compatible.
- El frontend conserva el teléfono en POST y PUT y envía `""` para borrarlo.
- No hay hallazgo de seguridad abierto. No se modifica autenticación, CSRF, roles ni exposición de datos sensibles.

## 3. Runbook

### Desplegar

1. Verificar que `customers.phone` existe en la base de producción.
2. Si falta, ejecutar con aprobación operativa:

   ```sql
   ALTER TABLE customers ADD COLUMN phone varchar(16);
   ```

3. Desplegar primero el backend del PR [LabSesion3y4-QuarkusSesion3y4#5](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/pull/5).
4. Ejecutar una comprobación de salud en `/api/auth/csrf`.
5. Verificar `POST`, `PUT`, `GET listado`, formato inválido y permisos `user` contra el backend desplegado.
6. Desplegar después el frontend del PR [LabSesion3y4-ReactSesion3y4#3](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/pull/3).
7. Recargar todas las pestañas abiertas y comprobar en navegador que `admin` crea, cambia y borra el teléfono y que `user` solo lo consulta.

### Revertir

1. Retirar o revertir primero el despliegue del frontend compatible.
2. Revertir después el backend.
3. Conservar la columna `customers.phone` y sus datos; no ejecutar `DROP COLUMN`.
4. Verificar que el backend anterior arranca con `prod/validate` aunque quede una columna adicional en la base.
5. Avisar a los usuarios que recarguen las sesiones abiertas antes de volver a editar clientes.

## 4. Hallazgos

| Gravedad | Estado | Hallazgo | Acción |
|---|---|---|---|
| Baja | Abierto como condición | El README del backend de la rama no menciona el campo `phone` en el listado y el esquema de clientes. | Actualizar `README.md` y `CLAUDE.md` del backend con el campo, validación y compatibilidad antes de cerrar la HU. |
| Baja | Cerrado | Los cuatro artefactos y los dos PRs están disponibles y contienen la propuesta, implementación y evidencia. | No requiere acción adicional. |
| Baja | Cerrado | Las suites backend y frontend están verdes y la integración manual cubre lectura y escritura por rol. | No requiere acción adicional. |
| Baja | Condición menor | El artefacto de estados no registró una revisión separada con `web-design-guidelines`. | Verificar la UI del listado y el formulario con esa revisión en una issue menor; no bloquea por sí sola si la cobertura existente se conserva. |

No hay hallazgos de seguridad abiertos.

## 5. Decisión final propuesta

**Aprobar con condiciones.**

Se aprueba el cambio funcional y técnico con la evidencia disponible:

- cobertura feliz y de error documentada;
- 70 pruebas backend verdes;
- 33 pruebas frontend verdes;
- integración manual backend/frontend verificada;
- ningún hallazgo de seguridad abierto;
- los cuatro artefactos requeridos existen;
- los PRs de backend y frontend están disponibles.

Condiciones antes del cierre definitivo:

1. reflejar `phone` en el `README.md` y `CLAUDE.md` del backend;
2. dejar registrada o creada una issue menor para la revisión separada de UI, si el responsable considera necesaria esa validación.
