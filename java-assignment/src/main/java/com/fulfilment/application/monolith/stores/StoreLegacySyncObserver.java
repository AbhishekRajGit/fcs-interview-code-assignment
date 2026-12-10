package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import org.jboss.logging.Logger;

/**
 * Outbound event adapter. The observer is invoked only after the transaction
 * successfully commits, so the legacy system never receives uncommitted data.
 */
@ApplicationScoped
public class StoreLegacySyncObserver {
    private static final Logger LOG = Logger.getLogger(StoreLegacySyncObserver.class);

    private final LegacyStoreManagerGateway gateway;

    public StoreLegacySyncObserver(LegacyStoreManagerGateway gateway) {
        this.gateway = gateway;
    }

    public void onStoreChanged(
            @Observes(during = TransactionPhase.AFTER_SUCCESS)
            StoreChangedEvent event) {

        try {
            switch (event.operation()) {
                case CREATED ->
                        gateway.createStoreOnLegacySystem(event.store());

                case UPDATED ->
                        gateway.updateStoreOnLegacySystem(event.store());

                case DELETED ->
                        gateway.deleteStoreOnLegacySystem(event.store());
            }
        } catch (RuntimeException exception) {
            LOG.errorf(exception,
                    "Legacy synchronization failed for store %s",
                    event.store().id());
        }
    }
}
