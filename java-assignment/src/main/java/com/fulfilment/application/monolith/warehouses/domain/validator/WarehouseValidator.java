package com.fulfilment.application.monolith.warehouses.domain.validator;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

/** Centralized warehouse input and business-rule validation. */
@ApplicationScoped
public class WarehouseValidator {

    public void validateForCreate(
            Warehouse warehouse, WarehouseStore store, LocationResolver locationResolver) {
        validateRequiredCreateFields(warehouse);
        if (store.findByBusinessUnitCode(warehouse.businessUnitCode) != null) {
            throw new IllegalArgumentException(
                    "Business unit code already exists: " + warehouse.businessUnitCode);
        }

        Location location = locationResolver.resolveByIdentifier(warehouse.location);
        if (location == null) {
            throw new IllegalArgumentException("Unknown location: " + warehouse.location);
        }
        warehouse.location = location.identification;

        if (store.countActiveByLocation(warehouse.location) >= location.maxNumberOfWarehouses) {
            throw new IllegalArgumentException(
                    "Maximum number of warehouses reached for location " + warehouse.location);
        }
        if (warehouse.capacity > location.maxCapacity) {
            throw new IllegalArgumentException(
                    "Warehouse capacity exceeds location maximum capacity");
        }
        if (store.sumActiveCapacityByLocation(warehouse.location) + warehouse.capacity
                > location.maxCapacity) {
            throw new IllegalArgumentException(
                    "Total warehouse capacity exceeds location maximum capacity");
        }
        if (warehouse.stock > warehouse.capacity) {
            throw new IllegalArgumentException("Warehouse stock cannot exceed its capacity");
        }
    }

    public void validateForReplacement(
            Warehouse replacement,
            Warehouse current,
            WarehouseStore store,
            LocationResolver locationResolver) {
        if (replacement == null || replacement.businessUnitCode == null
                || replacement.businessUnitCode.isBlank()) {
            throw new IllegalArgumentException("Business unit code is required");
        }
        if (replacement.location == null || replacement.location.isBlank()
                || replacement.capacity == null || replacement.stock == null) {
            throw new IllegalArgumentException("Location, capacity and stock are required");
        }

        Location location = locationResolver.resolveByIdentifier(replacement.location);
        if (location == null) {
            throw new IllegalArgumentException("Unknown location: " + replacement.location);
        }
        replacement.location = location.identification;

        if (!current.location.equals(replacement.location)) {
            throw new IllegalArgumentException(
                    "A replacement warehouse must remain in the same location");
        }
        if (replacement.capacity <= 0 || replacement.stock < 0
                || replacement.stock > replacement.capacity) {
            throw new IllegalArgumentException("Invalid warehouse capacity or stock");
        }
        if (replacement.capacity > location.maxCapacity) {
            throw new IllegalArgumentException(
                    "Warehouse capacity exceeds location maximum capacity");
        }
        if (replacement.capacity < current.stock) {
            throw new IllegalArgumentException(
                    "Replacement capacity cannot accommodate existing stock");
        }
        if (!replacement.stock.equals(current.stock)) {
            throw new IllegalArgumentException(
                    "Replacement stock must match the previous warehouse stock");
        }

        long activeCount = store.countActiveByLocation(replacement.location) - 1;
        long activeCapacity = store.sumActiveCapacityByLocation(replacement.location)
                - current.capacity;
        if (activeCount >= location.maxNumberOfWarehouses) {
            throw new IllegalArgumentException(
                    "Maximum number of warehouses reached for location " + replacement.location);
        }
        if (activeCapacity + replacement.capacity > location.maxCapacity) {
            throw new IllegalArgumentException(
                    "Total warehouse capacity exceeds location maximum capacity");
        }
    }

    private void validateRequiredCreateFields(Warehouse warehouse) {
        if (warehouse == null || warehouse.businessUnitCode == null
                || warehouse.businessUnitCode.isBlank()
                || warehouse.location == null || warehouse.location.isBlank()
                || warehouse.capacity == null || warehouse.stock == null) {
            throw new IllegalArgumentException(
                    "Business unit code, location, capacity and stock are required");
        }
        if (warehouse.capacity <= 0 || warehouse.stock < 0) {
            throw new IllegalArgumentException(
                    "Capacity must be positive and stock cannot be negative");
        }
    }
}
