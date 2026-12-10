package com.fulfilment.application.monolith.stores;

/** Domain event published by StoreResource and consumed only after commit. */
public record StoreChangedEvent(Operation operation, StoreSnapshot store) {

    public enum Operation {
        CREATED,
        UPDATED,
        DELETED
    }
}
