package com.fulfilment.application.monolith.fulfilment.domain.model;

/** Persistence-independent representation returned by the fulfilment use case. */
public record FulfilmentAssignment(
        Long id,
        ProductReference product,
        StoreReference store,
        WarehouseReference warehouse) {}
