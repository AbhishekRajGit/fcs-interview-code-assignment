package com.fulfilment.application.monolith.fulfilment.application;

import com.fulfilment.application.monolith.fulfilment.domain.model.*;
import com.fulfilment.application.monolith.fulfilment.domain.port.FulfilmentAssignmentStore;
import com.fulfilment.application.monolith.fulfilment.domain.validator.FulfilmentAssignmentValidator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

import java.util.List;

/** Application use case coordinating lookups, domain validation and persistence. */
@ApplicationScoped
public class FulfilmentAssignmentService {
    private final FulfilmentAssignmentStore assignmentStore;
    private final FulfilmentAssignmentValidator validator;

    public FulfilmentAssignmentService(
            FulfilmentAssignmentStore assignmentStore,
            FulfilmentAssignmentValidator validator) {
        this.assignmentStore = assignmentStore;
        this.validator = validator;
    }

    @Transactional
    public FulfilmentAssignment assign(
            Long productId, Long storeId, String businessUnitCode) {
        validator.validateRequest(productId, storeId, businessUnitCode);

        ProductReference product = assignmentStore.findProduct(productId);
        if (product == null) {
            throw new WebApplicationException("Product not found: " + productId, 404);
        }

        StoreReference store = assignmentStore.findStore(storeId);
        if (store == null) {
            throw new WebApplicationException("Store not found: " + storeId, 404);
        }

        WarehouseReference warehouse = assignmentStore.findActiveWarehouse(businessUnitCode);
        if (warehouse == null) {
            throw new WebApplicationException(
                    "Active warehouse not found: " + businessUnitCode, 404);
        }

        validator.validateNotDuplicate(
                assignmentStore.assignmentExists(productId, storeId, warehouse.id()));
        validator.validateProductWarehouseLimit(
                assignmentStore.countDistinctWarehousesForProductAndStore(productId, storeId));
        validator.validateStoreWarehouseLimit(
                assignmentStore.countDistinctWarehousesForStore(storeId));
        validator.validateWarehouseProductLimit(
                assignmentStore.countDistinctProductsForWarehouse(warehouse.id()));

        return assignmentStore.save(new FulfilmentAssignment(null, product, store, warehouse));
    }

    @Transactional    public List<FulfilmentAssignment> listForStore(Long storeId) {
        return assignmentStore.findByStore(storeId);
    }
}
