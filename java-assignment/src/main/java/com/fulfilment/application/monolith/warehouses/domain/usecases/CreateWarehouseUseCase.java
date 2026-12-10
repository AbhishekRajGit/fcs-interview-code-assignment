package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.domain.validator.WarehouseValidator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDateTime;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {
  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;
  private final WarehouseValidator validator;

  @Inject
  public CreateWarehouseUseCase(
          WarehouseStore warehouseStore,
          LocationResolver locationResolver,
          WarehouseValidator validator) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
    this.validator = validator;
  }

  /** Convenience constructor retained for focused unit tests. */
  public CreateWarehouseUseCase(WarehouseStore store, LocationResolver resolver) {
    this(store, resolver, new WarehouseValidator());
  }

  @Override
  public void create(Warehouse warehouse) {
    validator.validateForCreate(warehouse, warehouseStore, locationResolver);
    if (warehouse.createdAt == null) warehouse.createdAt = LocalDateTime.now();
    warehouse.archivedAt = null;
    warehouseStore.create(warehouse);
  }
}
