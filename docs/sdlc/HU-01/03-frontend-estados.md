# HU-01 · Teléfono del cliente: estados de UI del frontend

| | |
|---|---|
| **Issue** | [HU-01: Teléfono del cliente](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/issues/2) |
| **Fase** | Frontend (diseño e implementación) |
| **Contrato** | [`01-api-contrato.md`](01-api-contrato.md) (aprobado el 2026-12-21) |
| **Repositorio** | `LabSesion3y4-ReactSesion3y4`, rama `feature/HU-01-telefono-cliente`, commit [`901f039`](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/commit/901f039) |
| **Estado** | Aprobado el 2026-12-21 tras la prueba manual del responsable del frontend |
| **Responsable** | Responsable del frontend |

## 1. Alcance

El cliente gana el campo opcional `phone` en el formulario de alta y edición y una columna en el
listado. No hay pantallas, rutas, hooks ni llamadas nuevas: `createCustomer` y `updateCustomer`
(`src/api/customerApi.ts`) ya envían el objeto del formulario completo, ahora con `phone`, y siguen
pasando por `src/api/http.ts` (cookie de sesión `HttpOnly` y cabecera `X-CSRF-TOKEN`).
Filtrar y ordenar por teléfono quedan fuera de alcance, como dice la issue.

### Cambios en el código

| Archivo | Cambio |
|---|---|
| `src/schemas/customer.schema.ts` | `customerSchema.phone: z.string().nullable()` (la API siempre lo envía, con valor o `null`). `customerFormSchema.phone`: `trim()` y `^(\+?[0-9]{7,15})?$`, con el mensaje del contrato. |
| `src/components/customers/CustomerForm.tsx` | Campo «Teléfono (opcional)» con `type="tel"`, `inputMode="numeric"`, `autoComplete="tel"`, ayuda con el formato y `phone` en la lista de `applyApiErrors`. |
| `src/components/customers/CustomerFormModal.tsx` | Al editar, `defaultValues.phone = customer.phone ?? ''`. |
| `src/components/customers/CustomerTable.tsx` | Columna «Teléfono» (no ordenable) entre Email y Alta; «—» con texto `sr-only` «Sin teléfono» si es `null`. |

### Regla de validación (espejo del contrato)

| Entrada en el formulario | Se envía | Resultado de la API |
|---|---|---|
| Vacío o solo espacios | `""` (el `trim` lo deja vacío) | 200/201, `phone: null` |
| `+573001234567`, `3001234` | El valor recortado | 200/201, se guarda tal cual |
| ` 3001234 ` | `3001234` | 200/201 |
| `300-123`, `123456`, 16 dígitos, `++1234567` | Nada: Zod lo frena en el cliente | — |

Mensaje en el cliente y en la API: «El teléfono debe tener entre 7 y 15 dígitos, con + opcional al
inicio y sin espacios ni guiones». Comprobado con `safeParse` sobre los casos de la tabla.

Como el formulario envía siempre `phone`, editar un cliente conserva su teléfono (el riesgo de la
sección 6 del contrato desaparece al publicar este frontend).

## 2. Catálogo de estados de UI

| Estado | Dónde | Qué ve el usuario |
|---|---|---|
| **Cargando** | Listado | Filas esqueleto (`SkeletonRows`) con la nueva columna: 6 columnas para admin, 5 para user. Al paginar o filtrar, la tabla anterior atenuada (`keepPreviousData`). |
| **Cargando** | Formulario | Botón Guardar con `loading` y modal no cerrable mientras la mutation está en curso. |
| **Vacío** | Listado sin clientes | `EmptyState` existente («Aún no hay clientes» o «Sin resultados» con filtros). |
| **Vacío** | Cliente sin teléfono | Celda con «—» (lectores de pantalla: «Sin teléfono»). Cubre los clientes ya registrados (criterio 7). |
| **Vacío** | Campo de teléfono | Vacío y válido: se guarda sin teléfono (criterio 3). La ayuda bajo el campo explica el formato. |
| **Error** | Formato inválido (cliente) | Mensaje bajo el campo, borde de error, foco en el primer campo con error; no se envía nada (criterio 4). |
| **Error** | 400 de la API con `errors.phone` | `applyApiErrors` lo coloca bajo el campo y le da el foco. |
| **Error** | 409 de email, 404, 500 o red | Sin cambios: el 409 en el campo email, el resto como `Alert` general del formulario. |
| **Error** | Listado | `ResultsCard` con el mensaje y «Reintentar». |
| **Éxito** | Crear / editar | Flash «Cliente X creado/actualizado», el modal se cierra y el listado se refresca con el teléfono (criterios 1 y 2). |
| **Sin permiso** | Rol `user` | Ve la columna Teléfono, pero no hay botón «Nuevo» ni acciones por fila (criterio 6). Si fuerza un POST/PUT, la API responde 403 y el flash o el formulario muestran su mensaje. |
| **Sin permiso** | Sin sesión | 401: `queryClient` marca la sesión expirada y `RequireAuth` lleva al login (sin cambios). |

