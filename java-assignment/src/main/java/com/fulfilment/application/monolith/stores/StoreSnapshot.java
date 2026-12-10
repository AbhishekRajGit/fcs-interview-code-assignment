package com.fulfilment.application.monolith.stores;

/** Immutable store data captured while the database transaction is active. */
public record StoreSnapshot(Long id, String name, int quantityProductsInStock) {
    public static StoreSnapshot from(Store store) {
        return new StoreSnapshot(store.id, store.name, store.quantityProductsInStock);
    }
}
