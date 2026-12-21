# HU-01 · Teléfono del cliente: diseño e implementación del backend

| | |
|---|---|
| **Issue** | [HU-01: Teléfono del cliente](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/issues/2) |
| **Fase** | Backend (diseño e implementación) |
| **Contrato** | [`01-api-contrato.md`](01-api-contrato.md) |
| **OpenAPI** | [`openapi.yml`](openapi.yml) |
| **Responsable** | Responsable del backend |

## 1. Alcance

El backend agrega el campo opcional `phone` a `Customer`. Se conserva el contrato REST existente: no se crean rutas ni cambian roles, status HTTP o cabeceras CSRF.

El campo acepta `null` o una cadena que cumple `^\+?[0-9]{7,15}$`. Al crear o editar, `null`, `""` o el campo ausente se normalizan a `null`. Un valor inválido se rechaza antes de modificar entidades o ejecutar persistencia.

## 2. Lógica por capa

### Entity: `Customer`

Añadir:

```java
@Column(length = 16)
private String phone;
```

La columna es nullable y no es única. Se agregan `getPhone()` y `setPhone(String phone)`.

No se modifica la auditoría `createdAt`/`updatedAt`.

### DTO: `CustomerDto`

Añadir `phone` después de `email`, antes de las fechas de auditoría:

```java
@Pattern(regexp = "^\\+?[0-9]{7,15}$",
        message = "El teléfono debe tener entre 7 y 15 dígitos, con + opcional al inicio y sin espacios ni guiones")
String phone,
```

`@Pattern` no rechaza `null`, por lo que el campo puede omitirse o valer `null`. No se añade `@Size`: el patrón ya limita la longitud a 16 y un segundo mensaje no estaría en el contrato.

`""` se convierte en `null` en el constructor compacto del record. `@Valid` se ejecuta en el controller, antes del service: si la conversión se hiciera allí, `@Pattern` ya habría respondido 400.

```java
public CustomerDto {
    if (phone != null && phone.isEmpty()) {
        phone = null;
    }
}
```

Se usa `isEmpty()` y no `isBlank()` ni `trim()`: un texto con solo espacios, o con espacios al final, es un error 400 según el contrato.

Se mantiene el constructor sin teléfono ni fechas, para compatibilidad con el código actual:

```java
public CustomerDto(Long id, String name, String lastName, String email) {
    this(id, name, lastName, email, null, null, null);
}
```

Orden de los componentes:

```text
(id, name, lastName, email, phone, createdAt, updatedAt)
```

### Mapper: `CustomerMapper`

- `toDto`: incluye `entity.getPhone()` en `phone`.
- `toEntity`: usa `updateEntity`, que también copia el teléfono normalizado.
- `updateEntity`: asigna `entity.setPhone(dto.phone())` junto a los campos editables.

El id y las fechas de auditoría siguen fuera de `updateEntity`.

### Repository: `CustomerRepository`

No requiere cambios. Las consultas existentes devuelven `Customer` completo y el mapper incluirá `phone` en todas las respuestas de DTO.

### Service: `CustomerServiceImpl`

No requiere cambios: el DTO ya llega con `phone` normalizado.

La actualización de un cliente existente usa el valor enviado: si falta `phone`, es `null` y el mapper borra el anterior. No hay fusión parcial.

### Controller: `CustomerController`

No requiere cambios de ruta ni de anotaciones. La nueva propiedad se propaga porque el controller continúa aceptando `@Valid CustomerDto` y delegando al service.

Debe permanecer la protección existente: `@RolesAllowed` en escritura y lectura según cada endpoint, además del token CSRF en POST/PUT.

## 3. Cambio del modelo de datos

La columna nueva usa este nombre físico:

| Propiedad | Columna | Tipo PostgreSQL | Nulabilidad | Límite |
|---|---|---|---|---|
| `phone` | `phone` | `varchar(16)` | Sí | 16 caracteres |

SQL de la migración:

```sql
ALTER TABLE customers
    ADD COLUMN phone varchar(16);
```

La columna puede ser nula para que los clientes existentes sigan funcionando sin teléfono. No lleva índice ni restricción única.

### Aplicación

- La tabla se crea o modifica con `ALTER TABLE` antes de levantar la versión de backend contra producción.
- `%prod` usa `validate`; Hibernate no debe crear la columna automáticamente.
- No ejecutar `./mvnw quarkus:dev` para hacer la migración sin coordinación: `%dev` comparte Supabase con producción y puede modificar el esquema.
- Después de aplicar la columna, `update` puede usarla sin una migración posterior.

## 4. Plan de seguridad y validación

- Lectura: `GET` sigue admitiendo los roles `user` y `admin`.
- Escritura: `POST` y `PUT` siguen requiriendo `admin`.
- CSRF: POST y PUT siguen exigiendo `X-CSRF-TOKEN`.
- No se aplica al teléfono ninguna normalización distinta a la descrita.
- `phone` no contiene datos secretos ni se registra en el log.
- Bean Validation devuelve el catálogo existente `ErrorDto` con `errors.phone`.
- Se rechaza cualquier cadena que no sea `null`, `""`, o coincida con el patrón completo.
- Un teléfono repetido no activa ninguna restricción ni conflicto.

## 5. Pruebas previstas

### Service

- Crear con teléfono válido conserva el valor.
- Crear sin teléfono persiste `null`.
- Crear con `""` persiste `null`.
- Editar agrega, cambia y borra el teléfono.
- Un teléfono válido no choca con el de otro cliente.
- Clientes existentes tienen `phone == null` al mapearlos.

### Controller

- POST válido devuelve `201` y `phone` en la respuesta.
- PUT válido devuelve `200` y `phone` actualizado.
- PUT con `""` devuelve `null` en la respuesta.
- POST o PUT con formato inválido devuelve `400` y `errors.phone` con el mensaje aprobado.
- Un rol `user` recibe `403` al intentar crear o editar.
- POST y PUT sin CSRF conservan la respuesta `400` existente.

## 6. Checklist de implementación

1. Agregar `phone` a `Customer` y sus getters/setters.
2. Agregar `phone` al record `CustomerDto`, el patrón y el constructor compatible.
3. Propagar `phone` en `CustomerMapper`.
4. Normalizar `""` a `null` en el constructor compacto de `CustomerDto`.
5. Agregar la columna en la base de datos antes de validar con `validate`.
6. Actualizar tests de service y controller con la matriz anterior.
7. Ejecutar tests y recoger el resultado real.

## 7. Evidencia

Ejecutado el 2026-12-21 con Podman, contra un `postgres:18` temporal de Dev Services:

```bash
DOCKER_HOST=unix:///run/user/$(id -u)/podman/podman.sock TESTCONTAINERS_RYUK_DISABLED=true ./mvnw test
```

```text
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0 -- AuthFlowTest
Tests run: 39, Failures: 0, Errors: 0, Skipped: 0 -- CustomerControllerTest
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0 -- UserControllerTest
Tests run: 17, Failures: 0, Errors: 0, Skipped: 0 -- CustomerServiceTest
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0 -- UserServiceTest
Tests run: 82, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Pendiente: aplicar la columna `phone` en Supabase (sección 3) antes de desplegar.
