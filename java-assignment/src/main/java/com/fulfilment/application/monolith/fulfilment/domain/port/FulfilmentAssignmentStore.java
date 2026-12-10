package com.fulfilment.application.monolith.fulfilment.domain.port;

import com.fulfilment.application.monolith.fulfilment.domain.model.FulfilmentAssignment;
import com.fulfilment.application.monolith.fulfilment.domain.model.ProductReference;
import com.fulfilment.application.monolith.fulfilment.domain.model.StoreReference;
import com.fulfilment.application.monolith.fulfilment.domain.model.WarehouseReference;

import java.util.List;

/** Outbound port for fulfilment persistence and aggregate lookups. */
public interface FulfilmentAssignmentStore {
    ProductReference findProduct(Long productId);
    StoreReference findStore(Long storeId);
    WarehouseReference findActiveWarehouse(String businessUnitCode);
    boolean assignmentExists(Long productId, Long storeId, Long warehouseId);
    long countDistinctWarehousesForProductAndStore(Long productId, Long storeId);
    long countDistinctWarehousesForStore(Long storeId);
    long countDistinctProductsForWarehouse(Long warehouseId);
    FulfilmentAssignment save(FulfilmentAssignment assignment);
    List<FulfilmentAssignment> findByStore(Long storeId);
}
