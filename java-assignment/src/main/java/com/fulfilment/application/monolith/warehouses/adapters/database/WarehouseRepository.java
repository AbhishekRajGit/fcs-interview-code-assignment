package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Override
  public List<Warehouse> getAll() {
    return list("archivedAt is null")
            .stream()
            .map(DbWarehouse::toWarehouse)
            .toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    DbWarehouse entity = new DbWarehouse();

    entity.businessUnitCode = warehouse.businessUnitCode;
    entity.location = warehouse.location;
    entity.capacity = warehouse.capacity;
    entity.stock = warehouse.stock;
    entity.createdAt = LocalDateTime.now();
    entity.archivedAt = null;

    persist(entity);
  }

  @Override
  public void update(Warehouse warehouse) {
    DbWarehouse entity = find(
            "businessUnitCode = ?1 and archivedAt is null",
            warehouse.businessUnitCode
    ).firstResult();

    if (entity == null) {
      throw new IllegalArgumentException(
              "Active warehouse not found: " + warehouse.businessUnitCode
      );
    }

    entity.location = warehouse.location;
    entity.capacity = warehouse.capacity;
    entity.stock = warehouse.stock;
    entity.archivedAt = warehouse.archivedAt;
  }

  @Override
  public void remove(Warehouse warehouse) {
    DbWarehouse entity = find(
            "businessUnitCode = ?1 and archivedAt is null",
            warehouse.businessUnitCode
    ).firstResult();

    if (entity == null) {
      throw new IllegalArgumentException(
              "Active warehouse not found: " + warehouse.businessUnitCode
      );
    }

    entity.archivedAt = LocalDateTime.now();
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse entity = find(
            "businessUnitCode = ?1 and archivedAt is null",
            buCode
    ).firstResult();

    return entity == null ? null : entity.toWarehouse();
  }

  public Warehouse findByDatabaseId(String id) {
    if (id == null || id.isBlank()) return null;
    try {
      DbWarehouse entity = findById(Long.valueOf(id));
      return entity == null || entity.archivedAt != null ? null : entity.toWarehouse();
    } catch (NumberFormatException exception) {
      return null;
    }
  }

  public long countActiveByLocation(String location) {
    return count("location = ?1 and archivedAt is null", location);
  }

  public long sumActiveCapacityByLocation(String location) {
    Long total = getEntityManager().createQuery(
                    "select sum(w.capacity) from DbWarehouse w where w.location = :location and w.archivedAt is null", Long.class)
            .setParameter("location", location).getSingleResult();
    return total == null ? 0L : total;
  }

  private void copyToEntity(Warehouse source, DbWarehouse target) {
    target.businessUnitCode = source.businessUnitCode;
    target.location = source.location;
    target.capacity = source.capacity;
    target.stock = source.stock;
    if (source.createdAt != null) target.createdAt = source.createdAt;
    target.archivedAt = source.archivedAt;
  }
}
