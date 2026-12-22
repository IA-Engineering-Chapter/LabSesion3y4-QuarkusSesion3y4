# HU-01 · Teléfono del cliente: registro y decisión final

| | |
|---|---|
| **Issue** | [HU-01: Teléfono del cliente](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/issues/2) |
| **Fase** | Docs · Review (registro y decisión) |
| **PR backend** | [LabSesion3y4-QuarkusSesion3y4#3](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/pull/3) |
| **PR frontend** | [LabSesion3y4-ReactSesion3y4#2](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/pull/2) |
| **Decide** | Responsable técnico o docente. Claude propone; la persona responsable decide. |

## 0. Comprobación de entradas

| Entrada | Estado |
|---|---|
| [`01-api-contrato.md`](01-api-contrato.md) + [`openapi.yml`](openapi.yml) | ✅ Aprobado el 2026-12-21 |
| [`02-backend-diseno.md`](02-backend-diseno.md) | ✅ Con evidencia de `./mvnw test` |
| [`03-frontend-estados.md`](03-frontend-estados.md) | ✅ Aprobado tras la prueba manual del 2026-12-21 |
| [`04-test-matriz.md`](04-test-matriz.md) | ✅ 7/7 criterios con escenario feliz y de error |
| PR de los dos repositorios | ✅ Abiertos contra `main`, sin fusionar |
| README y CLAUDE.md de cada proyecto | ✅ Actualizados (backend `dda7c50`, frontend `13e8f61`) |

## 1. Decisiones registradas

| # | Decisión | Motivo | Artefacto |
|---|---|---|---|
| D1 | El campo se llama `phone`, en inglés como `name` y `lastName`, y no hay endpoints nuevos | Coherencia con el modelo; cambio mínimo de contrato | [01 §1, §7.1](01-api-contrato.md) |
| D2 | Formato `^\+?[0-9]{7,15}$`, longitud máxima 16, no único | Regla de negocio de la issue (E.164 simplificado, sin separadores) | [01 §2](01-api-contrato.md) |
| D3 | `null`, `""` o campo ausente guardan `null`; en un `PUT` omitirlo **borra** el teléfono | El `PUT` reemplaza el recurso completo | [01 §2, §7.2](01-api-contrato.md) |
| D4 | Solo espacios es 400 en la API; el formulario recorta antes de enviar | La API no adivina; la UI evita el error al usuario | [01 §7.3](01-api-contrato.md), [03 §1](03-frontend-estados.md) |
| D5 | Mismo mensaje de error en API y formulario | Regla de la issue | [01 §3](01-api-contrato.md), [03 §1](03-frontend-estados.md) |
| D6 | `""` → `null` en el constructor compacto de `CustomerDto`, antes de `@Valid` | Si se hiciera en el service, `@Pattern` ya habría respondido 400 | [02 §2](02-backend-diseno.md) |
| D7 | Columna `phone varchar(16)` nullable, sin índice; migración manual con `ALTER TABLE` en Supabase | Prod usa `validate`; los clientes existentes quedan con `null` | [02 §3](02-backend-diseno.md) |
| D8 | Desplegar el backend antes que el frontend, sin cargar teléfonos entre los dos | Un frontend antiguo no envía `phone` y su `PUT` lo borraría | [01 §6](01-api-contrato.md) |
| D9 | El formulario siempre envía `phone` (vacío como `""`) | Editar desde el frontend nuevo nunca borra un teléfono por omisión | [03 §1](03-frontend-estados.md) |
| D10 | Input `type="tel"`, `inputMode="numeric"`, `autocomplete="tel"`; «—» con `sr-only` en la tabla | Pedido para la HU; accesible para lectores de pantalla | [03 §2, §4](03-frontend-estados.md) |
| D11 | Se instalan Vitest y Testing Library en el frontend | El frontend no tenía pruebas; el Template exige `npm test` en verde | [04 §1](04-test-matriz.md) |
| D12 | El flujo completo en el navegador queda como prueba manual | No hay herramienta e2e; la integración la cubren REST Assured y Vitest | [04 §4](04-test-matriz.md) |
| D13 | Se sube `vite` a 8.4.5 durante esta revisión | Vulnerabilidad crítica previa a la HU (ver H1) | Este documento, §4 |

## 2. Límites conocidos

- No se filtra ni se ordena por teléfono (fuera de alcance en la issue).
- Sin normalización: `3001234567` y `+573001234567` son valores distintos; no se valida el país ni que el número exista.
- Teclado numérico en móvil sin la tecla `+` (H2).
- La búsqueda `GET /api/customers/search` sigue buscando solo por nombre y apellido.
- Mientras convivan el backend nuevo y un frontend antiguo (pestañas abiertas o despliegue a medias), editar un cliente borra su teléfono (D8).
- Dev y prod comparten la base de Supabase: arrancar `quarkus:dev` con `update` también modifica el esquema de prod (riesgo previo a la HU).

## 3. Runbook

### Desplegar

1. **Fusionar** el PR del backend ([#3](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/pull/3)) en `main`.
2. **Migrar la base** (Supabase, SQL editor), antes de que arranque el backend nuevo:
   ```sql
   ALTER TABLE customers ADD COLUMN phone varchar(16);
   ```
   Comprobar: `SELECT column_name, data_type, character_maximum_length, is_nullable FROM information_schema.columns WHERE table_name = 'customers' AND column_name = 'phone';` → `character varying`, `16`, `YES`.
3. **Desplegar el backend** (Render). Verificar con una sesión: `GET /api/customers?size=1` responde 200 y cada cliente trae `"phone": null` o su valor.
4. **Fusionar y desplegar el frontend** ([#2](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/pull/2), Vercel). Verificar: la tabla muestra la columna Teléfono y el formulario el campo.
5. Pedir a los usuarios que recarguen las pestañas abiertas antes de editar clientes.

Entre los pasos 3 y 4 no se cargan teléfonos (D8).

### Revertir

1. **Frontend primero:** en Vercel, «Promote to Production» del despliegue anterior, o `git revert` del merge del PR y redeploy.
2. **Backend:** redeploy de la versión anterior en Render, o `git revert` del merge. El backend anterior funciona con la columna presente (`validate` no falla por columnas de más).
3. **La columna se deja.** Borrarla (`ALTER TABLE customers DROP COLUMN phone;`) pierde los teléfonos cargados; hacerlo solo si la HU se descarta del todo.
4. Si el backend se revierte y el frontend nuevo sigue publicado, el formulario envía `phone` y el backend anterior lo ignora: no rompe, pero no guarda el teléfono.

## 4. Hallazgos

| # | Hallazgo | Gravedad | Estado |
|---|---|---|---|
| H1 | `vite` 8.3.5 en el frontend tenía una vulnerabilidad crítica (RCE si el dev server se expone a la red). Previa a la HU; solo desarrollo (`npm audit --omit=dev`: 0). | **Seguridad · crítica** | ✅ **Cerrado**: subido a 8.4.5 en `0703bfb`; `npm audit` 0, 28 pruebas, lint y build en verde |
| H2 | `inputMode="numeric"` muestra en móvil un teclado sin `+`. | Menor (UX) | Aceptado: es lo pedido; alternativa `inputMode="tel"` si molesta |
| H3 | Riesgo de borrar teléfonos con un frontend antiguo durante el despliegue. | Media (datos) | Mitigado por el orden del runbook (D8) |
| H4 | La columna `phone` aún no existe en Supabase; sin ella el backend nuevo no arranca en prod (`validate`). | Alta (despliegue) | **Abierto → condición C1** |
| H5 | Dev y prod comparten Supabase. | Media (operación) | Previo a la HU; fuera de alcance, ya documentado en CLAUDE.md del backend |
| H6 | No hay pruebas end-to-end automatizadas. | Menor | Propuesto como mejora aparte (se puede abrir como issue nueva enlazada) |
| H7 | Aviso de tamaño del bundle (> 500 kB). | Menor | Previo a la HU; sin cambios |
| H8 | Los PR incluyen también la instalación de los Templates de ReqFlow. | Informativo | Aceptado: son commits de proceso, sin código de la app |

No queda ningún hallazgo de seguridad abierto.

## 5. Evidencia por criterio

Resumen de [`04-test-matriz.md`](04-test-matriz.md): los 7 criterios tienen al menos un escenario feliz y uno de
error con pruebas automatizadas en verde (`./mvnw test`: 82; `npm test`: 28). Tras subir `vite` (H1) se volvió a
ejecutar `npm test`: 3 archivos, 28 pruebas en verde.

## 6. Decisión final (propuesta)

**Aprobar con condiciones.**

- C1. Aplicar el `ALTER TABLE` en Supabase antes de desplegar el backend (H4, runbook paso 2).
- C2. Respetar el orden backend → frontend y no cargar teléfonos entre los dos despliegues (D8, H3).

Se cumplen las condiciones del Template: están los cinco artefactos, cada criterio tiene evidencia y no hay
hallazgos de seguridad abiertos.

| Decisión de la persona responsable | Fecha | Firma |
|---|---|---|
| _Pendiente_ | | |