## 3. Mapeo estado → componente

| Estado | Componente | Archivo |
|---|---|---|
| Carga del listado | `SkeletonRows` (vía `CustomerTable`, `columns` = 6/5) | `src/components/ui/Table.tsx`, `src/components/customers/CustomerTable.tsx` |
| Listado vacío | `EmptyState` | `src/pages/CustomersPage.tsx` |
| Teléfono `null` | Celda `Td` con «—» + `sr-only` | `src/components/customers/CustomerTable.tsx` |
| Ayuda y error del campo | `Field` (`hint` / `error`) + `Input` con `aria-describedby={describedBy(...)}` | `src/components/customers/CustomerForm.tsx` |
| Error de validación local | `zodResolver(customerFormSchema)` | `src/schemas/customer.schema.ts` |
| Error de la API por campo | `applyApiErrors(..., ['name','lastName','email','phone'], 'email')` | `src/utils/formErrors.ts` |
| Error general del formulario | `Alert tone="error"` | `src/components/customers/CustomerForm.tsx` |
| Error del listado | `ResultsCard` | `src/pages/CustomersPage.tsx` |
| Éxito | `flash.success` en `onSuccess` | `src/hooks/useCustomers.ts` |
| Sin permiso (rol) | `canManage` oculta «Nuevo» y acciones | `src/pages/CustomersPage.tsx`, `CustomerTable.tsx` |
| Sin sesión | `RequireAuth` + 401 en `queryClient` | `src/router.tsx`, `src/queryClient.ts` |

## 4. Evidencia

### `npm run lint`

```text
> react-app@0.0.0 lint
> oxlint

```

Sin avisos ni errores (código de salida 0).

### `npm run build`

```text
> react-app@0.0.0 build
> tsc -b && vite build

vite v8.3.5 building client environment for production...
✓ 2365 modules transformed.
dist/index.html                   1.51 kB │ gzip:   0.76 kB
dist/assets/index-D-Jx-xHo.css   53.15 kB │ gzip:   9.86 kB
dist/assets/index-DhZN_mEF.js   566.22 kB │ gzip: 172.26 kB
(!) Some chunks are larger than 500 kB after minification. …
✓ built in 1.50s
```

Código de salida 0. El aviso de tamaño del bundle ya existía antes de la HU (no lo introduce este cambio).

### Revisión de UI (`web-design-guidelines`)

Archivos: `CustomerForm.tsx`, `CustomerTable.tsx`, `CustomerFormModal.tsx`.

| Hallazgo | Decisión |
|---|---|
| `CustomerForm.tsx:86` – `inputMode="numeric"` muestra en móvil un teclado solo de dígitos, sin `+`. | **Justificado.** Es lo pedido para la HU y se mantiene tras la prueba manual; el `+` se puede pegar o escribir con teclado físico. Alternativa si molesta en móvil: `inputMode="tel"` (incluye `+`). |
| `CustomerForm.tsx:89` – la guía pide que el placeholder termine en «…». | **Justificado.** Se mantiene el estilo del placeholder de email del mismo formulario (`cliente@ejemplo.com`), aprobado en la revisión del Paso 9; la ayuda bajo el campo ya muestra el patrón. |
| Etiqueta con `htmlFor`, `name` (de `register`), `autocomplete="tel"`, `type="tel"`, `spellCheck={false}`. | Cumple. |
| Error junto al campo, con la corrección en el texto, y foco en el primer error. | Cumple. |
| Estado vacío de la celda («—» + `sr-only`), `tabular-nums`, `whitespace-nowrap`; la tabla tiene scroll horizontal (`overflow-x-auto`) con la columna extra. | Cumple. |

## 5. Prueba manual y pendientes

- El responsable del frontend probó la UI contra el backend de la rama el 2026-12-21 y aprobó la fase.
- Para la fase Test: convertir esa prueba en escenarios con evidencia (crear con teléfono, editar
  cambiándolo y borrándolo, formato inválido rechazado en el campo, listado como `user` sin acciones,
  clientes antiguos con «—»).
