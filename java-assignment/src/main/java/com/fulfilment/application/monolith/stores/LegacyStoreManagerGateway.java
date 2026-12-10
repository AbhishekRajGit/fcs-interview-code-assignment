package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@ApplicationScoped
public class LegacyStoreManagerGateway {

  private static final Logger LOG = Logger.getLogger(LegacyStoreManagerGateway.class);

  public void createStoreOnLegacySystem(StoreSnapshot store) {
    writeToFile("CREATE", store);
  }

  public void updateStoreOnLegacySystem(StoreSnapshot store) {
    writeToFile("UPDATE", store);
  }

  public void deleteStoreOnLegacySystem(StoreSnapshot store) {
    writeToFile("DELETE", store);
  }

  private void writeToFile(String operation, StoreSnapshot store) {
    String safePrefix = (store.name() == null ? "store" : store.name())
            .replaceAll("[^A-Za-z0-9._-]", "_");
    while (safePrefix.length() < 3) safePrefix += "_";

    try {
      Path tempFile = Files.createTempFile(safePrefix, ".txt");
      String content = operation + " store. [id=" + store.id()
              + "] [name=" + store.name()
              + "] [items in stock=" + store.quantityProductsInStock() + "]";
      Files.writeString(tempFile, content, StandardCharsets.UTF_8);
      LOG.infof("Legacy store operation %s completed for store %s", operation, store.id());
      Files.deleteIfExists(tempFile);
    } catch (IOException exception) {
      throw new IllegalStateException(
              "Could not synchronize store " + store.id() + " with legacy system", exception);
    }
  }
}
