package com.andres.course.claude.quarkus.quarkusapi.app.services;

import com.andres.course.claude.quarkus.quarkusapi.app.entities.Customer;
import com.andres.course.claude.quarkus.quarkusapi.app.mappers.CustomerMapper;
import com.andres.course.claude.quarkus.quarkusapi.app.models.dto.CustomerDto;
import com.andres.course.claude.quarkus.quarkusapi.app.models.dto.CustomerFilter;
import com.andres.course.claude.quarkus.quarkusapi.app.models.dto.PageDto;
import com.andres.course.claude.quarkus.quarkusapi.app.repositories.CustomerRepository;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Usa PostgreSQL real levantado por Dev Services; cada test hace rollback al terminar
@QuarkusTest
@TestTransaction
class CustomerServiceTest {

    @Inject
    CustomerService service;

    @Inject
    CustomerRepository repository;

    @Inject
    CustomerMapper mapper;

    @Test
    void createPersistsCustomerAndFillsCreatedAt() {
        CustomerDto created = service.create(newCustomer("Ana", "Pérez", "ana@ejemplo.com"));

        assertNotNull(created.id());
        assertEquals("Ana", created.name());
        assertEquals("Pérez", created.lastName());
        assertEquals("ana@ejemplo.com", created.email());

        Customer entity = repository.findById(created.id());
        assertNotNull(entity.getCreatedAt());
        assertNull(entity.getUpdatedAt());
    }

    @Test
    void phoneIsNullableRepeatableAndMapped() {
        Customer first = new Customer();
        first.setName("Ana");
        first.setLastName("Pérez");
        first.setEmail("ana.phone@ejemplo.com");
        first.setPhone("+573001234567");

        Customer second = new Customer();
        second.setName("Luis");
        second.setLastName("Soto");
        second.setEmail("luis.phone@ejemplo.com");
        second.setPhone("+573001234567");

        repository.persist(first, second);
        repository.flush();

        assertEquals("+573001234567", repository.findById(first.getId()).getPhone());
        assertEquals("+573001234567", repository.findById(second.getId()).getPhone());

        Customer withoutPhone = new Customer();
        withoutPhone.setName("Marta");
        withoutPhone.setLastName("Gómez");
        withoutPhone.setEmail("marta.phone@ejemplo.com");
        repository.persistAndFlush(withoutPhone);

        assertNull(repository.findById(withoutPhone.getId()).getPhone());
        assertEquals("+573001234567", mapper.toDto(first).phone());
        assertNull(mapper.toDto(withoutPhone).phone());

        Customer mapped = mapper.toEntity(new CustomerDto(null, "Eva", "Díaz", "eva.phone@ejemplo.com", "3001234567"));
        assertEquals("3001234567", mapped.getPhone());
    }

    @Test
    void updateReplacesAddsAndClearsPhone() {
        CustomerDto created = service.create(new CustomerDto(null, "Ana", "Pérez", "ana.phone-update@ejemplo.com", null));

        CustomerDto withPhone = service.update(created.id(),
                new CustomerDto(null, "Ana", "Pérez", "ana.phone-update@ejemplo.com", "3001234567"));
        assertEquals("3001234567", repository.findById(created.id()).getPhone());
        assertEquals("3001234567", withPhone.phone());

        CustomerDto changed = service.update(created.id(),
                new CustomerDto(null, "Ana", "Pérez", "ana.phone-update@ejemplo.com", "+573001234567"));
        assertEquals("+573001234567", repository.findById(created.id()).getPhone());
        assertEquals("+573001234567", changed.phone());

        CustomerDto cleared = service.update(created.id(),
                new CustomerDto(null, "Ana", "Pérez", "ana.phone-update@ejemplo.com", ""));
        assertNull(repository.findById(created.id()).getPhone());
        assertNull(cleared.phone());
    }

    @Test
    void createWithDuplicateEmailReturnsConflict() {
        service.create(newCustomer("Ana", "Pérez", "ana@ejemplo.com"));

        ClientErrorException ex = assertThrows(ClientErrorException.class,
                () -> service.create(newCustomer("Otra", "Persona", "ana@ejemplo.com")));
        assertEquals(409, ex.getResponse().getStatus());
    }

