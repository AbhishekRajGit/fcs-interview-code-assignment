package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.location.LocationGateway;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CreateWarehouseUseCaseTest {
    private FakeWarehouseStore store;
    private CreateWarehouseUseCase useCase;
    @BeforeEach
    void setUp() { store = new FakeWarehouseStore(); useCase = new CreateWarehouseUseCase(store, new LocationGateway()); }
    private Warehouse warehouse(String code, String location, int capacity, int stock) {
        Warehouse w = new Warehouse(); w.businessUnitCode=code; w.location=location; w.capacity=capacity; w.stock=stock; return w;
    }
    @Test
    void createsValidWarehouse() {
        Warehouse w=warehouse("NEW-1", "ZWOLLE-001", 40, 20);
        useCase.create(w);
        assertSame(w, store.findByBusinessUnitCode("NEW-1"));
        assertNotNull(w.createdAt);
        assertNull(w.archivedAt);
    }
    @Test void rejectsDuplicateBusinessUnitCode() {
        store.create(warehouse("DUP", "ZWOLLE-001", 10, 2));
        assertThrows(IllegalArgumentException.class, () -> useCase.create(warehouse("DUP", "ZWOLLE-001", 10, 2)));
    }
    @Test void rejectsUnknownLocation() {
        assertThrows(IllegalArgumentException.class, () -> useCase.create(warehouse("X", "UNKNOWN", 10, 2)));
    }
    @Test void rejectsExceedingWarehouseCount() {
        store.create(warehouse("EXIST", "ZWOLLE-001", 10, 2));
        assertThrows(IllegalArgumentException.class, () -> useCase.create(warehouse("NEW", "ZWOLLE-001", 10, 2)));
    }
    @Test void rejectsAggregateLocationCapacity() {
        store.create(warehouse("FIRST", "AMSTERDAM-002", 50, 10));
        assertThrows(IllegalArgumentException.class,
                () -> useCase.create(warehouse("SECOND", "AMSTERDAM-002", 30, 10)));
    }
    @Test void rejectsCapacityOrStockViolations() {
        assertThrows(IllegalArgumentException.class, () -> useCase.create(warehouse("BIG", "ZWOLLE-001", 41, 2)));
        assertThrows(IllegalArgumentException.class, () -> useCase.create(warehouse("STOCK", "ZWOLLE-001", 20, 21)));
    }
}
