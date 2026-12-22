# HU-01 · Teléfono del cliente: matriz de pruebas

| | |
|---|---|
| **Issue** | [HU-01: Teléfono del cliente](https://github.com/IA-Engineering-Chapter/LabSesion3y4-QuarkusSesion3y4/issues/2) |
| **Fase** | Test (validación) |
| **Entradas** | [`02-backend-diseno.md`](02-backend-diseno.md), [`03-frontend-estados.md`](03-frontend-estados.md) |
| **Repositorios** | Backend `LabSesion3y4-QuarkusSesion3y4` y frontend `LabSesion3y4-ReactSesion3y4`, rama `feature/HU-01-telefono-cliente` en ambos |
| **Commit del frontend** | [`34d9f36`](https://github.com/IA-Engineering-Chapter/LabSesion3y4-ReactSesion3y4/commit/34d9f36) (Vitest y pruebas) |
| **Revisa** | QA, o quien no implementó la HU |

## 1. Herramientas

| Lado | Herramientas | Base de datos |
|---|---|---|
| Backend | JUnit 5, REST Assured, `@TestSecurity` | PostgreSQL temporal de Dev Services (`postgres:18` con Podman). Nunca Supabase. |
| Frontend | Vitest 5, Testing Library (React, user-event, jest-dom), jsdom | No aplica: los componentes se prueban sin red. |

En esta fase se instalaron Vitest y Testing Library en el frontend, porque no tenía script `test`:
`"test": "vitest run"`, configuración `test` en `vite.config.ts` y `src/test/setup.ts`.
Todos los datos son ficticios (`ana@ejemplo.com`, teléfonos inventados) y no hay credenciales.

Abreviaturas de los archivos:

- **CCT**: `src/test/java/.../app/controllers/CustomerControllerTest.java` (backend)
- **CST**: `src/test/java/.../app/services/CustomerServiceTest.java` (backend)
- **SCH**: `src/schemas/customer.schema.test.ts` (frontend)
- **CF**: `src/components/customers/CustomerForm.test.tsx` (frontend)
- **CT**: `src/components/customers/CustomerTable.test.tsx` (frontend)

## 2. Matriz

Cada criterio tiene al menos un escenario feliz (✅) y uno de error (❌). La evidencia es la salida de la
sección 3: todas las pruebas listadas pasaron.

| Requisito | Escenario | Prueba (archivo y nombre del test) | Evidencia |
|---|---|---|---|
| **1.** Al crear puedo indicar el teléfono y queda guardado | ✅ POST con teléfono válido (7 y 15 dígitos, con y sin `+`) → 201 con `phone`, y aparece en listado, por id, por email y en la búsqueda | CCT `createWithValidPhoneReturnsItInEveryQuery` [1–4] | `mvnw test` |
| | ✅ El service guarda el valor tal cual | CST `createKeepsPhoneAndAllowsRepeatingIt` | `mvnw test` |
| | ✅ El formulario envía el teléfono al crear | CF `envía el teléfono al crear` | `npm test` |
| | ✅ El campo es `type="tel"`, `inputMode="numeric"`, `autocomplete="tel"` y tiene la ayuda del formato | CF `muestra el campo con type tel, inputMode numeric y autocomplete tel` | `npm test` |
| | ❌ POST con formato inválido → 400 y no se guarda nada | CCT `invalidPhoneReturns400AndSavesNothing` [1–9] | `mvnw test` |
| **2.** Al editar puedo agregar, cambiar o borrar el teléfono | ✅ El service agrega, cambia y borra (`""` → `null`) | CST `updateAddsChangesAndClearsPhone` | `mvnw test` |
| | ✅ PUT cambia el teléfono; con `""`, `null` o sin el campo lo borra | CCT `updateChangesPhoneAndClearsItWhenEmptyNullOrMissing` | `mvnw test` |
| | ✅ El formulario de edición carga el teléfono y envía el nuevo | CF `al editar carga el teléfono y permite cambiarlo`; SCH `toCustomerFormValues › carga el teléfono al editar` | `npm test` |
| | ✅ Vaciar el campo al editar envía `""` (la API guarda `null`) | CF `al editar permite borrar el teléfono` | `npm test` |
| | ❌ PUT con formato inválido → 400 y se conserva el teléfono anterior | CCT `invalidPhoneReturns400AndSavesNothing` [1–9] (segunda mitad) | `mvnw test` |
| **3.** Puedo guardar un cliente sin teléfono | ✅ Sin el campo o con `""` se guarda `null` | CST `createWithoutPhoneOrWithEmptyPhoneStoresNull`; CCT `createWithEmptyPhoneReturnsNull` | `mvnw test` |
| | ✅ El formulario permite enviar con el campo vacío | CF `permite guardar sin teléfono`; SCH `deja vacío "" para que la API guarde null` | `npm test` |
| | ❌ Solo espacios: la API responde 400; el formulario los recorta y envía `""` (supuesto 3 del contrato) | CCT `invalidPhoneReturns400AndSavesNothing` [6] (`"   "`); SCH `deja vacío "   " para que la API guarde null`, `recorta los espacios de los extremos antes de enviar` | `mvnw test`, `npm test` |
| **4.** Formato inválido: no se guarda y el error sale en el campo | ✅ Formatos válidos aceptados por el esquema del formulario | SCH `acepta +573001234567`, `acepta 3001234`, `acepta 123456789012345`, `acepta +123456789012345` | `npm test` |
| | ❌ El esquema rechaza 6 dígitos, 16 dígitos, guiones, espacios, `++` y letras con el mensaje del contrato | SCH `rechaza 300-123 …`, `rechaza 123456 …`, `rechaza 1234567890123456 …`, `rechaza ++1234567 …`, `rechaza 300 123 4567 …`, `rechaza abcdefg …` | `npm test` |
| | ❌ El formulario muestra el error bajo el campo (`aria-invalid`, `aria-describedby`), le da el foco y no envía | CF `con formato inválido muestra el error en el campo y no envía` | `npm test` |
| | ❌ El 400 de la API con `errors.phone` aparece en el campo y le da el foco | CF `coloca en el campo el 400 de la API con errors.phone` | `npm test` |
| | ❌ La API responde 400 con `errors.phone` y el mensaje aprobado | CCT `invalidPhoneReturns400AndSavesNothing` [1–9] | `mvnw test` |
| **5.** El listado muestra el teléfono, o un guion si no tiene | ✅ `GET /api/customers` incluye `content[].phone` | CCT `createWithValidPhoneReturnsItInEveryQuery` | `mvnw test` |
| | ✅ La tabla tiene la columna Teléfono con el número | CT `muestra la columna Teléfono con el número del cliente` | `npm test` |
| | ✅ Con `phone: null` la celda muestra «—» (oculto a lectores) y el texto «Sin teléfono» | CT `muestra un guion si el cliente no tiene teléfono (clientes antiguos)` | `npm test` |
| | ❌ Una respuesta sin el campo `phone` no pasa la validación Zod (el contrato dice que siempre viene) | SCH `rechaza una respuesta sin el campo phone` | `npm test` |
| **6.** El rol `user` ve el teléfono, pero no lo modifica | ✅ `user` lee el teléfono con GET | CCT `userRoleSeesPhoneButCannotChangeIt` | `mvnw test` |
| | ✅ La tabla del rol `user` muestra el teléfono | CT `el rol user ve el teléfono, pero sin acciones de editar ni eliminar` | `npm test` |
| | ❌ `user` recibe 403 en PUT y el teléfono no cambia | CCT `userRoleSeesPhoneButCannotChangeIt` | `mvnw test` |
| | ❌ La tabla del rol `user` no tiene acciones de editar ni eliminar (y la de admin sí) | CT `el rol user ve el teléfono, pero sin acciones…`, `el rol admin tiene las acciones de editar y eliminar` | `npm test` |
| **7.** Los clientes ya registrados siguen funcionando sin teléfono | ✅ Un cliente insertado sin `phone` responde `phone: null` (la clave existe) | CCT `customerWithoutPhoneReturnsNull` | `mvnw test` |
| | ✅ La respuesta con `phone: null` es válida y el formulario recibe `''` | SCH `acepta la respuesta con teléfono o con null (clientes antiguos)`, `toCustomerFormValues › convierte null en vacío para el input` | `npm test` |
| | ✅ La tabla muestra «—» para ellos | CT `muestra un guion si el cliente no tiene teléfono (clientes antiguos)` | `npm test` |
| | ❌ Un PUT sin `phone` (frontend antiguo) borra el teléfono: riesgo documentado en la sección 6 del contrato | CCT `updateChangesPhoneAndClearsItWhenEmptyNullOrMissing` (caso «sin el campo») | `mvnw test` |

### Regla de negocio sin criterio propio

| Regla | Prueba | Evidencia |
|---|---|---|
| El teléfono puede repetirse entre clientes | CST `createKeepsPhoneAndAllowsRepeatingIt` | `mvnw test` |
| POST y PUT siguen exigiendo CSRF | Tests de CSRF existentes en CCT (sin cambios en esta HU) | `mvnw test` |

## 3. Evidencia

### Backend: `./mvnw test`

Ejecutado el 2026-12-21 con Podman, contra un `postgres:18` temporal de Dev Services:

```bash
DOCKER_HOST=unix:///run/user/$(id -u)/podman/podman.sock TESTCONTAINERS_RYUK_DISABLED=true ./mvnw test
```

```text
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 14.82 s -- in ...controllers.AuthFlowTest
Tests run: 39, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 6.290 s -- in ...controllers.CustomerControllerTest
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.876 s -- in ...controllers.UserControllerTest
Tests run: 17, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.177 s -- in ...services.CustomerServiceTest
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.371 s -- in ...services.UserServiceTest
```

82 pruebas, 0 fallos (resumen de `target/surefire-reports`). Las de `phone` son 20 casos: 17 en CCT
(4 + 9 parametrizados y 4 simples) y 3 en CST.

### Frontend: `npm test`

```text
 RUN  v5.1.2 /home/femero1978/projects/IA-Engineering-Chapter/LabSesion3y4/ReactSesion3y4

 ✓ src/schemas/customer.schema.test.ts > customerFormSchema.phone > acepta +573001234567 6ms
 ✓ src/schemas/customer.schema.test.ts > customerFormSchema.phone > acepta 3001234 1ms
 ✓ src/schemas/customer.schema.test.ts > customerFormSchema.phone > acepta 123456789012345 0ms
 ✓ src/schemas/customer.schema.test.ts > customerFormSchema.phone > acepta +123456789012345 0ms
 ✓ src/schemas/customer.schema.test.ts > customerFormSchema.phone > deja vacío "" para que la API guarde null 0ms
 ✓ src/schemas/customer.schema.test.ts > customerFormSchema.phone > deja vacío "   " para que la API guarde null 0ms
 ✓ src/schemas/customer.schema.test.ts > customerFormSchema.phone > recorta los espacios de los extremos antes de enviar 0ms
 ✓ src/schemas/customer.schema.test.ts > customerFormSchema.phone > rechaza 300-123 con el mensaje del contrato 2ms
 ✓ src/schemas/customer.schema.test.ts > customerFormSchema.phone > rechaza 123456 con el mensaje del contrato 1ms
 ✓ src/schemas/customer.schema.test.ts > customerFormSchema.phone > rechaza 1234567890123456 con el mensaje del contrato 1ms
 ✓ src/schemas/customer.schema.test.ts > customerFormSchema.phone > rechaza ++1234567 con el mensaje del contrato 1ms
 ✓ src/schemas/customer.schema.test.ts > customerFormSchema.phone > rechaza 300 123 4567 con el mensaje del contrato 0ms
 ✓ src/schemas/customer.schema.test.ts > customerFormSchema.phone > rechaza abcdefg con el mensaje del contrato 0ms
 ✓ src/schemas/customer.schema.test.ts > customerSchema.phone > acepta la respuesta con teléfono o con null (clientes antiguos) 2ms
 ✓ src/schemas/customer.schema.test.ts > customerSchema.phone > rechaza una respuesta sin el campo phone 0ms
 ✓ src/schemas/customer.schema.test.ts > toCustomerFormValues > carga el teléfono al editar 0ms
 ✓ src/schemas/customer.schema.test.ts > toCustomerFormValues > convierte null en vacío para el input 0ms
 ✓ src/components/customers/CustomerTable.test.tsx > CustomerTable: teléfono > muestra la columna Teléfono con el número del cliente 133ms
 ✓ src/components/customers/CustomerTable.test.tsx > CustomerTable: teléfono > muestra un guion si el cliente no tiene teléfono (clientes antiguos) 22ms
 ✓ src/components/customers/CustomerTable.test.tsx > CustomerTable: teléfono > el rol user ve el teléfono, pero sin acciones de editar ni eliminar 18ms
 ✓ src/components/customers/CustomerTable.test.tsx > CustomerTable: teléfono > el rol admin tiene las acciones de editar y eliminar 16ms
 ✓ src/components/customers/CustomerForm.test.tsx > CustomerForm: teléfono > muestra el campo con type tel, inputMode numeric y autocomplete tel 87ms
 ✓ src/components/customers/CustomerForm.test.tsx > CustomerForm: teléfono > envía el teléfono al crear 194ms
 ✓ src/components/customers/CustomerForm.test.tsx > CustomerForm: teléfono > permite guardar sin teléfono 111ms
 ✓ src/components/customers/CustomerForm.test.tsx > CustomerForm: teléfono > con formato inválido muestra el error en el campo y no envía 131ms
 ✓ src/components/customers/CustomerForm.test.tsx > CustomerForm: teléfono > coloca en el campo el 400 de la API con errors.phone 111ms
 ✓ src/components/customers/CustomerForm.test.tsx > CustomerForm: teléfono > al editar carga el teléfono y permite cambiarlo 57ms
 ✓ src/components/customers/CustomerForm.test.tsx > CustomerForm: teléfono > al editar permite borrar el teléfono 23ms

 Test Files  3 passed (3)
      Tests  28 passed (28)
```

(Salida de `npx vitest run --reporter=verbose`; `npm test` ejecuta `vitest run` con el reporter por defecto
y da el mismo resultado: 3 archivos, 28 pruebas.) `npm run lint` y `npm run build` siguen sin errores.

**Las pruebas detectan fallos.** Se rompió el código a propósito y se volvió a ejecutar: quitar `phone`
de `applyApiErrors` hace fallar «coloca en el campo el 400 de la API con errors.phone», y quitar el guion
de la tabla hace fallar «muestra un guion si el cliente no tiene teléfono». Después se restauró el código.

## 4. Prueba manual

| Qué | Por qué no se automatiza |
|---|---|
| Flujo completo en el navegador contra el backend de la rama: login, crear, editar y borrar el teléfono, formato inválido y listado. Lo hizo el responsable del frontend el 2026-12-21 (ver `03-frontend-estados.md`). | El proyecto no tiene herramienta end-to-end (Playwright o similar), y la integración la cubren las pruebas de la API (REST Assured, base real) y las de componentes (Vitest). Montar e2e solo para esta HU no compensa; se propone como mejora aparte. |
| Teclado numérico en el móvil con `inputMode="numeric"` (no aparece la tecla `+`). | Depende del sistema operativo del dispositivo; jsdom solo puede comprobar el atributo (CF `muestra el campo con type tel…`). |

## 5. Cambios de código de esta fase

- **Frontend:** Vitest y Testing Library como dependencias de desarrollo, script `test`, bloque `test` en
  `vite.config.ts`, `src/test/setup.ts` y `src/test/customers.ts` (datos ficticios), y los tres archivos de
  pruebas. Se extrajo `toCustomerFormValues` (`customer.schema.ts`) del modal para poder probar la carga del
  teléfono al editar; `CustomerFormModal` la usa sin cambiar su comportamiento.
- **Backend:** sin cambios; las pruebas ya estaban en la fase Backend y se volvieron a ejecutar.

## 6. Resultado

Los 7 criterios de aceptación tienen escenarios felices y de error con pruebas automatizadas en verde
(82 en el backend, 28 en el frontend). No hay hallazgos abiertos. Pendiente para Docs · Review: aplicar la
columna `phone` en Supabase antes de desplegar (`02-backend-diseno.md`, sección 3) y desplegar el backend
antes que el frontend.