    @Test
    void searchReturnsPageWithTotals() {
        service.create(newCustomer("Ana", "Pérez", "ana@ejemplo.com"));
        service.create(newCustomer("Luis", "Soto", "luis@ejemplo.com"));
        service.create(newCustomer("Marta", "Gómez", "marta@ejemplo.com"));

        PageDto<CustomerDto> page = service.search(
                new CustomerFilter(0, 2, "name", "asc", null, null, null, null, null));

        assertEquals(List.of("Ana", "Luis"), page.content().stream().map(CustomerDto::name).toList());
        assertEquals(3, page.totalElements());
        assertEquals(2, page.totalPages());
        assertNotNull(page.content().getFirst().createdAt());
    }

    @Test
    void searchFiltersByNameIgnoringCase() {
        service.create(newCustomer("Ana", "Pérez", "ana@ejemplo.com"));
        service.create(newCustomer("Luis", "Soto", "luis@ejemplo.com"));

        PageDto<CustomerDto> page = service.search(
                new CustomerFilter(0, 10, "createdAt", "desc", "LU", null, null, null, null));

        assertEquals(List.of("Luis"), page.content().stream().map(CustomerDto::name).toList());
    }

    @Test
    void findByIdReturnsCustomer() {
        CustomerDto created = service.create(newCustomer("Ana", "Pérez", "ana@ejemplo.com"));

        assertEquals(created, service.findById(created.id()));
    }

    @Test
    void findByIdNotFoundThrows404() {
        assertThrows(NotFoundException.class, () -> service.findById(999_999L));
    }

    @Test
    void findByEmailReturnsCustomer() {
        CustomerDto created = service.create(newCustomer("Ana", "Pérez", "ana@ejemplo.com"));

        assertEquals(created, service.findByEmail("ana@ejemplo.com"));
        assertThrows(NotFoundException.class, () -> service.findByEmail("nadie@ejemplo.com"));
    }

    @Test
    void searchByNameMatchesNameAndLastNameIgnoringCase() {
        service.create(newCustomer("Ana", "Pérez", "ana@ejemplo.com"));
        service.create(newCustomer("Luis", "Anabalón", "luis@ejemplo.com"));
        service.create(newCustomer("Pedro", "Soto", "pedro@ejemplo.com"));

        List<CustomerDto> result = service.searchByName("ANA");

        assertEquals(2, result.size());
        assertTrue(result.stream().noneMatch(c -> c.name().equals("Pedro")));
    }

    @Test
    void updateChangesFieldsAndFillsUpdatedAt() {
        CustomerDto created = service.create(newCustomer("Ana", "Pérez", "ana@ejemplo.com"));

        CustomerDto updated = service.update(created.id(), newCustomer("Ana María", "Pérez", "ana.maria@ejemplo.com"));
        // Fuerza el UPDATE para que se dispare @PreUpdate dentro de la transacción del test
        repository.flush();

        assertEquals(created.id(), updated.id());
        assertEquals("Ana María", updated.name());
        assertEquals("ana.maria@ejemplo.com", updated.email());
        assertNotNull(repository.findById(created.id()).getUpdatedAt());
    }

    @Test
    void updateKeepingOwnEmailIsAllowed() {
        CustomerDto created = service.create(newCustomer("Ana", "Pérez", "ana@ejemplo.com"));

        CustomerDto updated = service.update(created.id(), newCustomer("Ana", "Rojas", "ana@ejemplo.com"));

        assertEquals("Rojas", updated.lastName());
    }

    @Test
    void updateWithEmailOfAnotherCustomerReturnsConflict() {
        service.create(newCustomer("Ana", "Pérez", "ana@ejemplo.com"));
        CustomerDto luis = service.create(newCustomer("Luis", "Soto", "luis@ejemplo.com"));

        ClientErrorException ex = assertThrows(ClientErrorException.class,
                () -> service.update(luis.id(), newCustomer("Luis", "Soto", "ana@ejemplo.com")));
        assertEquals(409, ex.getResponse().getStatus());
    }

    @Test
    void updateNotFoundThrows404() {
        assertThrows(NotFoundException.class,
                () -> service.update(999_999L, newCustomer("Ana", "Pérez", "ana@ejemplo.com")));
    }

    @Test
    void deleteRemovesCustomer() {
        CustomerDto created = service.create(newCustomer("Ana", "Pérez", "ana@ejemplo.com"));

        service.delete(created.id());

        assertFalse(repository.findByIdOptional(created.id()).isPresent());
    }

    @Test
    void deleteNotFoundThrows404() {
        assertThrows(NotFoundException.class, () -> service.delete(999_999L));
    }

    private static CustomerDto newCustomer(String name, String lastName, String email) {
        return new CustomerDto(null, name, lastName, email);
    }
}
