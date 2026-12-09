package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.location.LocationGateway;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ReplaceWarehouseUseCaseTest {

    @Test
    void archivesOldWarehouseAndCreatesReplacementWithSameCodeAndStock() {
        FakeWarehouseStore store = new FakeWarehouseStore();
        Warehouse old = warehouse("BU-1", "ZWOLLE-001", 30, 15); store.create(old);
        Warehouse replacement = warehouse("BU-1", "ZWOLLE-001", 40, 15);
        new ReplaceWarehouseUseCase(store, new LocationGateway()).replace(replacement);
        assertNotNull(old.archivedAt);
        assertSame(replacement, store.findByBusinessUnitCode("BU-1"));
        assertEquals(2, store.warehouses.size());
    }
    @Test void rejectsReplacementWithInsufficientCapacityOrDifferentStock() {
        FakeWarehouseStore store = new FakeWarehouseStore(); store.create(warehouse("BU-1", "ZWOLLE-001", 30, 15));
        ReplaceWarehouseUseCase useCase = new ReplaceWarehouseUseCase(store, new LocationGateway());
        assertThrows(IllegalArgumentException.class, () -> useCase.replace(warehouse("BU-1", "ZWOLLE-001", 10, 15)));
        assertThrows(IllegalArgumentException.class, () -> useCase.replace(warehouse("BU-1", "ZWOLLE-001", 30, 14)));
    }
    @Test void rejectsUnknownWarehouse() {
        assertThrows(IllegalArgumentException.class, () -> new ReplaceWarehouseUseCase(new FakeWarehouseStore(), new LocationGateway()).replace(warehouse("NO", "ZWOLLE-001", 20, 1)));
    }
    private Warehouse warehouse(String code, String location, int capacity, int stock) {
        Warehouse w = new Warehouse(); w.businessUnitCode=code; w.location=location; w.capacity=capacity; w.stock=stock; return w;
    }
}
