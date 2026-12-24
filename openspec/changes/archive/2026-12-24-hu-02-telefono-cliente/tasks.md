# Tasks

## 1. Dominio

- [x] 1.1 Agregar `phone` nullable de hasta 16 caracteres y sin unicidad a `Customer`; verificar en una prueba de persistencia que admite `null` y teléfonos repetidos.

## 2. DTO y validación

- [x] 2.1 Incorporar `phone` a `CustomerDto`, normalizar solo `""` a `null`, conservar los constructores existentes y aplicar el patrón y mensaje del contrato; verificar límites, `null`, espacios y compatibilidad con pruebas de validación.

## 3. Mapeo y servicio

- [x] 3.1 Mapear `phone` en `CustomerMapper` para creación, actualización y respuesta; verificar valores y `null` con pruebas del mapper.
- [x] 3.2 Cubrir en `CustomerServiceTest` el reemplazo del teléfono al agregarlo, cambiarlo o borrarlo; verificar que cada valor persiste al recargar el cliente.

## 4. Escrituras HTTP

- [x] 4.1 Probar POST con teléfonos de 7 y 15 dígitos, con y sin `+`, y con teléfonos repetidos; verificar 201, `Location` y persistencia.
- [x] 4.2 Probar POST con `phone` ausente, `null` y `""`; verificar 201, propiedad `phone` explícita como `null` y lectura posterior.
- [x] 4.3 Probar PUT para agregar, cambiar y borrar el teléfono mediante campo ausente, `null` y `""`; verificar 200 y persistencia por GET.
- [x] 4.4 Probar POST y PUT con teléfonos inválidos: 6 o 16 dígitos, espacios, guiones, letras, dígitos no ASCII y `+` mal situado; verificar 400, mensaje exacto y ausencia de cambios en el cliente.

## 5. Lecturas y acceso

- [x] 5.1 Probar como `user` las cuatro rutas de lectura con teléfonos y con `null`, incluido un cliente preexistente sin teléfono; verificar 200 y que cada representación incluya `phone`.
- [x] 5.2 Probar POST y PUT como `user` con CSRF válido y como `admin` sin CSRF válido; verificar los 403 y 400 con sus mensajes exactos y que los datos no cambien.
- [x] 5.3 Probar `GET` con `sort=phone`; verificar 400 y el mensaje de ordenación existente.

## 6. Documentación API

- [x] 6.1 Documentar en OpenAPI el formato y la nulabilidad de `phone` y su semántica de reemplazo en PUT, sin modificar el contrato aprobado; verificar que la especificación generada refleje esos datos.

## 7. Integración

- [x] 7.1 Ejecutar `./mvnw test` con Java 25 y PostgreSQL temporal mediante Docker o Podman; verificar las pruebas nuevas y las regresiones existentes.