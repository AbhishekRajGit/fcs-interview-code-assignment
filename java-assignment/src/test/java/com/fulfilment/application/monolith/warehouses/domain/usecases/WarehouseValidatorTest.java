package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.location.LocationGateway;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.validator.WarehouseValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class WarehouseValidatorTest {
    private final WarehouseValidator validator = new WarehouseValidator();
    private final FakeWarehouseStore store = new FakeWarehouseStore();
    private final LocationGateway locations = new LocationGateway();

    @Test
    void rejectsMissingWarehouseFields() {
        assertThrows(IllegalArgumentException.class,
                () -> validator.validateForCreate(null, store, locations));

        Warehouse missingLocation = warehouse("BU-1", null, 10, 2);
        assertThrows(IllegalArgumentException.class,
                () -> validator.validateForCreate(missingLocation, store, locations));
    }

    @Test
    void rejectsNegativeStockAndNonPositiveCapacity() {
        assertThrows(IllegalArgumentException.class,
                () -> validator.validateForCreate(
                        warehouse("BU-1", "ZWOLLE-001", 0, 0), store, locations));
        assertThrows(IllegalArgumentException.class,
                () -> validator.validateForCreate(
                        warehouse("BU-2", "ZWOLLE-001", 10, -1), store, locations));
    }

    private Warehouse warehouse(String code, String location, int capacity, int stock) {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = code;
        warehouse.location = location;
        warehouse.capacity = capacity;
        warehouse.stock = stock;
        return warehouse;
    }
}
