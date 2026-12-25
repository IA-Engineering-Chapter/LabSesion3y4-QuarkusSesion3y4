# HU-02: matriz de validación del teléfono del cliente

## Alcance y entradas

- Issue: HU-02, #4.
- Especificación backend: [`openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/specs/customer-phone/spec.md`](../../../openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/specs/customer-phone/spec.md); consolidada en [`openspec/specs/customer-phone/spec.md`](../../../openspec/specs/customer-phone/spec.md).
- Diseño backend: [`openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/design.md`](../../../openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/design.md).
- Diseño frontend reemplazante: [`ReactSesion3y4: openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/design.md`](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/blob/42b6902/openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/design.md).
- Especificación frontend reemplazante: [`ReactSesion3y4: openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/specs/customer-phone/spec.md`](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/blob/42b6902/openspec/changes/archive/2026-12-24-hu-02-telefono-cliente/specs/customer-phone/spec.md); consolidada en [`openspec/specs/customer-phone/spec.md`](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/blob/42b6902/openspec/specs/customer-phone/spec.md).
- Responsable de revisión: QA/implementador independiente.
- Fecha de ejecución: 2026-12-24.

## Matriz backend

| Requisito | Escenario | Prueba (archivo y nombre) | Evidencia |
|---|---|---|---|
| Crear con teléfono opcional | Feliz: teléfonos válidos en los límites y repetidos | `src/test/java/com/andres/course/claude/quarkus/quarkusapi/app/controllers/CustomerControllerTest.java` — `createAcceptsValidPhonesAndAllowsRepeats` | Aprobado en la ejecución Maven: 201, `Location`, persistencia y repetición de teléfono; incluido en 28 pruebas del controlador, todas verdes. |
| Crear con teléfono opcional | Error/alternativa: ausencia, `null` y `""` | `CustomerControllerTest.createNormalizesMissingNullAndEmptyPhoneToNull`; `CustomerServiceTest.phoneIsNullableRepeatableAndMapped` | Aprobado: los tres casos devuelven `phone: null` y persistencia posterior confirmada. |
| Reemplazar o borrar teléfono | Feliz: agregar, cambiar y conservar por PUT | `CustomerControllerTest.updateAddsChangesAndClearsPhone`; `CustomerServiceTest.updateReplacesAddsAndClearsPhone` | Aprobado: PUT 200, reemplazo persistido y GET posterior devuelve el valor actualizado. |
| Reemplazar o borrar teléfono | Error/alternativa: borrar por ausencia, `null` o `""` | `CustomerControllerTest.updateAddsChangesAndClearsPhone`; `CustomerServiceTest.updateReplacesAddsAndClearsPhone` | Aprobado: los tres modos dejan `phone: null` y persisten el borrado. |
| Rechazar teléfonos inválidos | Error: POST y PUT con formatos fuera del contrato | `CustomerControllerTest.invalidPhonesReturnExactFieldErrorAndDoNotChangeData` | Aprobado: 400 con el mensaje exacto de `errors.phone`; POST no crea y PUT no modifica campos existentes. Incluye 6 y 16 dígitos, espacios, guiones, letras, dígitos no ASCII y `+` mal situado. |
| Incluir teléfono en lecturas | Feliz: listado, id, email y búsqueda como `user`, con teléfono y `null` | `CustomerControllerTest.userRoleCanListSearchAndReadPhones` | Aprobado: las cuatro rutas responden 200 y contienen el teléfono o `null`, nunca `""`. |
| Mantener seguridad de escritura | Error: `user` intenta POST o PUT con CSRF válido | `CustomerControllerTest.userRoleCannotCreateUpdateOrDelete` | Aprobado: 403 con el mensaje de permisos y sin cambios. |
| Mantener seguridad de escritura | Error: `admin` escribe sin CSRF válido | `CustomerControllerTest.writeWithoutCsrfTokenReturns400` | Aprobado: 400 con el mensaje CSRF exacto y sin modificación. |
| Conservar filtros y orden | Error: solicitar `sort=phone` | `CustomerControllerTest.sortByPhoneReturnsExistingWhitelistError` | Aprobado: 400 con `errors.sort` y la lista blanca existente. |
| Documentar el contrato API | Feliz: OpenAPI muestra formato y nulabilidad | `CustomerControllerTest.openApiDocumentsPhoneFormatAndNulability` | Aprobado: el esquema documenta tipo string/null, patrón `^\\+?[0-9]{7,15}$`, longitud máxima 16 y semántica de reemplazo. |
| Persistencia y mapeo | Feliz: repetir teléfono y mantener `null` | `CustomerServiceTest.phoneIsNullableRepeatableAndMapped` | Aprobado: persistencia, repetición y mapeo a DTO comprobados. |

## Matriz frontend

