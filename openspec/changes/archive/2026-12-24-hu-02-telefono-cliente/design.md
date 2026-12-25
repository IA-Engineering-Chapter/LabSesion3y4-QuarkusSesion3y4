# Design: teléfono del cliente

## Context

La entidad `Customer`, `CustomerDto` y `CustomerMapper` aún no contienen teléfono. `CustomerServiceImpl` utiliza el mapper para crear, actualizar y devolver las cuatro lecturas, mientras `CustomerController` valida los cuerpos y aplica roles. `GlobalExceptionMapper` ya agrupa los errores de Bean Validation por campo. Ver [propuesta](proposal.md) y [especificación](specs/customer-phone/spec.md).

El perfil de pruebas utiliza PostgreSQL temporal; desarrollo usa `update` y producción `validate`. Dev y prod comparten Supabase: no arrancar `quarkus:dev` con el modelo modificado sin avisar.

## Goals / Non-Goals

**Goals:** conservar una única representación y regla de validación para todas las rutas; hacer explícitos la evolución de esquema, la seguridad y la compatibilidad de despliegue.

**Non-Goals:** modificar consultas, reglas de email, seguridad general, dependencias o frontend. No convertir PUT en actualización parcial.

## Decisions

1. **Datos:** agregar `phone` a `Customer` como `varchar(16)` nullable y sin unicidad. Las filas existentes quedan con `null`; no hace falta modificar `CustomerRepository`. Frente a una tabla de teléfonos, un único campo refleja el contrato de un número por cliente.
2. **DTO y validación:** agregar `phone` al record `CustomerDto`. Normalizar únicamente `""` a `null` en su constructor compacto, antes de Bean Validation, y validar con `@Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "El teléfono debe tener entre 7 y 15 dígitos, con + opcional al inicio y sin espacios ni guiones")`. `null` es válido para `@Pattern`; no aplicar `trim` ni `isBlank`, que aceptarían espacios prohibidos. Mantener o adaptar los constructores convenientes y sus llamadas existentes, según corresponda.
3. **Mapeo y servicio:** copiar `phone` en `toDto` y en `updateEntity`; `toEntity` ya delega en esta última. El servicio conserva sus transacciones y la semántica de reemplazo, por lo que un valor omitido borra el anterior. Se prefiere este flujo al tratamiento especial en cada endpoint.
4. **Errores y respuestas:** mantener `@Valid` y el mapper global existentes para producir 400 con `errors.phone`. Verificar que Jackson incluya la propiedad también cuando sea `null`, no solo que su valor leído resulte nulo. Conservar los demás códigos, encabezados, auditoría y formato de errores.
5. **Seguridad:** mantener GET para `user` y `admin`, escrituras solo para `admin` y CSRF en POST/PUT; no agregar excepciones. Probar lectura y rechazo de escritura con rol `user`, así como rechazo por CSRF faltante o inválido.

## Risks / Trade-offs

- [PUT desde frontend antiguo elimina el teléfono] → desplegar backend y luego frontend sin cargar teléfonos entre ambos; advertir sobre pestañas antiguas y coordinar su actualización.
- [El esquema compartido ya podría contener la columna] → inspeccionar su tipo, nulabilidad y restricciones antes de ejecutar SQL; no aplicar el `ALTER` a ciegas ni eliminar datos existentes.
- [Normalizar espacios aceptaría valores prohibidos] → convertir solamente la cadena vacía exacta; probar espacios solos y alrededor del número.
- [Cambiar el record rompe llamadas Java existentes] → actualizar los constructores o sus consumidores y ejecutar compilación y pruebas de regresión.

## Migration Plan

1. Antes de desplegar, verificar en el destino que `customers.phone` exista como `varchar(16)`, nullable y sin restricción de unicidad. El contrato indica que la columna ya existe en Supabase compartida, pero esto debe verificarse en el entorno real.
2. Solo si no existe, aplicar mediante el procedimiento autorizado de base de datos:

   ```sql
   ALTER TABLE customers ADD COLUMN phone varchar(16);
   ```

   Si existe con propiedades incompatibles, detener el despliegue y acordar una migración específica; no modificarla automáticamente.
3. Desplegar backend, verificar las rutas y luego desplegar frontend. No introducir teléfonos hasta completar ambos despliegues y gestionar clientes antiguos.
4. Para revertir, desplegar la versión anterior del backend y coordinar la compatibilidad con el frontend; conservar la columna y sus datos. No hacer `DROP COLUMN` como parte de la reversión rutinaria.