---
name: quarkus-best-practices
description: Genera un proyecto Quarkus (Java 25, Quarkus 3.40 LTS o superior, Maven, packaging jar, application.properties) desde code.quarkus.io con arquitectura en capas controllers / services / repositories / models (entities, DTO records y Mapper), persistencia Hibernate ORM Panache + PostgreSQL. Úsala siempre que el usuario pida crear una API básica, un microservicio o un proyecto con Quarkus, y también cuando pida crear, agregar o modificar un entity, repository, service, controller, DTO o mapper en un proyecto Quarkus, aunque no mencione la palabra "skill".
---

# Quarkus Best Practices

Skill para generar y hacer crecer proyectos Quarkus con una arquitectura repository / service / controller consistente.

Dos modos de uso:

- **A. Proyecto nuevo**: el workspace no tiene `pom.xml` → generar con code.quarkus.io y crear la estructura base.
- **B. Proyecto existente**: ya hay `pom.xml` con Quarkus → crear o modificar entity, repository, service, controller, DTO y mapper siguiendo las mismas reglas.

## Parámetros fijos

| Parámetro | Valor |
|---|---|
| Herramienta de generación | https://code.quarkus.io (API oficial) |
| Java | 25 |
| Quarkus | stream LTS `io.quarkus.platform:3.40` (3.40.x) o uno superior (LTS preferido) |
| Build tool | Maven + Maven Wrapper (`./mvnw`, `./mvnw.cmd`, `.mvn/`) |
| Packaging | `jar` |
| Configuración | `src/main/resources/application.properties` (nunca `application.yaml`) |
| groupId | `com.andres.course.claude.quarkus` |
| artifactId | nombre del directorio workspace del proyecto, en minúsculas (code.quarkus.io exige `^[a-z][a-z0-9-._]*$`) |
| Package base | `com.andres.course.claude.quarkus.{artifactId}.app` |

**artifactId y package base**: el workspace `QuarkusSesion3y4` produce el artifactId `quarkussesion3y4`. Un nombre de package Java solo admite letras, dígitos y `_`, así que en el package quita también guiones y puntos: `com.andres.course.claude.quarkus.quarkussesion3y4.app`.

### Dependencias

- `quarkus-rest-jackson`: Quarkus REST con JSON (Jackson)
- `quarkus-arc`: CDI (lo incluye code.quarkus.io; **no** se pide como extensión, porque la API lo rechaza con `Invalid extension`)
- `quarkus-hibernate-validator`: Bean Validation
- `quarkus-smallrye-openapi`: OpenAPI + Swagger UI
- `quarkus-hibernate-orm-panache`: Hibernate ORM con Panache
- `quarkus-jdbc-postgresql`: driver de PostgreSQL
- `quarkus-junit` (test), que también agrega el generador

## A. Generar un proyecto nuevo

### 1. Verificar la versión de Quarkus

Consulta los streams disponibles antes de generar:

```bash
curl -s https://code.quarkus.io/api/streams
```

Elige el stream con `"lts": true` cuya versión sea `>= 3.40` (el más reciente que cumpla). Si existe un stream LTS más nuevo que 3.40, úsalo. Si no hay red, usa `io.quarkus.platform:3.40` y avisa al usuario.

### 2. Generar con el script incluido

Desde la raíz del workspace:

```bash
bash .claude/skills/quarkus-best-practices/scripts/generate-project.sh [stream]
```

El script:
1. toma `artifactId` del nombre del directorio actual, en minúsculas,
2. descarga el zip de `https://code.quarkus.io/api/download` con Java 25, Maven y las extensiones de la lista anterior (`nc=true`, sin código de ejemplo),
3. lo descomprime en un directorio temporal y copia el contenido al workspace **sin sobrescribir** archivos existentes (por ejemplo `CLAUDE.md` o `.claude/`),
4. deja `mvnw` ejecutable.

Si el script falla, haz lo mismo a mano con `curl` (los parámetros están en el script) y nunca escribas el `pom.xml` a mano como reemplazo de code.quarkus.io.

