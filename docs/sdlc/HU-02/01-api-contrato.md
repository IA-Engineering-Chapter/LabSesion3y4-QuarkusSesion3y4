# HU-02 · Teléfono del cliente (OpenSpec): contrato de la API

| | |
|---|---|
| **Issue** | [HU-02: Teléfono del cliente (OpenSpec)](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/issues/4) |
| **Fase** | API (contrato) |
| **Estado** | Aprobado el 2026-12-24 |
| **Revisan** | Responsable del backend y responsable del frontend |
| **Antecedente** | [HU-01](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/blob/main/docs/sdlc/HU-01/01-api-contrato.md), con la misma historia |

HU-02 repite HU-01 para practicar con OpenSpec: las fases Backend y Frontend se hacen con
`/openspec-propose` + `/openspec-apply-change` sobre una rama **sin** el teléfono (ver supuesto 1).

El cliente gana un campo opcional, `phone`. No hay endpoints nuevos ni cambian rutas, roles o status.

## 1. Endpoints modificados

| Método | Ruta | Rol | Cambio |
|---|---|---|---|
| GET | `/api/customers` | user, admin | Cada cliente de `content` incluye `phone` |
| GET | `/api/customers/{id}` | user, admin | La respuesta incluye `phone` |
| GET | `/api/customers/email/{email}` | user, admin | La respuesta incluye `phone` |
| GET | `/api/customers/search?term=` | user, admin | Cada cliente incluye `phone` |
| POST | `/api/customers` | admin | Acepta y devuelve `phone` |
| PUT | `/api/customers/{id}` | admin | Acepta y devuelve `phone` |

`DELETE /api/customers/{id}` no cambia. Los filtros y campos de orden del listado tampoco: filtrar u
ordenar por teléfono está fuera de alcance. POST y PUT siguen exigiendo la cabecera `X-CSRF-TOKEN`.

## 2. Esquema

### Campo nuevo: `phone`

| Propiedad | Valor |
|---|---|
| Tipo | string o `null` |
| Obligatorio | No |
| Valor por defecto | `null` |
| Formato | `+` opcional al inicio y de 7 a 15 dígitos (0-9), sin espacios ni guiones |
| Expresión regular | `^\+?[0-9]{7,15}$` |
| Longitud máxima | 16 caracteres |
| Único | No: dos clientes pueden tener el mismo teléfono («repetible» en la issue) |
| Cantidad | Uno por cliente |

**Al enviar (POST y PUT):**

| `phone` en el body | Resultado |
|---|---|
| Valor válido | Se guarda tal como llega |
| `null`, `""` o ausente | Se guarda `null`; en un PUT, **borra** el teléfono anterior |
| Cualquier otro texto, incluidos solo espacios | 400 y no se guarda nada |

**Al recibir:** `phone` siempre está presente, con su valor o con `null`; nunca llega como `""`.

### Cliente completo

| Campo | Tipo | Al enviar | Límites |
|---|---|---|---|
| `id` | entero | Se ignora | — |
| `name` | string | Obligatorio | Hasta 80 caracteres |
| `lastName` | string | Obligatorio | Hasta 80 caracteres |
| `email` | string | Obligatorio | Formato email, hasta 150 caracteres, único |
| **`phone`** | string o `null` | **Opcional** | **Ver arriba** |
| `createdAt` | fecha y hora | Se ignora | — |
| `updatedAt` | fecha y hora o `null` | Se ignora | — |

Ningún campo es sensible: el cliente no tiene datos que se oculten en la respuesta.

## 3. Catálogo de errores

Todos usan `ErrorDto`. Solo el primero es nuevo.

| Status | Endpoints | Cuándo | Mensaje |
|---|---|---|---|
| **400** | POST, PUT | **`phone` no cumple el formato** | `message`: «Algunos datos no son válidos. Revisa los campos e inténtalo de nuevo.»<br>`errors.phone`: **«El teléfono debe tener entre 7 y 15 dígitos, con + opcional al inicio y sin espacios ni guiones»** |
| 400 | POST, PUT | Otro campo no es válido | El mismo `message`; el detalle va en `errors.<campo>` |
| 400 | POST, PUT | Body vacío | El mismo `message`; `errors.customer`: «Envía los datos del cliente» |
| 400 | POST, PUT | JSON mal formado | «El cuerpo de la solicitud no es un JSON válido. Revisa el formato e inténtalo de nuevo.» |
| 400 | POST, PUT | Falta el token CSRF o no es válido | «No pudimos verificar la solicitud: falta el token CSRF o no es válido. Pide uno nuevo en /api/auth/csrf y envíalo en la cabecera X-CSRF-TOKEN.» |
| 400 | GET listado y búsqueda | Parámetro no válido, o falta `term` | El mismo `message` de validación; el detalle va en `errors.<parámetro>` |
| 401 | Todos | Sin sesión o sesión expirada | «Debes iniciar sesión para continuar.» |
| 403 | POST, PUT | El rol es `user` | «No tienes permisos para realizar esta acción.» |
| 404 | GET por id, PUT | El cliente no existe | «No encontramos un cliente con el id {id}.» |
| 404 | GET por email | El cliente no existe | «No encontramos un cliente con el email {email}.» |
| 409 | POST, PUT | El email es de otro cliente | «Ya existe un cliente registrado con el email {email}.» |
| 500 | Todos | Error inesperado | «Ocurrió un error inesperado. Inténtalo de nuevo más tarde.» |

