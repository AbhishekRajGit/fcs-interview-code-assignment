package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore,LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    if (newWarehouse == null || newWarehouse.businessUnitCode == null || newWarehouse.businessUnitCode.isBlank())
      throw new IllegalArgumentException("Business unit code is required");
    Warehouse current = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (current == null) throw new IllegalArgumentException("Active warehouse not found: " + newWarehouse.businessUnitCode);
    if (newWarehouse.location == null || newWarehouse.location.isBlank() || newWarehouse.capacity == null || newWarehouse.stock == null)
      throw new IllegalArgumentException("Location, capacity and stock are required");
    Location location = locationResolver.resolveByIdentifier(newWarehouse.location);
    if (location == null) throw new IllegalArgumentException("Unknown location: " + newWarehouse.location);
    newWarehouse.location = location.identification;
    if (!current.location.equals(newWarehouse.location))
      throw new IllegalArgumentException("A replacement warehouse must remain in the same location");
    if (newWarehouse.capacity <= 0 || newWarehouse.stock < 0 || newWarehouse.stock > newWarehouse.capacity)
      throw new IllegalArgumentException("Invalid warehouse capacity or stock");
    if (newWarehouse.capacity > location.maxCapacity)
      throw new IllegalArgumentException("Warehouse capacity exceeds location maximum capacity");
    if (newWarehouse.capacity < current.stock)
      throw new IllegalArgumentException("Replacement capacity cannot accommodate existing stock");
    if (!newWarehouse.stock.equals(current.stock))
      throw new IllegalArgumentException("Replacement stock must match the previous warehouse stock");

    // Exclude the warehouse being replaced when checking location limits.
    long activeCount = warehouseStore.countActiveByLocation(newWarehouse.location);
    long activeCapacity = warehouseStore.sumActiveCapacityByLocation(newWarehouse.location);
    if (current.location.equals(newWarehouse.location)) {
      activeCount--;
      activeCapacity -= current.capacity;
    }
    if (activeCount >= location.maxNumberOfWarehouses)
      throw new IllegalArgumentException("Maximum number of warehouses reached for location " + newWarehouse.location);
    if (activeCapacity + newWarehouse.capacity > location.maxCapacity)
      throw new IllegalArgumentException("Total warehouse capacity exceeds location maximum capacity");

    current.archivedAt = LocalDateTime.now();
    warehouseStore.update(current);
    newWarehouse.createdAt = LocalDateTime.now();
    newWarehouse.archivedAt = null;
    warehouseStore.create(newWarehouse);
  }
}