### 3. Ajustar el `pom.xml` a packaging jar

Las versiones recientes de code.quarkus.io generan `<packaging>quarkus</packaging>`. Cámbialo a jar y declara las goals del plugin para que el ciclo de vida de `jar` las ejecute:

```xml
<packaging>jar</packaging>
...
<plugin>
    <groupId>${quarkus.platform.group-id}</groupId>
    <artifactId>quarkus-maven-plugin</artifactId>
    <version>${quarkus.platform.version}</version>
    <extensions>true</extensions>
    <executions>
        <execution>
            <goals>
                <goal>build</goal>
                <goal>generate-code</goal>
                <goal>generate-code-tests</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

Verifica que `<maven.compiler.release>25</maven.compiler.release>` y que `quarkus.platform.version` sea la versión elegida.

### 4. `application.properties`

Escribe la configuración base. La plantilla completa está en `references/application.properties.md`. Puntos clave:
- datasource PostgreSQL para el perfil `prod`, con variables de entorno y valores por defecto;
- en `%dev` y `%test` se usan **Dev Services** (Quarkus levanta PostgreSQL en un contenedor si hay Docker/Podman), así que no se fija la URL en esos perfiles;
- `quarkus.hibernate-orm.schema-management.strategy=drop-and-create` en dev/test y `validate` en prod;
- Swagger UI siempre habilitado en `/q/swagger-ui`;
- Live Coding / Dev UI: vienen activos con `quarkus:dev`; deja `quarkus.live-reload.instrumentation=true` para hot reload sin reinicio cuando sea posible.

### 5. Crear la estructura de packages

```
src/main/java/com/andres/course/claude/quarkus/{artifactId}/app/
├── controllers/     # recursos REST (@Path)
├── services/        # lógica de negocio (@ApplicationScoped)
├── repositories/    # interfaces que extienden PanacheRepository
└── models/
    ├── entities/    # @Entity JPA
    ├── dtos/        # records (request = response)
    └── mappers/     # conversión explícita entity <-> dto
