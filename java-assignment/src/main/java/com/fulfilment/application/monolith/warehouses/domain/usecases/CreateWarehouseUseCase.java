package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;

  private final LocationResolver locationResolver;



  public CreateWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void create(Warehouse warehouse) {
    validateRequiredFields(warehouse);
    if (warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode) != null) {
      throw new IllegalArgumentException("Business unit code already exists: " + warehouse.businessUnitCode);
    }
    Location location = locationResolver.resolveByIdentifier(warehouse.location);
    if (location == null) throw new IllegalArgumentException("Unknown location: " + warehouse.location);
    warehouse.location = location.identification;
    if (warehouseStore.countActiveByLocation(warehouse.location) >= location.maxNumberOfWarehouses) {
      throw new IllegalArgumentException("Maximum number of warehouses reached for location " + warehouse.location);
    }
    if (warehouse.capacity > location.maxCapacity) {
      throw new IllegalArgumentException("Warehouse capacity exceeds location maximum capacity");
    }
    if (warehouseStore.sumActiveCapacityByLocation(warehouse.location) + warehouse.capacity > location.maxCapacity) {
      throw new IllegalArgumentException("Total warehouse capacity exceeds location maximum capacity");
    }
    if (warehouse.stock > warehouse.capacity) {
      throw new IllegalArgumentException("Warehouse stock cannot exceed its capacity");
    }
    if (warehouse.createdAt == null) warehouse.createdAt = LocalDateTime.now();
    warehouse.archivedAt = null;
    warehouseStore.create(warehouse);
  }

  private void validateRequiredFields(Warehouse warehouse) {
    if (warehouse == null || warehouse.businessUnitCode == null || warehouse.businessUnitCode.isBlank()
            || warehouse.location == null || warehouse.location.isBlank() || warehouse.capacity == null
            || warehouse.stock == null) {
      throw new IllegalArgumentException("Business unit code, location, capacity and stock are required");
    }
    if (warehouse.capacity <= 0 || warehouse.stock < 0) {
      throw new IllegalArgumentException("Capacity must be positive and stock cannot be negative");
    }
  }
}
