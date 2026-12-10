package com.fulfilment.application.monolith.fulfilment;

import com.fulfilment.application.monolith.fulfilment.adapter.out.persistence.FulfilmentAssignmentEntity;
import com.fulfilment.application.monolith.fulfilment.application.FulfilmentAssignmentService;
import com.fulfilment.application.monolith.fulfilment.domain.model.FulfilmentAssignment;
import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class FulfilmentAssignmentServiceTest {

    @Inject
    FulfilmentAssignmentService service;

    @Inject
    EntityManager entityManager;

    private Product createProduct() {
        Product product = new Product(
                "Product-" + UUID.randomUUID().toString().substring(0, 8)
        );
        entityManager.persist(product);
        entityManager.flush();
        return product;
    }

    private Store createStore() {
        Store store = new Store(
                "Store-" + UUID.randomUUID().toString().substring(0, 8)
        );
        entityManager.persist(store);
        entityManager.flush();
        return store;
    }

    private DbWarehouse createWarehouse() {
        DbWarehouse warehouse = new DbWarehouse();
        warehouse.businessUnitCode = "WH-" + UUID.randomUUID();
        warehouse.location = "Amsterdam";
        warehouse.capacity = 100;
        warehouse.stock = 10;
        entityManager.persist(warehouse);
        entityManager.flush();
        return warehouse;
    }

    private void createExistingAssignment(
            Product product, Store store, DbWarehouse warehouse) {

        FulfilmentAssignmentEntity assignment = new FulfilmentAssignmentEntity();
        assignment.product = product;
        assignment.store = store;
        assignment.warehouse = warehouse;

        entityManager.persist(assignment);
        entityManager.flush();
    }

    private void assertStatus(int expectedStatus, Runnable action) {
        WebApplicationException exception =
                assertThrows(WebApplicationException.class, action::run);

        assertEquals(expectedStatus,
                exception.getResponse().getStatus());
    }

    @Test
    @TestTransaction
    void createsAssignmentSuccessfully() {
        Product product = createProduct();
        Store store = createStore();
        DbWarehouse warehouse = createWarehouse();

        FulfilmentAssignment result = service.assign(
                product.id, store.id, warehouse.businessUnitCode);

        assertNotNull(result);
        assertNotNull(result);
        assertEquals(product.id, result.product().id());
        assertEquals(store.id, result.store().id());
        assertEquals(warehouse.id, result.warehouse().id());
    }

    @Test
    @TestTransaction
    void throws404WhenProductDoesNotExist() {
        Store store = createStore();
        DbWarehouse warehouse = createWarehouse();

        assertStatus(404, () ->
                service.assign(999999L, store.id,
                        warehouse.businessUnitCode));
    }

    @Test
    @TestTransaction
    void throws404WhenStoreDoesNotExist() {
        Product product = createProduct();
        DbWarehouse warehouse = createWarehouse();

        assertStatus(404, () ->
                service.assign(product.id, 999999L,
                        warehouse.businessUnitCode));
    }

    @Test
    @TestTransaction
    void throws404WhenWarehouseDoesNotExist() {
        Product product = createProduct();
        Store store = createStore();

        assertStatus(404, () ->
                service.assign(product.id, store.id, "UNKNOWN-WH"));
    }

    @Test
    @TestTransaction
    void rejectsDuplicateAssignment() {
        Product product = createProduct();
        Store store = createStore();
        DbWarehouse warehouse = createWarehouse();

        service.assign(product.id, store.id,
                warehouse.businessUnitCode);

        assertStatus(409, () ->
                service.assign(product.id, store.id,
                        warehouse.businessUnitCode));
    }

    @Test
    @TestTransaction
    void rejectsMoreThanTwoWarehousesForProductInStore() {
        Product product = createProduct();
        Store store = createStore();

        DbWarehouse first = createWarehouse();
        DbWarehouse second = createWarehouse();
        DbWarehouse third = createWarehouse();

        createExistingAssignment(product, store, first);
        createExistingAssignment(product, store, second);

        assertStatus(400, () ->
                service.assign(product.id, store.id,
                        third.businessUnitCode));
    }

    @Test
    @TestTransaction
    void rejectsMoreThanThreeWarehousesForStore() {
        Store store = createStore();

        for (int i = 0; i < 3; i++) {
            createExistingAssignment(
                    createProduct(), store, createWarehouse());
        }

        Product newProduct = createProduct();
        DbWarehouse fourth = createWarehouse();

        assertStatus(400, () ->
                service.assign(newProduct.id, store.id,
                        fourth.businessUnitCode));
    }

    @Test
    @TestTransaction
    void rejectsMoreThanFiveProductsInWarehouse() {
        Store store = createStore();
        DbWarehouse warehouse = createWarehouse();

        for (int i = 0; i < 5; i++) {
            createExistingAssignment(
                    createProduct(), store, warehouse);
        }

        Product sixthProduct = createProduct();

        assertStatus(400, () ->
                service.assign(sixthProduct.id, store.id,
                        warehouse.businessUnitCode));
    }

    @Test
    @TestTransaction
    void listsAssignmentsForStore() {
        Store store = createStore();
        Store anotherStore = createStore();

        createExistingAssignment(
                createProduct(), store, createWarehouse());

        createExistingAssignment(
                createProduct(), anotherStore, createWarehouse());

        var result = service.listForStore(store.id);

        assertEquals(1, result.size());
        assertEquals(store.id, result.get(0).store().id());
    }
    @Test
    @TestTransaction
    void allowsSecondWarehouseForSameProductInStore() {
        Product product = createProduct();
        Store store = createStore();

        DbWarehouse first = createWarehouse();
        DbWarehouse second = createWarehouse();

        createExistingAssignment(product, store, first);

        FulfilmentAssignment result = service.assign(
                product.id, store.id, second.businessUnitCode);

        assertNotNull(result);
        assertEquals(second.id, result.warehouse().id());
    }

    @Test
    @TestTransaction
    void allowsThirdWarehouseForSameStore() {
        Store store = createStore();

        createExistingAssignment(createProduct(), store, createWarehouse());
        createExistingAssignment(createProduct(), store, createWarehouse());

        Product newProduct = createProduct();
        DbWarehouse third = createWarehouse();

        FulfilmentAssignment result = service.assign(
                newProduct.id, store.id, third.businessUnitCode);

        assertNotNull(result);
        assertEquals(third.id, result.warehouse().id());
    }

    @Test
    @TestTransaction
    void allowsFifthProductInWarehouse() {
        Store store = createStore();
        DbWarehouse warehouse = createWarehouse();

        for (int i = 0; i < 4; i++) {
            createExistingAssignment(createProduct(), store, warehouse);
        }

        Product fifthProduct = createProduct();

        FulfilmentAssignment result = service.assign(
                fifthProduct.id, store.id, warehouse.businessUnitCode);

        assertNotNull(result);
        assertEquals(fifthProduct.id, result.product().id());
    }

    @Test
    @TestTransaction
    void throws404WhenWarehouseIsArchived() {
        Product product = createProduct();
        Store store = createStore();
        DbWarehouse warehouse = createWarehouse();

        warehouse.archivedAt = java.time.LocalDateTime.now();
        entityManager.flush();

        assertStatus(404, () ->
                service.assign(product.id, store.id,
                        warehouse.businessUnitCode));
    }
}