```

Crea solo la estructura vacía: un `package-info.java` por package, con un Javadoc de una línea sobre su responsabilidad, para que los directorios existan. **No** crees entidades, endpoints ni recursos de ejemplo (como `Product`) si el usuario no pidió un recurso concreto. Los recursos se agregan después, cuando el usuario los pida (modo B).

### 6. Verificar

```bash
./mvnw -q compile
```

Si la JDK activa no es 25, revisa si hay una instalada (`ls ~/.sdkman/candidates/java`) y úsala solo para el comando: `JAVA_HOME=~/.sdkman/candidates/java/<25.x> ./mvnw ...`. Si no hay ninguna, el compilador fallará con `release version 25 not supported`. En ese caso informa al usuario que debe instalar o activar Java 25 (por ejemplo con SDKMAN: `sdk install java 25-tem`) y no bajes la versión de Java del proyecto.

### 7. Registrar en CLAUDE.md

Asegura que el `CLAUDE.md` de la raíz tenga las secciones **Available skills** y **Skill trigger rules** con esta skill (créalo si no existe; si existe, agrega sin duplicar). Ver la plantilla al final de este archivo.

## B. Agregar o modificar componentes

Para cada recurso `X` crea o actualiza los seis archivos en este orden: entity → dto → mapper → repository (interfaz + Impl) → service → controller. Los ejemplos completos están en `references/layer-templates.md`. Léelo antes de escribir código.

### Reglas por capa

**models/entities**: clases `@Entity` JPA con `@Id @GeneratedValue`, campos privados y getters/setters. Pueden contener campos sensibles o de auditoría (`password`, `createdAt`, `updatedAt` con `@CreationTimestamp` / `@UpdateTimestamp`). Las entidades **no** salen del service.

**models/dtos**:
- usa siempre `record`, nunca `class`;
- **el mismo DTO** sirve como request y como response (`XDto`);
- **excluye** campos sensibles o de auditoría: `password`, `created_at`, `updated_at`, `create_at`, `update_at` y sus variantes camelCase (`createdAt`, `updatedAt`, `createAt`, `updateAt`);
- el `id` puede ir en el record (en request se ignora y en response se llena);
- las anotaciones de Bean Validation (`@NotBlank`, `@Size`, `@Positive`, `@Email`…) van en los componentes del record.

**models/mappers**: clase `XMapper` `@ApplicationScoped` con conversión explícita, sin librerías de mapeo:
- `XDto toDto(X entity)` (entity → dto)
- `X toEntity(XDto dto)` (dto → entity)
- `void updateEntity(X entity, XDto dto)` (para PUT; no toca id ni campos de auditoría)
- `List<XDto> toDtoList(List<X> entities)`

**repositories**: **interfaces** que extienden `PanacheRepository<X>`. Ahí se declaran las consultas derivadas como métodos `default` (por ejemplo `default Optional<X> findByName(String name) { return find("name", name).firstResultOptional(); }`). No uses Active Record (`PanacheEntity`).

Hibernate ORM Panache (comprobado en 3.40.2.1) **no** genera beans para interfaces: sin implementación el build falla con `UnsatisfiedResolutionException ... XRepository`. Por eso cada interfaz lleva **siempre** una clase vacía `@ApplicationScoped public class XRepositoryImpl implements XRepository {}` en el mismo package. Panache completa sus métodos en el build. El service sigue inyectando la interfaz `XRepository`.

**services**: `@ApplicationScoped`, inyectan repository y mapper por constructor. Contienen la lógica de negocio, orquestan repositorios, abren transacciones (`@Transactional` en métodos que escriben) y **reciben y devuelven DTOs**. Lanzan `NotFoundException` (jakarta.ws.rs) cuando no existe el recurso.

**controllers**: `@Path("/api/xs")`, `@Produces/@Consumes(APPLICATION_JSON)`, `@Tag` de OpenAPI. Solo exponen endpoints REST: validan la entrada con `@Valid`, delegan al service y devuelven DTOs (`Response` con 201 + `Location` en POST y 204 en DELETE). Nada de lógica de negocio ni de acceso a repositorios.

### Convenciones generales

- Inyección por constructor (sin `@Inject` en campos).
- Nombres: `Product`, `ProductDto`, `ProductMapper`, `ProductRepository`, `ProductService`, `ProductController`.
- Tablas en snake_case plural con `@Table(name = "products")`.
- Al modificar un entity, revisa en cadena el DTO, el mapper (las tres conversiones) y, si aplica, validaciones y consultas del repository.

## Ejecución local

Para levantar la aplicación con Maven, usa **siempre** como comando predeterminado:

```bash
./mvnw quarkus:dev
```

Esto activa Live Coding, Hot Reload y Dev UI (`http://localhost:8080/q/dev-ui`), Swagger UI (`/q/swagger-ui`) y Dev Services de PostgreSQL. Con **Podman** en lugar de Docker, Dev Services necesita el socket: `DOCKER_HOST=unix:///run/user/$(id -u)/podman/podman.sock TESTCONTAINERS_RYUK_DISABLED=true ./mvnw quarkus:dev`. Si no hay Docker ni Podman disponible, indica al usuario que configure `%dev.quarkus.datasource.jdbc.url` con un PostgreSQL local.

## Plantilla para CLAUDE.md

```markdown
## Available skills

- **quarkus-best-practices** (`.claude/skills/quarkus-best-practices/SKILL.md`): genera proyectos Quarkus (Java 25, Quarkus 3.40 LTS+, Maven, jar, application.properties) desde code.quarkus.io con arquitectura controllers / services / repositories / models, Panache + PostgreSQL, DTO records y Mapper.

## Skill trigger rules

- Usa `quarkus-best-practices` cuando el usuario pida crear una API básica o un proyecto con Quarkus.
- Usa `quarkus-best-practices` cuando el usuario pida crear, agregar o modificar un entity, repository, service, controller, DTO o mapper de Quarkus.
- Para ejecutar la app localmente con Maven, el comando predeterminado es `./mvnw quarkus:dev`.
```
