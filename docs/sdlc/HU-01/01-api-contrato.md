# HU-01 · Teléfono del cliente: contrato de la API

| | |
|---|---|
| **Issue** | [HU-01: Teléfono del cliente](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/issues/2) |
| **Fase** | API (contrato) |
| **Estado** | Aprobado el 2026-12-21 |
| **Revisan** | Responsable del backend y responsable del frontend |
| **OpenAPI** | [`openapi.yml`](openapi.yml) |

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

`DELETE /api/customers/{id}` no cambia. Los filtros y campos de orden del listado tampoco.
POST y PUT siguen exigiendo la cabecera `X-CSRF-TOKEN`.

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
| Único | No: puede repetirse entre clientes |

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
  "createdAt": "2026-12-21T10:15:30.123456",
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
  "timestamp": "2026-12-21T10:16:02.654321",
  "errors": {
    "phone": [
      "El teléfono debe tener entre 7 y 15 dígitos, con + opcional al inicio y sin espacios ni guiones"
    ]
  }
}
```

## 5. Cobertura de los criterios de aceptación

| # | Criterio | Endpoint o campo |
|---|---|---|
| 1 | Indicar el teléfono al crear | `POST /api/customers`: `phone` en request y response |
| 2 | Agregar, cambiar o borrar al editar | `PUT /api/customers/{id}`: valor válido, o `null`/`""` para borrar |
| 3 | Guardar sin teléfono | POST y PUT: `phone` es opcional |
| 4 | Formato no válido: no se guarda y el error sale en el campo | POST y PUT: 400 con `errors.phone` |
| 5 | El listado muestra el teléfono o un guion | `GET /api/customers`: `content[].phone`; el frontend muestra el guion si es `null` |
| 6 | El rol `user` lo ve, pero no lo modifica | Los GET admiten `user`; POST y PUT le responden 403 |
| 7 | Los clientes ya registrados siguen funcionando | `phone` es `null` en los existentes |

## 6. Compatibilidad

- **Leer:** el frontend actual ignora los campos que no conoce, así que `phone` no lo rompe.
- **Escribir:** el frontend actual no envía `phone`. Como un PUT reemplaza al cliente completo, **editar
  desde una versión antigua del frontend borraría el teléfono**. El riesgo existe desde que haya
  teléfonos guardados hasta que se publique el frontend nuevo; también afecta a pestañas abiertas antes.
- **Orden de despliegue:** backend y después frontend, sin cargar teléfonos entre los dos.

## 7. Supuestos confirmados

1. El campo se llama `phone`, en inglés como `name` y `lastName`.
2. En un PUT, omitir `phone` lo borra, igual que enviar `null` o `""`.
3. Un texto con solo espacios es un error 400 en la API. El formulario recorta los espacios antes de enviar.
4. El mensaje de error del teléfono es el de la sección 3, y el formulario usa el mismo.
5. `phone` también aparece en las consultas por id, por email y por nombre, porque comparten `CustomerDto`.
