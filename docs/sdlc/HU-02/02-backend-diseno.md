# HU-02 · Teléfono del cliente (OpenSpec): diseño del backend

| | |
|---|---|
| **Issue** | [HU-02: Teléfono del cliente (OpenSpec)](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/issues/4) |
| **Fase** | Backend (diseño e implementación) |
| **Estado** | Implementado el 2026-12-24 |
| **Contrato** | [`01-api-contrato.md`](01-api-contrato.md) |
| **Fuente** | Change de OpenSpec archivado [`2026-12-24-hu-02-telefono-cliente`](../../../openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/) |
| **Código** | [`b95a9a5`](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/commit/b95a9a5) |
| **PR de revisión** | [LabSesion3y4-QuarkusSesion3y4#5](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/pull/5) |

Según CLAUDE.md, esta fase se hizo con `/openspec-propose` + `/openspec-apply-change` en lugar de
`/reqflow-backend`. Este documento es el índice ReqFlow de la fase: resume lo que pide el Template y
remite al change, que es la fuente de verdad. No repite su contenido.

| Template `reqflow-backend` | Dónde está |
|---|---|
| Lógica por capa | [`design.md` › Decisions](../../../openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/design.md#decisions) |
| Cambio en el modelo de datos y SQL | [`design.md` › Decisions 1 y Migration Plan](../../../openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/design.md#migration-plan) |
| Plan de seguridad | [`design.md` › Decisions 5](../../../openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/design.md#decisions) |
| Requisitos y escenarios | [`specs/customer-phone/spec.md`](../../../openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/specs/customer-phone/spec.md), consolidado en [`openspec/specs/customer-phone/spec.md`](../../../openspec/specs/customer-phone/spec.md) |
| Tareas | [`tasks.md`](../../../openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/tasks.md): 13/13 cerradas, en 7 grupos |
| Evidencia | [`04-test-matriz.md`](04-test-matriz.md) y la sección 4 de este documento |

## 1. Lógica por capa

| Capa | Cambio |
|---|---|
| Entity | `Customer.phone`: `varchar(16)`, nullable, no único |
| Repository | Sin cambios: no se filtra ni se ordena por teléfono |
| DTO | `CustomerDto.phone` con `@Pattern(^\+?[0-9]{7,15}$)` y el mensaje del contrato; el constructor compacto convierte solo `""` en `null`, antes de `@Valid`. `@Schema` documenta formato y nulabilidad en OpenAPI |
| Mapper | `toDto` y `updateEntity` copian `phone` (`toEntity` delega en `updateEntity`) |
| Service | Sin cambios de lógica: el PUT reemplaza el cliente completo, así que omitir `phone` lo borra |
| Controller | Sin cambios: mismas rutas, roles y `@Valid` |

## 2. Modelo de datos

| Columna | Tipo | Nulable | Único |
|---|---|---|---|
| `customers.phone` | `varchar(16)` | Sí | No |

En prod (`validate`) la columna debe existir antes de desplegar. Primero se verifica; solo si falta:

```sql
ALTER TABLE customers ADD COLUMN phone varchar(16);
```

La reversión conserva la columna y sus datos: no hay `DROP COLUMN`.

## 3. Plan de seguridad

- Roles sin cambios: `user` y `admin` leen; solo `admin` crea y edita (403 para `user`).
- POST y PUT siguen exigiendo `X-CSRF-TOKEN` (400 sin él).
- Entrada validada con Bean Validation; un formato inválido es 400 con `errors.phone` y no guarda nada.
- `phone` no es un dato sensible del sistema: se devuelve en las lecturas, como pide la HU.

## 4. Evidencia

`./mvnw test`, con PostgreSQL temporal mediante Testcontainers y sin Supabase: **70 tests, 0 fallos**.

| Clase | Tests | Fallos |
|---|---|---|
| CustomerControllerTest | 28 | 0 |
| CustomerServiceTest | 16 | 0 |
| UserServiceTest | 10 | 0 |
| AuthFlowTest | 8 | 0 |
| UserControllerTest | 8 | 0 |
