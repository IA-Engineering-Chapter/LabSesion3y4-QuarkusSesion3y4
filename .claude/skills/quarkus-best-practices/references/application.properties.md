# Plantilla de `src/main/resources/application.properties`

Reemplaza `{artifactId}` por el artifactId real.

```properties
# ---------------------------------------------------------------
# Aplicación
# ---------------------------------------------------------------
quarkus.application.name={artifactId}
quarkus.http.port=8080

# ---------------------------------------------------------------
# Dev Mode: Live Coding, Hot Reload y Dev UI
# (activos con ./mvnw quarkus:dev; Dev UI en /q/dev-ui)
# ---------------------------------------------------------------
quarkus.live-reload.instrumentation=true
quarkus.dev-ui.cors.enabled=true

# ---------------------------------------------------------------
# Datasource PostgreSQL
# En %dev y %test Quarkus usa Dev Services (contenedor PostgreSQL
# automático) si no se define jdbc.url. En prod se usan variables de entorno.
# ---------------------------------------------------------------
quarkus.datasource.db-kind=postgresql
%prod.quarkus.datasource.username=${DB_USERNAME:postgres}
%prod.quarkus.datasource.password=${DB_PASSWORD:postgres}
%prod.quarkus.datasource.jdbc.url=${DB_URL:jdbc:postgresql://localhost:5432/{artifactId}}

# ---------------------------------------------------------------
# Hibernate ORM
# ---------------------------------------------------------------
%dev.quarkus.hibernate-orm.schema-management.strategy=drop-and-create
%test.quarkus.hibernate-orm.schema-management.strategy=drop-and-create
%prod.quarkus.hibernate-orm.schema-management.strategy=validate
%dev.quarkus.hibernate-orm.log.sql=true

# ---------------------------------------------------------------
# OpenAPI / Swagger UI
# ---------------------------------------------------------------
quarkus.smallrye-openapi.info-title={artifactId} API
quarkus.smallrye-openapi.info-version=1.0.0
quarkus.swagger-ui.always-include=true
quarkus.swagger-ui.path=/q/swagger-ui
```

Notas:
- Sin Docker o Podman, Dev Services no arranca. Define entonces
  `%dev.quarkus.datasource.jdbc.url`, `%dev.quarkus.datasource.username` y `%dev.quarkus.datasource.password` apuntando a un PostgreSQL local.
- Para datos de prueba en dev puedes agregar `src/main/resources/import.sql` (Hibernate lo carga con `drop-and-create`).
