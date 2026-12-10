package com.fulfilment.application.monolith.stores;



import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.InjectMock;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.verify;

@QuarkusTest
public class StoreLegacySyncObserverTest {

    @Inject
    StoreLegacySyncObserver observer;

    @InjectMock
    LegacyStoreManagerGateway gateway;

    @Test
    void shouldCreateStoreOnLegacySystem() {
        StoreSnapshot snapshot = new StoreSnapshot(1L, "Delhi Store", 10);

        observer.onStoreChanged(new StoreChangedEvent(
                StoreChangedEvent.Operation.CREATED, snapshot));

        verify(gateway).createStoreOnLegacySystem(snapshot);
    }

    @Test
    void shouldUpdateStoreOnLegacySystem() {
        StoreSnapshot snapshot = new StoreSnapshot(2L, "Mumbai Store", 20);

        observer.onStoreChanged(new StoreChangedEvent(
                StoreChangedEvent.Operation.UPDATED, snapshot));

        verify(gateway).updateStoreOnLegacySystem(snapshot);
    }

    @Test
    void shouldDeleteStoreOnLegacySystem() {
        StoreSnapshot snapshot = new StoreSnapshot(3L, "Pune Store", 5);

        observer.onStoreChanged(new StoreChangedEvent(
                StoreChangedEvent.Operation.DELETED, snapshot));

        verify(gateway).deleteStoreOnLegacySystem(snapshot);
    }
}
