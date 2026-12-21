# Plantillas por capa (ejemplo: `Product`)

`BASE` = `com.andres.course.claude.quarkus.{artifactId}.app`. Sustituye `Product` / `product` / `products` por el recurso real.

## models/entities/Product.java

```java
package BASE.models.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
```

## models/dtos/ProductDto.java

El mismo record sirve de request y de response. **No** incluye `createdAt`, `updatedAt`, `password` ni otros campos sensibles o de auditoría.

```java
package BASE.models.dtos;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductDto(
        Long id,
        @NotBlank @Size(max = 120) String name,
        @Size(max = 500) String description,
        @NotNull @PositiveOrZero BigDecimal price
) {}
```

## models/mappers/ProductMapper.java

```java
package BASE.models.mappers;

import BASE.models.dtos.ProductDto;
import BASE.models.entities.Product;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class ProductMapper {

    /** entity -> dto */
    public ProductDto toDto(Product entity) {
        if (entity == null) return null;
        return new ProductDto(entity.getId(), entity.getName(), entity.getDescription(), entity.getPrice());
    }

    /** dto -> entity (el id lo asigna la base de datos) */
    public Product toEntity(ProductDto dto) {
        if (dto == null) return null;
        Product entity = new Product();
        updateEntity(entity, dto);
        return entity;
    }

    /** copia los campos editables del dto a una entidad existente */
    public void updateEntity(Product entity, ProductDto dto) {
        entity.setName(dto.name());
        entity.setDescription(dto.description());
        entity.setPrice(dto.price());
    }

    public List<ProductDto> toDtoList(List<Product> entities) {
        return entities.stream().map(this::toDto).toList();
    }
}
```

## repositories/ProductRepository.java

```java
package BASE.repositories;

import BASE.models.entities.Product;
import io.quarkus.hibernate.orm.panache.PanacheRepository;

import java.util.Optional;

public interface ProductRepository extends PanacheRepository<Product> {

    default Optional<Product> findByName(String name) {
        return find("name", name).firstResultOptional();
    }
}
```

## repositories/ProductRepositoryImpl.java

Obligatoria: Panache no crea beans para interfaces.

```java
package BASE.repositories;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProductRepositoryImpl implements ProductRepository {
}
```

## services/ProductService.java

```java
package BASE.services;

import BASE.models.dtos.ProductDto;
import BASE.models.entities.Product;
import BASE.models.mappers.ProductMapper;
import BASE.repositories.ProductRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class ProductService {

    private final ProductRepository repository;
    private final ProductMapper mapper;

    public ProductService(ProductRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<ProductDto> findAll() {
        return mapper.toDtoList(repository.listAll());
    }

    public ProductDto findById(Long id) {
        return mapper.toDto(getOrThrow(id));
    }

    @Transactional
    public ProductDto create(ProductDto dto) {
        Product entity = mapper.toEntity(dto);
        repository.persist(entity);
        return mapper.toDto(entity);
    }

    @Transactional
    public ProductDto update(Long id, ProductDto dto) {
        Product entity = getOrThrow(id);
        mapper.updateEntity(entity, dto);
        return mapper.toDto(entity);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Product " + id + " not found");
        }
    }

    private Product getOrThrow(Long id) {
        return repository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }
}
```

## controllers/ProductController.java

```java
package BASE.controllers;

import BASE.models.dtos.ProductDto;
import BASE.services.ProductService;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.Context;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GET
    public List<ProductDto> list() {
        return service.findAll();
    }

    @GET
    @Path("/{id}")
    public ProductDto get(@PathParam("id") Long id) {
        return service.findById(id);
    }

    @POST
    public Response create(@Valid ProductDto dto, @Context UriInfo uriInfo) {
        ProductDto created = service.create(dto);
        return Response.created(uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.id())).build())
                .entity(created)
                .build();
    }

    @PUT
    @Path("/{id}")
    public ProductDto update(@PathParam("id") Long id, @Valid ProductDto dto) {
        return service.update(id, dto);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        service.delete(id);
        return Response.noContent().build();
    }
}
```
