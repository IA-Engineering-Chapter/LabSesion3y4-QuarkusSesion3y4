# HU-02 · Teléfono del cliente (OpenSpec): estados de UI del frontend

| | |
|---|---|
| **Issue** | [HU-02: Teléfono del cliente (OpenSpec)](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/issues/4) |
| **Fase** | Frontend (estados de UI e implementación) |
| **Estado** | Implementado el 2026-12-24 |
| **Contrato** | [`01-api-contrato.md`](01-api-contrato.md) |
| **Fuente** | Change de OpenSpec archivado [`2026-12-24-hu-02-telefono-cliente`](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/tree/42b6902/openspec/changes/archive/2026-12-24-hu-02-telefono-cliente), en `LabSesion3y4-ReactSesion3y4` |
| **Código** | [`2f77c10`](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/commit/2f77c10) |
| **PR de revisión** | [LabSesion3y4-ReactSesion3y4#3](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/pull/3) |

Según CLAUDE.md, esta fase se hizo con `/openspec-propose` + `/openspec-apply-change` en lugar de
`/reqflow-frontend`. Este documento es el índice ReqFlow de la fase, guardado junto a los demás
artefactos en el repositorio del backend. Resume lo que pide el Template y remite al change, que es la
fuente de verdad.

| Template `reqflow-frontend` | Dónde está |
|---|---|
| Catálogo de estados de UI | [`design.md` › Estados de interfaz](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/blob/42b6902/openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/design.md#estados-de-interfaz) y la sección 1 de este documento |
| Mapeo estado → componente | La misma tabla |
| Requisitos y escenarios | [`specs/customer-phone/spec.md`](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/blob/42b6902/openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/specs/customer-phone/spec.md), consolidado en [`openspec/specs/customer-phone/spec.md`](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/blob/42b6902/openspec/specs/customer-phone/spec.md) |
| Tareas | [`tasks.md`](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/blob/42b6902/openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/tasks.md): 11/11 cerradas |
| Evidencia | [`04-test-matriz.md`](04-test-matriz.md) y la sección 2 de este documento |

## 1. Estados de UI y su componente

| Estado | Componente | Comportamiento |
|---|---|---|
| Cargando | `CustomerTable`, `SkeletonRows`, `ResultsCard` | Columnas alineadas, con la de teléfono, para `admin` y `user` |
| Vacío | `CustomersPage`, `EmptyState` | Mensajes y acciones actuales según filtros y rol |
| Error | `ResultsCard`, `Alert`, `Button` | Mensaje y reintento existentes |
| Éxito (lectura) | `CustomerTable` | Muestra el teléfono, o `-` si es `null`; sin ordenación por teléfono |
| Sin permiso | `CustomersPage`, `CustomerTable` | `user` ve el teléfono sin acciones de crear ni editar; la API aplica la autorización |
| Validación y error del servidor | `CustomerForm`, `Field`, `applyApiErrors` | Mismo patrón y mensaje que la API; `errors.phone` aparece junto al campo |
| Guardando | `CustomerFormModal`, `Button` | Indicador de carga y modal no descartable |
| Éxito (escritura) | `useCustomers`, `CustomerFormModal` | Mensaje flash, se invalida el listado y se cierra el modal |

El formulario convierte `null` en `""` al abrir y envía `""` al vaciar el campo: la API lo guarda como `null`.

## 2. Evidencia

| Comando | Resultado |
|---|---|
| `npm test` | 4 archivos, 33 tests, 0 fallos |
| `npm run lint` | Sin hallazgos (exit 0) |
| `npm run build` | Correcto; solo el aviso habitual de chunk mayor de 500 kB |

Integración manual contra el backend local: `admin` crea (201), cambia (200) y borra (204) un cliente;
al vaciar el teléfono, `GET` devuelve `phone: null`; `user` ve la columna «Teléfono» sin botones de escritura.

**Revisión de UI:** no se registró una revisión de UI aparte (por ejemplo con la skill
`web-design-guidelines`). La cobertura de los estados viene de las pruebas de componentes y de la
integración manual. Queda para que la fase Docs · Review decida si hace falta.