Un teléfono repetido **no** es un error.

## 4. Ejemplos

### Crear con teléfono

`POST /api/customers`

```json
{
  "name": "Ana",
  "lastName": "Pérez",
  "email": "ana@ejemplo.com",
  "phone": "+573001234567"
}
```

`201 Created`, con `Location: /api/customers/12`

```json
{
  "id": 12,
  "name": "Ana",
  "lastName": "Pérez",
  "email": "ana@ejemplo.com",
  "phone": "+573001234567",
  "createdAt": "2026-12-24T10:15:30.123456",
  "updatedAt": null
}
```

### Borrar el teléfono al editar

`PUT /api/customers/12`

```json
{
  "name": "Ana",
  "lastName": "Pérez",
  "email": "ana@ejemplo.com",
  "phone": ""
}
```

La respuesta es `200 OK` con `"phone": null`.

### Teléfono no válido

`POST /api/customers` con `"phone": "300-123"` responde `400 Bad Request`:

```json
{
  "status": 400,
  "error": "Solicitud inválida",
  "message": "Algunos datos no son válidos. Revisa los campos e inténtalo de nuevo.",
  "path": "/api/customers",
  "timestamp": "2026-12-24T10:16:02.654321",
  "errors": {
    "phone": [
      "El teléfono debe tener entre 7 y 15 dígitos, con + opcional al inicio y sin espacios ni guiones"
    ]
  }
}
```

### El rol `user` intenta editar

`PUT /api/customers/12` con sesión de rol `user` responde `403 Forbidden`, con
`message`: «No tienes permisos para realizar esta acción.»

## 5. Cobertura de los criterios de aceptación

| # | Criterio | Endpoint o campo |
|---|---|---|
| 1 | Indicar el teléfono al crear y que quede guardado | `POST /api/customers`: `phone` en request y response |
| 2 | Agregar, cambiar o borrar al editar | `PUT /api/customers/{id}`: valor válido, o `null`/`""` para borrar |
| 3 | Guardar sin teléfono | POST y PUT: `phone` es opcional |
| 4 | Formato no válido: no se guarda y el error sale en el campo | POST y PUT: 400 con `errors.phone` |
| 5 | El listado muestra el teléfono o un guion | `GET /api/customers`: `content[].phone`; el frontend muestra el guion si es `null` |
| 6 | El rol `user` lo ve, pero no lo modifica | Los GET admiten `user`; POST y PUT le responden 403 |
| 7 | Los clientes ya registrados siguen funcionando | `phone` es `null` en los existentes |

| Regla de negocio | Dónde queda |
|---|---|
| Opcional y repetible | `phone` no obligatorio y no único (sección 2) |
| `+` opcional y de 7 a 15 dígitos, sin espacios ni guiones | Expresión regular `^\+?[0-9]{7,15}$` |
| Vacío se guarda como nulo | `""` → `null` (sección 2, «Al enviar») |
| API y formulario con la misma validación y mensaje | Mensaje de `errors.phone` en la sección 3; el formulario usa la misma expresión y texto |
| Fuera de alcance: filtrar u ordenar por teléfono | El listado no añade filtros ni campos de orden (sección 1) |

## 6. Compatibilidad

- **Leer:** el frontend actual ignora los campos que no conoce, así que `phone` no lo rompe.
- **Escribir:** un frontend sin `phone` no lo envía. Como un PUT reemplaza al cliente completo, **editar
  desde una versión antigua del frontend borraría el teléfono**. El riesgo existe desde que haya
  teléfonos guardados hasta que se publique el frontend nuevo; también afecta a pestañas abiertas antes.
- **Orden de despliegue:** backend y después frontend, sin cargar teléfonos entre los dos.
- **Base de datos:** en prod (`validate`) la columna debe existir antes de desplegar:
  `ALTER TABLE customers ADD COLUMN phone varchar(16);`. Dev y prod comparten Supabase, donde la columna ya
  existe por HU-01.

## 7. Supuestos

Confirmados con el usuario el 2026-12-24:

1. HU-02 rehace HU-01 desde cero como práctica de OpenSpec. `main` ya tiene el teléfono: las fases Backend y
   Frontend parten de una rama sin ese cambio, y este contrato es el mismo que el de HU-01.
2. «Repetible» significa **no único**: un solo teléfono por cliente, que puede repetirse entre clientes.

Heredados del contrato aprobado de HU-01:

3. El campo se llama `phone`, en inglés como `name` y `lastName`.
4. En un PUT, omitir `phone` lo borra, igual que enviar `null` o `""`.
5. Un texto con solo espacios es un error 400 en la API. El formulario recorta los espacios antes de enviar.
6. El mensaje de error del teléfono es el de la sección 3, y el formulario usa el mismo.
7. `phone` también aparece en las consultas por id, por email y por nombre, porque comparten `CustomerDto`.
