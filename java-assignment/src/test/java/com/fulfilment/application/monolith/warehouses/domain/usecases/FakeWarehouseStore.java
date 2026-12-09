package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;

import java.util.ArrayList;
import java.util.List;

final public class FakeWarehouseStore implements WarehouseStore {
    final List<Warehouse> warehouses = new ArrayList<>();
    @Override public List<Warehouse> getAll() { return warehouses.stream().filter(w -> w.archivedAt == null).toList(); }
    @Override public void create(Warehouse warehouse) { warehouses.add(warehouse); }
    @Override public void update(Warehouse warehouse) { }
    @Override public void remove(Warehouse warehouse) { warehouses.remove(warehouse); }
    @Override public Warehouse findByBusinessUnitCode(String code) {
        return warehouses.stream().filter(w -> code.equals(w.businessUnitCode) && w.archivedAt == null).findFirst().orElse(null);
    }
    @Override public long countActiveByLocation(String location) {
        return warehouses.stream().filter(w -> w.archivedAt == null && location.equals(w.location)).count();
    }
    @Override public long sumActiveCapacityByLocation(String location) {
        return warehouses.stream().filter(w -> w.archivedAt == null && location.equals(w.location)).mapToLong(w -> w.capacity).sum();
    }
}
