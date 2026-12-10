package com.fulfilment.application.monolith.fulfilment.domain.validator;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;

/** Contains fulfilment request and business-limit validation, independent of persistence. */
@ApplicationScoped
public class FulfilmentAssignmentValidator {
    public static final long MAX_WAREHOUSES_PER_PRODUCT_PER_STORE = 2;
    public static final long MAX_WAREHOUSES_PER_STORE = 3;
    public static final long MAX_PRODUCT_TYPES_PER_WAREHOUSE = 5;

    public void validateRequest(Long productId, Long storeId, String businessUnitCode) {
        if (productId == null || storeId == null
                || businessUnitCode == null || businessUnitCode.isBlank()) {
            throw new WebApplicationException(
                    "productId, storeId and businessUnitCode are required", 400);
        }
    }

    public void validateNotDuplicate(boolean duplicate) {
        if (duplicate) {
            throw new WebApplicationException(
                    "This product/store/warehouse assignment already exists", 409);
        }
    }

    public void validateProductWarehouseLimit(long currentCount) {
        if (currentCount >= MAX_WAREHOUSES_PER_PRODUCT_PER_STORE) {
            throw new WebApplicationException(
                    "A product can use at most 2 warehouses per store", 400);
        }
    }

    public void validateStoreWarehouseLimit(long currentCount) {
        if (currentCount >= MAX_WAREHOUSES_PER_STORE) {
            throw new WebApplicationException("A store can use at most 3 warehouses", 400);
        }
    }

    public void validateWarehouseProductLimit(long currentCount) {
        if (currentCount >= MAX_PRODUCT_TYPES_PER_WAREHOUSE) {
            throw new WebApplicationException(
                    "A warehouse can store at most 5 product types", 400);
        }
    }
}
