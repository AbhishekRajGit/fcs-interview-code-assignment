package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.warehouse.api.WarehouseResource;
import com.warehouse.api.beans.Warehouse;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.WebApplicationException;

import java.util.List;

@RequestScoped
public class WarehouseResourceImpl implements WarehouseResource {

  @Inject WarehouseRepository warehouseRepository;
  @Inject
  CreateWarehouseOperation createWarehouseOperation;
  @Inject
  ArchiveWarehouseOperation archiveWarehouseOperation;
  @Inject
  ReplaceWarehouseOperation replaceWarehouseOperation;

  @Override
  public List<com.warehouse.api.beans.Warehouse> listAllWarehousesUnits() {
    return warehouseRepository.getAll().stream().map(this::toWarehouseResponse).toList();
  }

  @Override
  @Transactional
  public Warehouse createANewWarehouseUnit(@NotNull Warehouse data) {

    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse = toDomain(data);

    try {
      createWarehouseOperation.create(warehouse);
      return toWarehouseResponse(warehouse);

    } catch (IllegalArgumentException exception) {
      throw new WebApplicationException(exception.getMessage(), 400);
    }
  }

  @Override
  public com.warehouse.api.beans.Warehouse getAWarehouseUnitByID(String id) {
    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse = warehouseRepository.findByDatabaseId(id);
    if (warehouse == null) warehouse = warehouseRepository.findByBusinessUnitCode(id);
    if (warehouse == null) throw new WebApplicationException("Warehouse with id " + id + " does not exist", 404);
    return toWarehouseResponse(warehouse);
  }

  @Override
  @Transactional
  public void archiveAWarehouseUnitByID(String id) {
    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse = warehouseRepository.findByDatabaseId(id);
    if (warehouse == null) warehouse = warehouseRepository.findByBusinessUnitCode(id);
    if (warehouse == null) throw new WebApplicationException("Warehouse with id " + id + " does not exist", 404);
    try {
      archiveWarehouseOperation.archive(warehouse);
    } catch (IllegalArgumentException exception) {
      throw new WebApplicationException(exception.getMessage(), 400);
    }
  }

  @Override
  @Transactional
  public com.warehouse.api.beans.Warehouse replaceTheCurrentActiveWarehouse(
          String businessUnitCode, @NotNull com.warehouse.api.beans.Warehouse data) {
    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse = toDomain(data);
    warehouse.businessUnitCode = businessUnitCode;
    try {
      replaceWarehouseOperation.replace(warehouse);
      return toWarehouseResponse(warehouse);
    } catch (IllegalArgumentException exception) {
      String message = exception.getMessage();
      if (message != null && message.startsWith("Active warehouse not found")) {
        throw new WebApplicationException(message, 404);
      }
      throw new WebApplicationException(message, 400);
    }
  }

  private com.fulfilment.application.monolith.warehouses.domain.models.Warehouse toDomain(com.warehouse.api.beans.Warehouse source) {
    if (source == null) throw new WebApplicationException("Warehouse request body is required", 400);
    com.fulfilment.application.monolith.warehouses.domain.models.Warehouse target = new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();
    target.businessUnitCode = source.getBusinessUnitCode();
    target.location = source.getLocation();
    target.capacity = source.getCapacity();
    target.stock = source.getStock();
    return target;
  }

  private com.warehouse.api.beans.Warehouse toWarehouseResponse(com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse) {
    com.warehouse.api.beans.Warehouse response = new com.warehouse.api.beans.Warehouse();
    response.setBusinessUnitCode(warehouse.businessUnitCode);
    response.setLocation(warehouse.location);
    response.setCapacity(warehouse.capacity);
    response.setStock(warehouse.stock);
    return response;
  }
}
