# customer-phone Specification

## Purpose

Permitir registrar y consultar un teléfono opcional por cliente, preservando la compatibilidad y las reglas de acceso de la API existente.

## Requirements

### Requirement: Crear un cliente con teléfono opcional

La API SHALL aceptar en POST un único `phone` opcional que cumpla `^\+?[0-9]{7,15}$`, guardarlo sin cambios y permitir que otros clientes tengan el mismo teléfono.

#### Scenario: Crear con los límites de formato y teléfono repetido
- **WHEN** un admin crea clientes con teléfonos de 7 y 15 dígitos, con y sin `+` inicial, incluyendo dos clientes con el mismo teléfono y distintos emails
- **THEN** cada POST responde 201 con `Location` y `phone` igual al valor enviado, y una consulta posterior responde 200 con ese valor

#### Scenario: Crear sin teléfono
- **WHEN** un admin crea un cliente con `phone` ausente, `null` o `""`
- **THEN** cada POST responde 201 y contiene `"phone": null`, y una consulta posterior responde 200 con `"phone": null`

### Requirement: Reemplazar o borrar el teléfono

La API SHALL permitir que un admin agregue o cambie `phone` mediante PUT; si falta o es `null` o `""`, SHALL guardar `null` y borrar cualquier teléfono anterior.

#### Scenario: Agregar o cambiar teléfono
- **WHEN** un admin hace PUT con un teléfono válido para un cliente existente, previamente con o sin teléfono
- **THEN** responde 200 con el teléfono enviado y un GET posterior responde 200 con el mismo teléfono

#### Scenario: Borrar teléfono
- **WHEN** un admin hace PUT para un cliente con teléfono, enviando `phone` ausente, `null` o `""`
- **THEN** responde 200 con `"phone": null` y un GET posterior responde 200 con `"phone": null`

### Requirement: Rechazar teléfonos inválidos

La API SHALL rechazar en POST y PUT cualquier `phone` no vacío que no cumpla el formato, sin guardar ningún cambio.

#### Scenario: Formato inválido en creación o actualización
- **WHEN** un admin envía un teléfono con 6 o 16 dígitos, espacios, guiones, letras, dígitos no ASCII o un `+` en posición incorrecta mediante POST o PUT
- **THEN** responde 400 con `message` «Algunos datos no son válidos. Revisa los campos e inténtalo de nuevo.» y `errors.phone` contiene «El teléfono debe tener entre 7 y 15 dígitos, con + opcional al inicio y sin espacios ni guiones»
- **AND** una consulta posterior confirma que POST no creó el cliente y PUT no modificó ningún campo existente

### Requirement: Incluir teléfono en lecturas

La API SHALL incluir siempre `phone`, como texto o `null`, en todos los clientes devueltos por las lecturas existentes, incluidos los registrados antes del cambio.

#### Scenario: Consultar teléfonos como usuario
- **WHEN** un usuario con rol `user` consulta clientes con y sin teléfono mediante GET de listado, por id, por email y búsqueda por nombre
- **THEN** cada respuesta es 200 y cada cliente contiene `phone` con el valor guardado o `null`, nunca `""`

### Requirement: Mantener seguridad de escritura

La API SHALL conservar los permisos y la comprobación CSRF existentes al crear o editar clientes con teléfono.

#### Scenario: Usuario sin permiso intenta escribir
- **WHEN** un usuario con rol `user` intenta crear o editar un cliente con `phone` y un token CSRF válido
- **THEN** responde 403 con `message` «No tienes permisos para realizar esta acción.» y no modifica los datos

#### Scenario: Escritura sin CSRF válido
- **WHEN** un admin intenta crear o editar un cliente sin un token CSRF válido
- **THEN** responde 400 con `message` «No pudimos verificar la solicitud: falta el token CSRF o no es válido. Pide uno nuevo en /api/auth/csrf y envíalo en la cabecera X-CSRF-TOKEN.» y no modifica los datos

### Requirement: Conservar filtros y orden de clientes

La API SHALL mantener los filtros y campos de orden existentes sin agregar `phone` como filtro ni como criterio de orden.

#### Scenario: Solicitar orden por teléfono
- **WHEN** un usuario autorizado solicita GET de clientes con `sort=phone`
- **THEN** responde 400 con `errors.sort` «Solo se puede ordenar por name, lastName, email o createdAt»
