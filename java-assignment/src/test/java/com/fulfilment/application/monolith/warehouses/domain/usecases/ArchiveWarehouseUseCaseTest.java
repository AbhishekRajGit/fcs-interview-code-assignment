package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ArchiveWarehouseUseCaseTest {
    @Test
    void archivesWarehouseAndRemovesItFromActiveLookup() {
        FakeWarehouseStore store = new FakeWarehouseStore();
        Warehouse warehouse = new Warehouse(); warehouse.businessUnitCode="BU-1"; warehouse.location="ZWOLLE-001"; warehouse.capacity=20; warehouse.stock=5;
        store.create(warehouse);
        new ArchiveWarehouseUseCase(store).archive(warehouse);
        assertNotNull(warehouse.archivedAt);
        assertNull(store.findByBusinessUnitCode("BU-1"));
    }
    @Test void rejectsNullAndAlreadyArchivedWarehouse() {
        ArchiveWarehouseUseCase useCase = new ArchiveWarehouseUseCase(new FakeWarehouseStore());
        assertThrows(IllegalArgumentException.class, () -> useCase.archive(null));
        Warehouse w = new Warehouse(); w.archivedAt=java.time.LocalDateTime.now();
        assertThrows(IllegalArgumentException.class, () -> useCase.archive(w));
    }

}