| Requisito | Escenario | Prueba (archivo y nombre) | Evidencia |
|---|---|---|---|
| Visualización del teléfono | Feliz: teléfono y `null` en listado sin ordenación | `src/components/customers/CustomerTable.test.tsx` — `shows phone values and a dash for null without sorting controls` | Aprobado: columna «Teléfono», valor recibido o guion y sin control de orden. |
| Estado de carga y columnas | Feliz: cabeceras alineadas en ambos roles | `CustomerTable.test.tsx` — `keeps loading columns aligned (canManage=%s)` | Aprobado para `admin` y `user` mediante tabla por casos. |
| Estado vacío y error | Feliz/alternativa: vacío y reintento tras error | `src/components/layout/ResultsCard.test.tsx` — `keeps an empty result as content`; `shows the load error and retries` | Aprobados: conserva estado vacío y muestra reintento en error. |
| Usuario sin permiso | Feliz: teléfono visible sin controles de escritura | `CustomerTable.test.tsx` — `keeps user view without management actions` | Aprobado: no aparecen crear ni editar en la vista `user`. |
| Contrato de respuesta | Feliz/error: `phone` string/null y rechazo de campo ausente | `src/schemas/customer.schema.test.ts` — `accepts a phone string or null and rejects a missing phone` | Aprobado: el esquema rechaza una respuesta sin `phone` y acepta string o `null`. |
| Conversión al formulario | Feliz: `null` se convierte en cadena vacía | `customer.schema.test.ts` — `maps a nullable response to an always-present form value` | Aprobado: el formulario mantiene una cadena siempre presente. |
| Límites y espacios exteriores | Feliz: 7-15 dígitos, `+` opcional y recorte | `customer.schema.test.ts` — `accepts valid phone %s`; `CustomerForm.test.tsx` — `accepts and submits phone %j` | Aprobados: límites válidos y recorte exterior; el envío conserva el valor normalizado. |
| Formato inválido | Error: 6/16 dígitos, espacios interiores, guiones, letras y `+` incorrecto | `customer.schema.test.ts` — `rejects invalid phone %s`; `CustomerForm.test.tsx` — `rejects invalid phone %s` | Aprobados: el contrato rechaza todos los casos con el mensaje exacto y sin envío válido. |
| Crear, conservar, cambiar y borrar | Feliz/alternativa: alta, precarga, cambio y borrado | `CustomerForm.test.tsx` — `preloads and can clear a phone while preserving the PUT field`; `accepts and submits phone %j` | Aprobados: el campo se precarga, se conserva, se cambia o se envía `""` al borrar. |
| Teléfono repetido | Feliz: repetir teléfono de otro cliente | Cubierto por el alcance del formulario y por `accepts and submits phone %j` sin validación de unicidad; backend cubierto por `createAcceptsValidPhonesAndAllowsRepeats` | Aprobado por la combinación frontend/backend: el formulario no rechaza duplicados y el API sí permite repetir. |
| Error de teléfono del API | Error: `errors.phone` | `CustomerForm.test.tsx` — `shows an API phone error beside the phone field` | Aprobado: el modal permanece abierto y muestra el mensaje junto al campo. |

## Evidencia ejecutable

### Backend

Comando:

```text
./mvnw test
```

Resultado real:

```text
Tests run: 70, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 01:51 min
Finished at: 2026-12-24 14:42:44
```

Desglose relevante:

- `AuthFlowTest`: 8 pruebas, 0 fallos.
- `CustomerControllerTest`: 28 pruebas, 0 fallos.
- `UserControllerTest`: 8 pruebas, 0 fallos.
- `CustomerServiceTest`: 16 pruebas, 0 fallos.
- `UserServiceTest`: 10 pruebas, 0 fallos.
- Base de datos: PostgreSQL 18 temporal mediante Dev Services/Testcontainers, sin usar Supabase.

### Frontend

Comandos:

```text
npm test
npm run lint
npm run build
```

Resultados reales:

- `npm test`: 4 archivos y 33 pruebas aprobadas, 0 fallos.
- `npm run lint`: exit 0, sin errores.
- `npm run build`: exit 0, compilación y empaquetado completados. Vite informó un único aviso de chunk mayor de 500 kB, sin impedir el build.

### Integración manual ya verificada

La tarea frontend 4.2 ya registra una comprobación realizada el 2026-12-24 contra el backend compatible:

- Sesión `admin` autenticada con backend vivo en `http://localhost:8080`.
- Ciclo del cliente: creación 201, cambio 200 y borrado 204.
- Lectura posterior 200; al borrar el teléfono, `GET` devolvió `phone: null`.
- En navegador, la sesión `user` mostró la columna «Teléfono» sin botones de creación o edición.

## Conclusión

La HU-02 tiene cobertura feliz y de error para todos los requisitos aprobados de backend y frontend. Las suites automatizadas están verdes y la integración manual compatible ya está documentada.
